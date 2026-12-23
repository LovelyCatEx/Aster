package com.lovelycatv.aster.autofill

import android.app.PendingIntent
import android.app.assist.AssistStructure
import android.content.Intent
import android.os.Build
import android.os.CancellationSignal
import android.service.autofill.AutofillService
import android.service.autofill.FillCallback
import android.service.autofill.FillRequest
import android.service.autofill.FillResponse
import android.service.autofill.SaveCallback
import android.service.autofill.SaveRequest
import android.view.View
import android.widget.RemoteViews
import androidx.annotation.RequiresApi
import com.lovelycatv.aster.R
import com.lovelycatv.aster.db.service.ItemService
import com.lovelycatv.aster.db.service.TypeDefinitionService
import com.lovelycatv.aster.db.service.VaultService
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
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
    private val responseBuilder by lazy {
        AutofillResponseBuilder(applicationContext, itemService, typeDefinitionService)
    }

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

    private suspend fun buildResponse(fields: List<AutofillTargetField>): FillResponse? {
        // 1. 读取当前保险库，没有保险库时不提供候选
        val vault = vaultService.currentVault() ?: return null

        // 2. 库已解锁时直接生成数据集，未解锁时返回认证响应
        if (vaultService.isVaultUnlocked(vault.id)) {
            return responseBuilder.build(vault.id, fields)
        }
        return buildAuthenticationResponse(fields)
    }

    private suspend fun buildAuthenticationResponse(fields: List<AutofillTargetField>): FillResponse {
        // 1. 解锁界面按字段标识与匹配类型重建数据集
        val intent = Intent(this, AutofillUnlockActivity::class.java).apply {
            putParcelableArrayListExtra(
                AutofillUnlockActivity.EXTRA_AUTOFILL_IDS,
                ArrayList(fields.map { field -> field.autofillId }),
            )
            putStringArrayListExtra(
                AutofillUnlockActivity.EXTRA_FIELD_TYPES,
                ArrayList(fields.map { field -> field.types.joinToString(",") { type -> type.name } }),
            )
        }

        // 2. 平台在触发时向 Intent 补全参数，PendingIntent 必须可变
        val intentSender = PendingIntent.getActivity(
            this,
            0,
            intent,
            PendingIntent.FLAG_MUTABLE or PendingIntent.FLAG_CANCEL_CURRENT,
        ).intentSender

        // 3. 认证提示条目展示解锁动作
        val presentation = presentationFor(getString(R.string.autofill_unlock_action))
        return FillResponse.Builder()
            .setAuthentication(fields.map { field -> field.autofillId }.toTypedArray(), intentSender, presentation)
            .build()
    }

    private fun presentationFor(title: String): RemoteViews =
        RemoteViews(packageName, android.R.layout.simple_list_item_1).apply {
            setTextViewText(android.R.id.text1, title)
        }

    private fun collectFields(structure: AssistStructure): List<AutofillTargetField> {
        val fields = mutableListOf<AutofillTargetField>()
        for (index in 0 until structure.windowNodeCount) {
            val root = structure.getWindowNodeAt(index).rootViewNode ?: continue
            collectNode(root, fields)
        }
        return fields
    }

    private fun collectNode(node: AssistStructure.ViewNode, fields: MutableList<AutofillTargetField>) {
        val autofillId = node.autofillId
        val hints = node.autofillHints
        if (autofillId != null && hints != null && node.autofillType == View.AUTOFILL_TYPE_TEXT) {
            val types = hints.mapNotNull { hint -> mapHint(hint) }.toSet()
            if (types.isNotEmpty()) {
                fields += AutofillTargetField(autofillId, types)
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
}
