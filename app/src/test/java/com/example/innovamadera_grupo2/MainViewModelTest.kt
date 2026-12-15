package com.example.innovamadera_grupo2

import com.example.innovamadera_grupo2.navigation.NavigationEvent
import com.example.innovamadera_grupo2.navigation.Screen
import com.example.innovamadera_grupo2.viewmodel.MainViewModel
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class MainViewModelTest : StringSpec({

    beforeSpec { Dispatchers.setMain(UnconfinedTestDispatcher()) }
    afterSpec { Dispatchers.resetMain() }

    "navigateTo emite un evento NavigateTo con la ruta pedida" {
        val vm = MainViewModel()

        val pendiente = async(start = CoroutineStart.UNDISPATCHED) { vm.navigationEvents.first() }
        vm.navigateTo(Screen.Perfil)
        val evento = pendiente.await()

        val navegacion = evento.shouldBeInstanceOf<NavigationEvent.NavigateTo>()
        navegacion.route.route shouldBe Screen.Perfil.route
    }

    "navigateBack emite un evento PopBackStack" {
        val vm = MainViewModel()

        val pendiente = async(start = CoroutineStart.UNDISPATCHED) { vm.navigationEvents.first() }
        vm.navigateBack()
        val evento = pendiente.await()

        evento.shouldBeInstanceOf<NavigationEvent.PopBackStack>()
    }

    "un suscriptor nuevo no recibe eventos antiguos (caso rotación)" {
        val vm = MainViewModel()
        vm.navigateBack()
        vm.navigationEvents.replayCache.shouldBeEmpty()
    }
})
