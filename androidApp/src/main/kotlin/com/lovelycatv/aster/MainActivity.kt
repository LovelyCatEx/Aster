package com.lovelycatv.aster

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.fragment.app.FragmentActivity
import com.lovelycatv.aster.crypto.AndroidBiometricContext

class MainActivity : FragmentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { App() }
    }

    // 生物识别提示需要前台 Activity 承载，恢复期间登记自身
    override fun onResume() {
        super.onResume()
        AndroidBiometricContext.attach(this)
    }

    override fun onPause() {
        super.onPause()
        AndroidBiometricContext.detach(this)
    }
}
