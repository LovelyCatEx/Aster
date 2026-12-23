package com.lovelycatv.aster.autofill

import android.app.assist.AssistStructure
import android.os.Build
import android.os.CancellationSignal
import android.service.autofill.AutofillService
import android.service.autofill.Dataset
import android.service.autofill.FillCallback
import android.service.autofill.FillRequest
import android.service.autofill.FillResponse
import android.service.autofill.SaveCallback
import android.service.autofill.SaveRequest
import android.view.View
import android.view.autofill.AutofillId
import android.view.autofill.AutofillValue
import android.widget.RemoteViews
import androidx.annotation.RequiresApi
import com.lovelycatv.aster.db.service.ItemService
import com.lovelycatv.aster.db.service.TypeDefinitionService
import com.lovelycatv.aster.db.service.VaultService
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

/**
 * 安卓自动填充服务：解析请求视图树的字段提示，按库内条目生成候选项。
 *
 * 自动填充框架自 API 26 提供，系统只会在 API 26+ 绑定该服务。
 */
@RequiresApi(Build.VERSION_CODES.O)
class AsterAutofillService : AutofillService(), KoinComponent {
    private val vaultService: VaultService by inject()
    private val itemService: ItemService by inject()
    private val typeDefinitionService: TypeDefinitionService by inject()
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onFillRequest(
        request: FillRequest,
        cancellationSignal: CancellationSignal,
        callback: FillCallback,
    ) {
        val structure = request.fillContexts.lastOrNull()?.structure
        if (structure == null) {
            callback.onSuccess(null)
            return
        }
        val fields = collectFields(structure)
        if (fields.isEmpty()) {
            callback.onSuccess(null)
            return
        }
        val job = scope.launch {
            val response = runCatching { buildResponse(fields) }.getOrNull()
            callback.onSuccess(response)
        }
        cancellationSignal.setOnCancelListener { job.cancel() }
    }

    override fun onDestroy() {
        scope.cancel()
        super.onDestroy()
    }

    // 当前不提供保存流程，响应未设置 SaveInfo，系统不会发起保存请求
    override fun onSaveRequest(request: SaveRequest, callback: SaveCallback) {
        callback.onSuccess()
    }

    private suspend fun buildResponse(fields: List<Field>): FillResponse? {
        // 1. 读取当前保险库的条目与类型定义，没有保险库时不提供候选
        val vault = vaultService.currentVault() ?: return null
        if (!vaultService.isVaultUnlocked(vault.id)) {
            vaultService.unlockVaultWithSystemKey(vault.id)
        }
        val details = itemService.observeItemDetails(vault.id).first()
        val definitions = typeDefinitionService.listDefinitions()

        // 2. 依据类型定义的 provides(ProvideType.Autofill) 映射生成候选
        val candidates = AutofillCandidateMapper.fromDetails(details, definitions)

        // 3. 逐个候选生成数据集，无匹配字段的候选不生成数据集
        val datasets = candidates.mapNotNull { candidate -> buildDataset(candidate, fields) }

        // 4. 无数据集时返回 null，系统不展示候选列表
        if (datasets.isEmpty()) return null
        val responseBuilder = FillResponse.Builder()
        datasets.forEach { dataset -> responseBuilder.addDataset(dataset) }
        return responseBuilder.build()
    }

    private fun buildDataset(candidate: AutofillCandidate, fields: List<Field>): Dataset? {
        // 1. 候选的下拉展示视图使用条目名称
        val presentation = presentationFor(candidate.title)

        // 2. 逐个请求字段写入对应 View 的 autofillId，未匹配的字段跳过
        val datasetBuilder = Dataset.Builder()
        var assigned = false
        fields.forEach { field ->
            // 在字段可接受的类型中取候选提供的首个值
            val value = field.types.firstNotNullOfOrNull { type -> candidate.values[type] }
                ?: return@forEach
            datasetBuilder.setValue(field.autofillId, AutofillValue.forText(value), presentation)
            assigned = true
        }

        // 3. 至少写入一个字段时生成数据集，否则返回 null
        return if (assigned) datasetBuilder.build() else null
    }

    private fun presentationFor(title: String): RemoteViews =
        RemoteViews(packageName, android.R.layout.simple_list_item_1).apply {
            setTextViewText(android.R.id.text1, title)
        }

    private fun collectFields(structure: AssistStructure): List<Field> {
        val fields = mutableListOf<Field>()
        for (index in 0 until structure.windowNodeCount) {
            val root = structure.getWindowNodeAt(index).rootViewNode ?: continue
            collectNode(root, fields)
        }
        return fields
    }

    private fun collectNode(node: AssistStructure.ViewNode, fields: MutableList<Field>) {
        val autofillId = node.autofillId
        val hints = node.autofillHints
        if (autofillId != null && hints != null && node.autofillType == View.AUTOFILL_TYPE_TEXT) {
            val types = hints.mapNotNull { hint -> mapHint(hint) }.toSet()
            if (types.isNotEmpty()) {
                fields += Field(autofillId, types)
            }
        }
        for (index in 0 until node.childCount) {
            collectNode(node.getChildAt(index), fields)
        }
    }

    private fun mapHint(hint: String): AutofillFieldType? = when (hint) {
        View.AUTOFILL_HINT_USERNAME -> AutofillFieldType.USERNAME
        View.AUTOFILL_HINT_PASSWORD, "newPassword" -> AutofillFieldType.PASSWORD
        View.AUTOFILL_HINT_EMAIL_ADDRESS -> AutofillFieldType.EMAIL
        View.AUTOFILL_HINT_PHONE -> AutofillFieldType.PHONE
        View.AUTOFILL_HINT_CREDIT_CARD_NUMBER -> AutofillFieldType.CARD_NUMBER
        View.AUTOFILL_HINT_CREDIT_CARD_EXPIRATION_DATE -> AutofillFieldType.CARD_EXPIRY
        View.AUTOFILL_HINT_CREDIT_CARD_SECURITY_CODE -> AutofillFieldType.CARD_CVV
        View.AUTOFILL_HINT_NAME -> AutofillFieldType.FULL_NAME
        "postalAddress", "streetAddress", "address" -> AutofillFieldType.ADDRESS
        else -> null
    }

    private data class Field(
        val autofillId: AutofillId,
        val types: Set<AutofillFieldType>,
    )
}
