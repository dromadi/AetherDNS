package com.security.aetherdns.ui

import android.content.ClipData
import android.os.PersistableBundle
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.foundation.selection.toggleable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.security.aetherdns.R
import com.security.aetherdns.automation.AutomationProtocol
import com.security.aetherdns.automation.AutomationState
import com.security.aetherdns.ui.theme.PrimaryBlue
import com.security.aetherdns.ui.theme.WarningOrange

/** Pengaturan integrasi Tasker / MacroDroid: sakelar, token rahasia, dan contoh konfigurasi intent. */
@Composable
fun AutomationCard(state: AutomationState, onToggle: (Boolean) -> Unit, onRegenerateToken: () -> Unit) {
    val context = LocalContext.current
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.toggleable(value = state.enabled, role = Role.Switch, onValueChange = onToggle)
            ) {
                Icon(Icons.Default.SmartToy, contentDescription = null, tint = PrimaryBlue, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(stringResource(R.string.automation_title), fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Text(stringResource(R.string.automation_desc), fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Switch(checked = state.enabled, onCheckedChange = null)
            }

            if (state.enabled) {
                Spacer(modifier = Modifier.height(12.dp))
                Text(stringResource(R.string.automation_token_label), fontSize = 12.sp, fontWeight = FontWeight.Medium)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = state.token,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 12.sp,
                        color = PrimaryBlue,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = {
                        copy(context, state.token)
                        Toast.makeText(context, R.string.automation_token_copied, Toast.LENGTH_SHORT).show()
                    }) {
                        Icon(Icons.Default.ContentCopy, contentDescription = stringResource(R.string.perm_copy), modifier = Modifier.size(18.dp))
                    }
                    IconButton(onClick = onRegenerateToken) {
                        Icon(Icons.Default.Refresh, contentDescription = stringResource(R.string.automation_regenerate), modifier = Modifier.size(18.dp))
                    }
                }
                Text(stringResource(R.string.automation_token_warning), fontSize = 12.sp, color = WarningOrange)

                Spacer(modifier = Modifier.height(12.dp))
                Text(stringResource(R.string.automation_howto_title), fontSize = 12.sp, fontWeight = FontWeight.Medium)
                Spacer(modifier = Modifier.height(4.dp))
                Surface(shape = RoundedCornerShape(8.dp), color = MaterialTheme.colorScheme.surfaceVariant, modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = stringResource(
                            R.string.automation_howto_body,
                            context.packageName,
                            AutomationProtocol.ACTION_ENABLE,
                            AutomationProtocol.ACTION_DISABLE,
                            AutomationProtocol.ACTION_PAUSE,
                            AutomationProtocol.ACTION_APPLY,
                            state.token
                        ),
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }
        }
    }
}

private fun copy(context: Context, text: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    val clip = ClipData.newPlainText("AetherDNS token", text).apply {
        // Android 13+: sembunyikan isi dari pratinjau clipboard dan riwayat keyboard. Kunci literal (nilai
        // ClipDescription.EXTRA_IS_SENSITIVE) sesuai dokumentasi Android agar aman di bawah API 33; versi lama mengabaikannya.
        description.extras = PersistableBundle().apply { putBoolean("android.content.extra.IS_SENSITIVE", true) }
    }
    clipboard.setPrimaryClip(clip)
}
