package com.example.innovamadera_grupo2

import com.example.innovamadera_grupo2.navigation.NavigationEvent
import com.example.innovamadera_grupo2.navigation.Screen
import com.example.innovamadera_grupo2.viewmodel.MainViewModel
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import kotlinx.coroutines.Dispatchers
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

        vm.navigateTo(Screen.Perfil)
        val evento = vm.navigationEvents.first()

        val navegacion = evento.shouldBeInstanceOf<NavigationEvent.NavigateTo>()
        navegacion.route.route shouldBe Screen.Perfil.route
    }

    "navigateBack emite un evento PopBackStack" {
        val vm = MainViewModel()

        vm.navigateBack()
        val evento = vm.navigationEvents.first()

        evento.shouldBeInstanceOf<NavigationEvent.PopBackStack>()
    }
})
