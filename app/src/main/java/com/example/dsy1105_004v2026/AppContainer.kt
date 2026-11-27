package com.example.dsy1105_004v2026

import android.content.Context
import com.example.dsy1105_004v2026.data.local.AppDatabase
import com.example.dsy1105_004v2026.data.local.DatabaseSeeder
import com.example.dsy1105_004v2026.data.repository.AuthRepository
import com.example.dsy1105_004v2026.data.repository.ConvenioRepository
import com.example.dsy1105_004v2026.data.repository.VentaRepository
import com.example.dsy1105_004v2026.data.session.AppMessenger
import com.example.dsy1105_004v2026.data.session.SessionManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class AppContainer(context: Context) {
    val appContext: Context = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    val database: AppDatabase = AppDatabase.getDatabase(appContext)
    val session = SessionManager()
    val messenger = AppMessenger()
    private val seeder = DatabaseSeeder(appContext, database)

    private val seedJob = scope.launch { seeder.cargarSiEstaVacia() }

    val authRepository = AuthRepository(database.userDao(), session) { seedJob.join() }
    val ventaRepository = VentaRepository(database.ventaDao())
    val convenioRepository = ConvenioRepository()
}
