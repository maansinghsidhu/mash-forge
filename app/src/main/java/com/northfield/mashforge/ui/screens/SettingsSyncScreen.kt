package com.northfield.mashforge.ui.screens

import android.app.Activity
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.northfield.mashforge.BuildConfig
import com.northfield.mashforge.data.billing.AppTier
import com.northfield.mashforge.data.billing.EntitlementState
import com.northfield.mashforge.data.cloud.CloudSyncState
import com.northfield.mashforge.data.prefs.AppPreferences

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SettingsSyncScreen(
    preferences: AppPreferences,
    entitlement: EntitlementState,
    cloudSync: CloudSyncState,
    isDebugPreviewAllowed: Boolean,
    onToggleMetric: (Boolean) -> Unit,
    onToggleDynamicColor: (Boolean) -> Unit,
    onToggleDebugPreview: (Boolean) -> Unit,
    onGoogleSignIn: (Activity) -> Unit,
    onSignOut: () -> Unit,
    onSyncNow: () -> Unit,
    onOpenPro: () -> Unit,
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    val activity = context as? Activity

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Lab Settings & Cloud Sync") },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("btn_settings_back"),
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text("Instrument Calibration", style = MaterialTheme.typography.titleMedium)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                            Text("Metric Units (°C · L · kg · g)", style = MaterialTheme.typography.titleSmall)
                            Text(
                                text = if (preferences.useMetricUnits) {
                                    "Active: Metric"
                                } else {
                                    "Active: Imperial (°F · gal · lb)"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Switch(
                            checked = preferences.useMetricUnits,
                            onCheckedChange = onToggleMetric,
                            modifier = Modifier.testTag("toggle_metric_units"),
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                            Text("Material You Dynamic Color", style = MaterialTheme.typography.titleSmall)
                            Text(
                                text = "Optional wallpaper tinting (off preserves MashForge Copper palette).",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Switch(
                            checked = preferences.useDynamicColor,
                            onCheckedChange = onToggleDynamicColor,
                            modifier = Modifier.testTag("toggle_dynamic_color"),
                        )
                    }
                }
            }

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text("Optional Brew-House Cloud Sync", style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = cloudSync.statusMessage,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.testTag("text_sync_status"),
                    )
                    if (BuildConfig.DEBUG) {
                        Text(
                            text = "Tenant: ${BuildConfig.FIREBASE_TENANT_ID} · " +
                                "DB: ${BuildConfig.FIRESTORE_DATABASE_ID}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.secondary,
                        )
                    }

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        if (cloudSync.signedInUid == null) {
                            OutlinedButton(
                                onClick = { if (activity != null) onGoogleSignIn(activity) },
                                enabled = !cloudSync.isBusy,
                                modifier = Modifier.testTag("btn_google_signin"),
                            ) {
                                Text("Sign In with Google")
                            }
                        } else {
                            OutlinedButton(
                                onClick = onSignOut,
                                modifier = Modifier.testTag("btn_google_signout"),
                            ) {
                                Text("Sign Out (${cloudSync.signedInEmail ?: "User"})")
                            }
                        }

                        Button(
                            onClick = {
                                if (entitlement.tier == AppTier.PRO) {
                                    onSyncNow()
                                } else {
                                    onOpenPro()
                                }
                            },
                            enabled = !cloudSync.isBusy,
                            modifier = Modifier.testTag("btn_cloud_sync_now"),
                        ) {
                            Text(if (entitlement.tier == AppTier.PRO) "Sync Recipes Now" else "Pro Cloud Sync")
                        }
                    }
                }
            }

            if (isDebugPreviewAllowed) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                            Text("Debug Pro Preview Switch", style = MaterialTheme.typography.titleSmall)
                            Text(
                                text = "Test AI scanner, Firestore sync, and PDF export offline.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Switch(
                            checked = entitlement.isDebugPreview,
                            onCheckedChange = onToggleDebugPreview,
                            modifier = Modifier.testTag("toggle_settings_debug_pro"),
                        )
                    }
                }
            }

            OutlinedButton(
                onClick = {
                    val privacyUrl =
                        "https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#mash-forge"
                    val intent = Intent(
                        Intent.ACTION_VIEW,
                        Uri.parse(privacyUrl),
                    )
                    runCatching { context.startActivity(intent) }
                },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("Privacy Policy & Offline Guarantee")
            }
        }
    }
}
