package com.lovelycatv.aster.autofill

import android.content.Intent
import android.os.Bundle
import android.service.autofill.FillResponse
import android.view.autofill.AutofillId
import android.view.autofill.AutofillManager
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.lifecycleScope
import com.lovelycatv.aster.crypto.AndroidBiometricContext
import com.lovelycatv.aster.db.service.ItemService
import com.lovelycatv.aster.db.service.TypeDefinitionService
import com.lovelycatv.aster.db.service.VaultService
import com.lovelycatv.aster.ui.page.unlock.VaultUnlockScreen
import com.lovelycatv.aster.ui.theme.AsterTheme
import kotlinx.coroutines.launch
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

/**
 * 自动填充认证界面。
 *
 * 库未解锁时由系统自动填充框架拉起，校验通过后以认证结果回传填充数据集。
 */
class AutofillUnlockActivity : FragmentActivity(), KoinComponent {
    private val vaultService: VaultService by inject()
    private val itemService: ItemService by inject()
    private val typeDefinitionService: TypeDefinitionService by inject()
    private val responseBuilder by lazy {
        AutofillResponseBuilder(applicationContext, itemService, typeDefinitionService)
    }
    private var resultDelivered = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val fields = readTargetFields(intent)
        lifecycleScope.launch {
            // 1. 没有可填充字段或没有任何保险库时直接退出
            val vault = vaultService.currentVault()
            if (fields.isEmpty() || vault == null) {
                finish()
                return@launch
            }

            // 2. 库已解锁时直接回传填充数据集
            if (vaultService.isVaultUnlocked(vault.id)) {
                deliver(responseBuilder.build(vault.id, fields))
                return@launch
            }

            // 3. 未解锁时展示解锁页，校验通过后回传填充数据集
            val method = vaultService.systemUnlockMethod(vault.id)
            setContent {
                AsterTheme {
                    VaultUnlockScreen(
                        vaultName = vault.name,
                        systemUnlockMethod = method,
                        onUnlock = { password -> unlockWithPassword(vault.id, password, fields) },
                        onSystemUnlock = { unlockWithSystemKey(vault.id, fields) },
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        AndroidBiometricContext.attach(this)
    }

    override fun onPause() {
        super.onPause()
        AndroidBiometricContext.detach(this)
    }

    override fun finish() {
        // Android 12 起回传结果的 Intent extras 不可为空
        if (!resultDelivered) {
            resultDelivered = true
            setResult(RESULT_CANCELED, Intent().putExtras(Bundle.EMPTY))
        }
        super.finish()
    }

    private suspend fun unlockWithPassword(
        vaultId: Long,
        password: String,
        fields: List<AutofillTargetField>,
    ): Boolean {
        val unlocked = vaultService.unlockVault(vaultId, password)
        if (unlocked) {
            deliverAndLock(vaultId, fields)
        }
        return unlocked
    }

    private suspend fun unlockWithSystemKey(vaultId: Long, fields: List<AutofillTargetField>): Boolean {
        val unlocked = vaultService.unlockVaultWithSystemKey(vaultId)
        if (unlocked) {
            deliverAndLock(vaultId, fields)
        }
        return unlocked
    }

    // 本界面解锁的数据密钥在回传数据集后立即清除，未打开主应用时不在进程内存里留驻
    private suspend fun deliverAndLock(vaultId: Long, fields: List<AutofillTargetField>) {
        deliver(responseBuilder.build(vaultId, fields))
        vaultService.lockVault(vaultId)
    }

    private fun deliver(response: FillResponse?) {
        val result = Intent()
        if (response == null) {
            result.putExtras(Bundle.EMPTY)
        } else {
            result.putExtra(AutofillManager.EXTRA_AUTHENTICATION_RESULT, response)
        }
        resultDelivered = true
        setResult(RESULT_OK, result)
        finish()
    }

    private fun readTargetFields(intent: Intent?): List<AutofillTargetField> {
        // 1. 读取服务传入的字段标识与候选匹配类型
        @Suppress("DEPRECATION")
        val ids = intent?.getParcelableArrayListExtra<AutofillId>(EXTRA_AUTOFILL_IDS) ?: return emptyList()
        val types = intent.getStringArrayListExtra(EXTRA_FIELD_TYPES) ?: return emptyList()
        if (ids.size != types.size) return emptyList()

        // 2. 按位置配对，未知类型忽略
        return ids.mapIndexed { index, id ->
            val fieldTypes = types[index]
                .split(',')
                .mapNotNull { name -> AutofillFieldType.entries.firstOrNull { type -> type.name == name } }
                .toSet()
            AutofillTargetField(id, fieldTypes)
        }
    }

    companion object {
        const val EXTRA_AUTOFILL_IDS = "autofill_ids"
        const val EXTRA_FIELD_TYPES = "field_types"
    }
}
