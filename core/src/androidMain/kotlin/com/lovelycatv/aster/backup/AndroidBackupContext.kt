package com.lovelycatv.aster.backup

import android.content.Intent
import androidx.fragment.app.FragmentActivity
import java.lang.ref.WeakReference

// 备份文件的保存与选取由系统文档框架承载，结果经 Activity.onActivityResult 回传
object AndroidBackupContext {
    const val REQUEST_SAVE_BACKUP = 4301
    const val REQUEST_PICK_BACKUP = 4302

    private var activityRef: WeakReference<FragmentActivity>? = null
    private var pending: ((Int, Intent?) -> Unit)? = null

    /** 当前可发起文件选择的前台 Activity。 */
    val activity: FragmentActivity?
        get() = activityRef?.get()

    /** 登记前台 Activity。 */
    fun attach(activity: FragmentActivity) {
        activityRef = WeakReference(activity)
    }

    /** 注销前台 Activity，仅登记的是同一实例时清除挂起请求。 */
    fun detach(activity: FragmentActivity) {
        if (activityRef?.get() === activity) {
            activityRef = null
            pending = null
        }
    }

    /** 发起系统文件选择，结果回传后调用 [onResult]，没有前台 Activity 时返回 false。 */
    fun launch(requestCode: Int, intent: Intent, onResult: (Int, Intent?) -> Unit): Boolean {
        val activity = activityRef?.get() ?: return false
        pending = onResult
        activity.startActivityForResult(intent, requestCode)
        return true
    }

    /** 由 Activity 转发选择结果，命中挂起请求时返回 true。 */
    fun dispatchResult(requestCode: Int, resultCode: Int, data: Intent?): Boolean {
        if (requestCode != REQUEST_SAVE_BACKUP && requestCode != REQUEST_PICK_BACKUP) return false
        val callback = pending ?: return false
        pending = null
        callback(resultCode, data)
        return true
    }
}
