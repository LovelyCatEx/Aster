package com.lovelycatv.aster.autofill

import android.content.Context

// 平台入口启动时注入应用上下文，供无 Context 的公共接口查询与跳转系统自动填充设置
object AndroidAutofillContext {
    var applicationContext: Context? = null
}
