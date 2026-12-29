package com.lovelycatv.aster.autofill

import android.content.Context
import android.service.autofill.Dataset
import android.service.autofill.FillResponse
import android.view.autofill.AutofillValue
import android.widget.RemoteViews
import com.lovelycatv.aster.db.service.ItemService
import com.lovelycatv.aster.db.service.TypeDefinitionService
import kotlinx.coroutines.flow.first

/** 自动填充响应生成器，把库内条目按请求字段转换为填充数据集。 */
class AutofillResponseBuilder(
    private val context: Context,
    private val itemService: ItemService,
    private val typeDefinitionService: TypeDefinitionService,
) {
    suspend fun build(vaultId: Long, fields: List<AutofillTargetField>): FillResponse? {
        // 1. 读取该库条目与类型定义，按 provides 映射生成候选
        val details = itemService.observeItemDetails(vaultId).first().details
        val definitions = typeDefinitionService.listDefinitions()
        val candidates = AutofillCandidateMapper.fromDetails(details, definitions)

        // 2. 逐个候选生成数据集，无匹配字段的候选不生成
        val datasets = candidates.mapNotNull { candidate -> buildDataset(candidate, fields) }

        // 3. 无数据集时返回 null，系统不展示候选列表
        if (datasets.isEmpty()) return null
        return FillResponse.Builder().apply { datasets.forEach { dataset -> addDataset(dataset) } }.build()
    }

    private fun buildDataset(candidate: AutofillCandidate, fields: List<AutofillTargetField>): Dataset? {
        // 1. 候选的下拉展示视图使用条目名称
        val presentation = presentationFor(candidate.title)

        // 2. 逐个请求字段写入对应 View 的 autofillId，未匹配的字段跳过
        val datasetBuilder = Dataset.Builder()
        var assigned = false
        fields.forEach { field ->
            val value = field.types.firstNotNullOfOrNull { type -> candidate.values[type] }
                ?: return@forEach
            datasetBuilder.setValue(field.autofillId, AutofillValue.forText(value), presentation)
            assigned = true
        }

        // 3. 至少写入一个字段时生成数据集，否则返回 null
        return if (assigned) datasetBuilder.build() else null
    }

    private fun presentationFor(title: String): RemoteViews =
        RemoteViews(context.packageName, android.R.layout.simple_list_item_1).apply {
            setTextViewText(android.R.id.text1, title)
        }
}
