package com.lovelycatv.aster.autofill

import android.view.autofill.AutofillId

/** 自动填充请求中的目标输入框，携带可接受的候选字段类型。 */
data class AutofillTargetField(
    // 输入框在窗口中的自动填充标识
    val autofillId: AutofillId,

    // 输入框可接受的候选字段类型，按匹配优先级排列
    val types: Set<AutofillFieldType>,
)
