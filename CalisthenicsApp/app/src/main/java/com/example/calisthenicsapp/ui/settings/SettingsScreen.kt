package com.example.calisthenicsapp.ui.settings

import android.content.Intent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.ui.graphics.Color
import com.example.calisthenicsapp.ui.theme.*
import com.example.calisthenicsapp.viewmodel.CalisthenicsViewModel

@Composable
fun SettingsScreen(viewModel: CalisthenicsViewModel) {
    val soundEnabled by viewModel.soundEnabled.collectAsState()
    val vibrationEnabled by viewModel.vibrationEnabled.collectAsState()
    val context = LocalContext.current
    var showClearHistoryDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Impostazioni",
            color = TextWhite,
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 16.dp, top = 24.dp)
        )

        SettingsToggleCard(
            title = "Suono Timer", 
            subtitle = "Riproduce un suono al termine del recupero",
            checked = soundEnabled,
            onCheckedChange = { viewModel.setSoundEnabled(it) }
        )
        
        SettingsToggleCard(
            title = "Vibrazione Timer", 
            subtitle = "Vibrazione forte al termine del recupero",
            checked = vibrationEnabled,
            onCheckedChange = { viewModel.setVibrationEnabled(it) }
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        val permissionLauncher = rememberLauncherForActivityResult(
            contract = androidx.health.connect.client.PermissionController.createRequestPermissionResultContract()
        ) { grantedPermissions ->
            if (grantedPermissions.containsAll(
                setOf(
                    androidx.health.connect.client.permission.HealthPermission.getReadPermission(androidx.health.connect.client.records.StepsRecord::class),
                    androidx.health.connect.client.permission.HealthPermission.getReadPermission(androidx.health.connect.client.records.TotalCaloriesBurnedRecord::class)
                )
            )) {
                viewModel.fetchHealthData()
            }
        }

        Button(
            onClick = { 
                val permissions = setOf(
                    androidx.health.connect.client.permission.HealthPermission.getReadPermission(androidx.health.connect.client.records.StepsRecord::class),
                    androidx.health.connect.client.permission.HealthPermission.getReadPermission(androidx.health.connect.client.records.TotalCaloriesBurnedRecord::class)
                )
                permissionLauncher.launch(permissions)
            },
            colors = ButtonDefaults.buttonColors(containerColor = NeonLime, contentColor = DarkBackground),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Sincronizza Samsung Health", fontWeight = FontWeight.Bold)
        }
        
        Spacer(modifier = Modifier.weight(1f))
        
        val exportLauncher = rememberLauncherForActivityResult(
            contract = androidx.activity.result.contract.ActivityResultContracts.CreateDocument("text/csv")
        ) { uri ->
            uri?.let { viewModel.exportDataToCsv(it) }
        }

        Button(
            onClick = { exportLauncher.launch("calisthenics_export.csv") },
            colors = ButtonDefaults.buttonColors(containerColor = CardBackground, contentColor = TextWhite),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Esporta Dati")
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        Button(
            onClick = { showClearHistoryDialog = true },
            colors = ButtonDefaults.buttonColors(containerColor = Color.Red.copy(alpha = 0.8f), contentColor = Color.White),
            modifier = Modifier.fillMaxWidth().padding(bottom = 80.dp) // Spazio per la bottom bar
        ) {
            Text("Cancella Cronologia e Statistiche", fontWeight = FontWeight.Bold)
        }
    }
    
    if (showClearHistoryDialog) {
        AlertDialog(
            onDismissRequest = { showClearHistoryDialog = false },
            containerColor = CardBackground,
            title = { Text("Attenzione", color = Color.Red, fontWeight = FontWeight.Bold) },
            text = { Text("Sei sicuro di voler cancellare tutta la cronologia e le statistiche? Gli allenamenti creati non verranno cancellati, ma perderai tutti i dati dei tuoi progressi passati. Questa azione è irreversibile.", color = TextWhite) },
            confirmButton = {
                TextButton(onClick = { 
                    viewModel.clearHistoryAndStats()
                    showClearHistoryDialog = false
                }) {
                    Text("Cancella", color = Color.Red, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearHistoryDialog = false }) {
                    Text("Annulla", color = TextGray)
                }
            }
        )
    }
}

@Composable
fun SettingsToggleCard(
    title: String, 
    subtitle: String, 
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = CardBackground)
    ) {
        Row(
            modifier = Modifier.padding(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = title, color = TextWhite, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = subtitle, color = TextGray, fontSize = 14.sp)
            }
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = DarkBackground,
                    checkedTrackColor = NeonLime,
                    uncheckedThumbColor = TextGray,
                    uncheckedTrackColor = DarkBackground
                )
            )
        }
    }
}
