package com.northfield.mashforge

import android.app.Application
import com.northfield.mashforge.data.ai.WaterAndGrainAiService
import com.northfield.mashforge.data.billing.EntitlementRepository
import com.northfield.mashforge.data.billing.PlayBillingEntitlementRepository
import com.northfield.mashforge.data.cloud.CloudSyncRepository
import com.northfield.mashforge.data.local.MashForgeDatabase
import com.northfield.mashforge.data.local.MashForgeRepository
import com.northfield.mashforge.data.prefs.PreferencesRepository
import com.northfield.mashforge.nativebridge.BrewTimerNotifier
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class MashForgeApplication : Application() {

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    lateinit var preferencesRepository: PreferencesRepository
        private set
    lateinit var mashForgeRepository: MashForgeRepository
        private set
    lateinit var entitlementRepository: EntitlementRepository
        private set
    lateinit var aiService: WaterAndGrainAiService
        private set
    lateinit var cloudSyncRepository: CloudSyncRepository
        private set

    override fun onCreate() {
        super.onCreate()
        preferencesRepository = PreferencesRepository(this)
        val db = MashForgeDatabase.getInstance(this)
        mashForgeRepository = MashForgeRepository(db.mashForgeDao())
        entitlementRepository = PlayBillingEntitlementRepository(this, preferencesRepository)
        aiService = WaterAndGrainAiService(this)
        cloudSyncRepository = CloudSyncRepository(this, mashForgeRepository, preferencesRepository)

        BrewTimerNotifier.ensureChannel(this)
        appScope.launch {
            mashForgeRepository.ensureSeeded()
            cloudSyncRepository.initialize()
        }
    }
}
