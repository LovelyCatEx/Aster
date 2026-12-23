package com.lovelycatv.aster.crypto

import android.content.Context
import androidx.fragment.app.FragmentActivity
import java.lang.ref.WeakReference

// 平台入口注入应用上下文与前台 Activity，供无 Context 的平台密钥库查询能力并发起生物识别提示
object AndroidBiometricContext {
    var applicationContext: Context? = null

    private var activityRef: WeakReference<FragmentActivity>? = null

    /** 当前可承载生物识别提示的前台 Activity。 */
    val activity: FragmentActivity?
        get() = activityRef?.get()

    /** 登记前台 Activity，后续提示由该 Activity 承载。 */
    fun attach(activity: FragmentActivity) {
        activityRef = WeakReference(activity)
    }

    /** 注销前台 Activity，仅登记的是同一实例时清除。 */
    fun detach(activity: FragmentActivity) {
        if (activityRef?.get() === activity) activityRef = null
    }
}
