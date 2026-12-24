package com.lovelycatv.aster

import android.content.Intent
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.fragment.app.FragmentActivity
import com.lovelycatv.aster.backup.AndroidBackupContext
import com.lovelycatv.aster.crypto.AndroidBiometricContext

class MainActivity : FragmentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { App() }
    }

    // 生物识别提示与文件选择都需要前台 Activity 承载，恢复期间登记自身
    override fun onResume() {
        super.onResume()
        AndroidBiometricContext.attach(this)
        AndroidBackupContext.attach(this)
    }

    override fun onPause() {
        super.onPause()
        AndroidBiometricContext.detach(this)
        AndroidBackupContext.detach(this)
    }

    // 系统文件选择的结果经此处转发给挂起的备份读写协程
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        AndroidBackupContext.dispatchResult(requestCode, resultCode, data)
    }
}
