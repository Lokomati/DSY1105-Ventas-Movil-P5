package com.example.dsy1105_004v2026.ui.navigation

import android.net.Uri
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.dsy1105_004v2026.App
import com.example.dsy1105_004v2026.ui.convenios.ConveniosScreen
import com.example.dsy1105_004v2026.ui.convenios.ConveniosViewModel
import com.example.dsy1105_004v2026.ui.login.LoginScreen
import com.example.dsy1105_004v2026.ui.login.LoginViewModel
import com.example.dsy1105_004v2026.ui.menu.MenuScreen
import com.example.dsy1105_004v2026.ui.menu.MenuViewModel
import com.example.dsy1105_004v2026.ui.venta.ListaVentasScreen
import com.example.dsy1105_004v2026.ui.venta.ListaVentasViewModel
import com.example.dsy1105_004v2026.ui.venta.VentaFormScreen
import com.example.dsy1105_004v2026.ui.venta.VentaViewModel
import kotlinx.coroutines.launch

object Routes {
    const val LOGIN = "login"
    const val MENU = "menu"
    const val LISTA = "lista_ventas"
    const val CONVENIOS = "convenios"
    const val FORM_PATTERN = "venta_form?ventaId={ventaId}&tipo={tipo}"
    const val ARG_VENTA_ID = "ventaId"
    const val ARG_TIPO = "tipo"

    fun form(ventaId: Long? = null, tipo: String? = null): String {
        val idVal = ventaId ?: -1L
        val tipoEncoded = Uri.encode(tipo.orEmpty())
        return "venta_form?ventaId=$idVal&tipo=$tipoEncoded"
    }
}

@Composable
fun AppNavigation() {
    val container = (LocalContext.current.applicationContext as App).container
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }
    val usuario by container.session.currentUser.collectAsState()

    LaunchedEffect(Unit) {
        container.messenger.events.collect { mensaje ->
            snackbarHostState.currentSnackbarData?.dismiss()
            launch { snackbarHostState.showSnackbar(mensaje) }
        }
    }

    val cerrarSesion: () -> Unit = {
        container.authRepository.logout()
        navController.navigate(Routes.LOGIN) {
            popUpTo(navController.graph.id) { inclusive = true }
        }
    }

    NavHost(navController = navController, startDestination = Routes.LOGIN) {

        composable(Routes.LOGIN) {
            val vm: LoginViewModel = viewModel(factory = LoginViewModel.factory(container))
            LoginScreen(vm = vm, onLoggedIn = {
                navController.navigate(Routes.MENU) {
                    popUpTo(Routes.LOGIN) { inclusive = true }
                }
            })
        }

        composable(Routes.MENU) {
            if (usuario == null) return@composable
            val vm: MenuViewModel = viewModel(factory = MenuViewModel.factory(container))
            MenuScreen(
                vm = vm,
                snackbarHostState = snackbarHostState,
                onVerVentas = { navController.navigate(Routes.LISTA) },
                onNuevaVenta = { navController.navigate(Routes.form()) },
                onVerConvenios = { navController.navigate(Routes.CONVENIOS) },
                onCerrarSesion = cerrarSesion
            )
        }

        composable(Routes.CONVENIOS) {
            val current = usuario ?: return@composable
            val vm: ConveniosViewModel = viewModel(factory = ConveniosViewModel.factory(container))
            ConveniosScreen(
                vm = vm,
                esVendedor = !current.esEncargado,
                snackbarHostState = snackbarHostState,
                onBack = { navController.popBackStack() },
                onSeleccionarConvenioParaVenta = { categoria ->
                    navController.navigate(Routes.form(tipo = categoria))
                }
            )
        }

        composable(Routes.LISTA) {
            if (usuario == null) return@composable
            val vm: ListaVentasViewModel = viewModel(factory = ListaVentasViewModel.factory(container))
            ListaVentasScreen(
                vm = vm,
                snackbarHostState = snackbarHostState,
                onBack = { navController.popBackStack() },
                onNuevaVenta = { navController.navigate(Routes.form()) },
                onAbrirVenta = { navController.navigate(Routes.form(ventaId = it)) }
            )
        }

        composable(
            route = Routes.FORM_PATTERN,
            arguments = listOf(
                navArgument(Routes.ARG_VENTA_ID) {
                    type = NavType.LongType
                    defaultValue = -1L
                },
                navArgument(Routes.ARG_TIPO) {
                    type = NavType.StringType
                    defaultValue = ""
                }
            )
        ) { entry ->
            if (usuario == null) return@composable
            val ventaId = entry.arguments?.getLong(Routes.ARG_VENTA_ID)?.takeIf { it > 0 }
            val tipoInicial = entry.arguments?.getString(Routes.ARG_TIPO)?.takeIf { it.isNotBlank() }
            val vm: VentaViewModel = viewModel(
                key = "venta_" + (ventaId ?: "nueva_$tipoInicial"),
                factory = VentaViewModel.factory(container, ventaId, tipoInicial)
            )
            VentaFormScreen(
                vm = vm,
                snackbarHostState = snackbarHostState,
                onBack = { navController.popBackStack() },
                onTerminado = { navController.popBackStack() }
            )
        }
    }
}
