package com.epn.expensetracker

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.epn.expensetracker.alarm.ReminderPreferences
import com.epn.expensetracker.alarm.ReminderScheduler
import com.epn.expensetracker.data.local.AppDatabase
// CORRECCIÓN 1: Ruta correcta del repositorio
import com.epn.expensetracker.data.local.repository.ExpenseRepository
import com.epn.expensetracker.ui.theme.ExpenseScreen
// CORRECCIÓN 2: Importar el tema con el nombre correcto (ExpensetrackerTheme)
import com.epn.expensetracker.ui.theme.ExpensetrackerTheme
import com.epn.expensetracker.ui.theme.ExpenseViewModel
import com.epn.expensetracker.ui.theme.ExpenseViewModelFactory

class MainActivity : ComponentActivity() {

    // Guardamos la hora pendiente por si hay que pedir permiso primero
    private var horaPendiente = 21
    private var minutoPendiente = 0

    // Launcher para pedir permiso de notificaciones
    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            ReminderScheduler.programarRecordatorio(this, horaPendiente, minutoPendiente)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // 1. Crear el canal de notificaciones (Obligatorio para Android 8.0+)
        crearCanalNotificaciones()

        // Crear dependencias
        val database = AppDatabase.getInstance(applicationContext)
        val repository = ExpenseRepository(database.expenseDao())

        // Cargar preferencias guardadas
        val recordatorioActivo = ReminderPreferences.estaActivo(this)
        val horaGuardada = ReminderPreferences.obtenerHora(this)
        val minutoGuardado = ReminderPreferences.obtenerMinuto(this)

        val viewModelFactory = ExpenseViewModelFactory(
            repository,
            recordatorioActivo,
            horaGuardada,
            minutoGuardado
        )

        setContent {
            // CORRECCIÓN 3: Usar el nombre exacto definido en Theme.kt (t minúscula)
            ExpensetrackerTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val viewModel: ExpenseViewModel = viewModel(factory = viewModelFactory)

                    ExpenseScreen(
                        viewModel = viewModel,
                        onRecordatorioChange = { activo, hora, minuto ->
                            manejarCambioRecordatorio(activo, hora, minuto)
                        }
                    )
                }
            }
        }
    }

    /**
     * Crea el canal de notificación para Android O y superiores.
     * Esto permite configurar sonido y vibración.
     */
    private fun crearCanalNotificaciones() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val name = "Recordatorio Diario"
            val descriptionText = "Canal para recordatorios de registro de gastos"
            val importance = NotificationManager.IMPORTANCE_HIGH // Alta importancia para que suene
            val channel = NotificationChannel("diario_channel_id", name, importance).apply {
                description = descriptionText
                enableVibration(true)
                enableLights(true)
            }
            // Registrar el canal en el sistema
            val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }

    /**
     * Maneja los cambios en la configuración del recordatorio.
     */
    private fun manejarCambioRecordatorio(activo: Boolean, hora: Int, minuto: Int) {
        // Guardar preferencias siempre
        ReminderPreferences.guardarConfiguracion(this, activo, hora, minuto)

        if (!activo) {
            ReminderScheduler.cancelarRecordatorio(this)
            return
        }

        horaPendiente = hora
        minutoPendiente = minuto

        // Verificar permisos (Android 13+)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            when {
                ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED -> {
                    ReminderScheduler.programarRecordatorio(this, hora, minuto)
                }
                else -> {
                    requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
            }
        } else {
            ReminderScheduler.programarRecordatorio(this, hora, minuto)
        }
    }
}