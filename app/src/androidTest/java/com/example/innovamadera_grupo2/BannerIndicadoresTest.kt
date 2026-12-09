package com.example.innovamadera_grupo2

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.example.innovamadera_grupo2.data.model.IndicadorResumen
import com.example.innovamadera_grupo2.ui.screens.BannerIndicadores
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

// Pruebas de UI (Compose UI Test) del banner que muestra la API externa
class BannerIndicadoresTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun muestraUfDolarYUtmCuandoHayDatos() {
        composeRule.setContent {
            MaterialTheme {
                BannerIndicadores(
                    indicadores = IndicadorResumen(uf = "\$39.000", dolar = "\$950", utm = "\$69.000"),
                    onActualizar = {}
                )
            }
        }

        composeRule.onNodeWithText("UF: \$39.000").assertIsDisplayed()
        composeRule.onNodeWithText("USD: \$950").assertIsDisplayed()
        composeRule.onNodeWithText("UTM: \$69.000").assertIsDisplayed()
    }

    @Test
    fun muestraMensajeDeCargaMientrasConsultaLaApi() {
        composeRule.setContent {
            MaterialTheme {
                BannerIndicadores(
                    indicadores = IndicadorResumen(cargando = true),
                    onActualizar = {}
                )
            }
        }

        composeRule.onNodeWithText("Obteniendo datos en tiempo real...").assertIsDisplayed()
    }

    @Test
    fun muestraElErrorCuandoFallaLaApi() {
        composeRule.setContent {
            MaterialTheme {
                BannerIndicadores(
                    indicadores = IndicadorResumen(error = "Sin conexión"),
                    onActualizar = {}
                )
            }
        }

        composeRule.onNodeWithText("Sin conexión").assertIsDisplayed()
    }

    @Test
    fun alPresionarActualizarSeInvocaElCallback() {
        var llamadas = 0
        composeRule.setContent {
            MaterialTheme {
                BannerIndicadores(
                    indicadores = IndicadorResumen(uf = "\$1", dolar = "\$1", utm = "\$1"),
                    onActualizar = { llamadas++ }
                )
            }
        }

        composeRule.onNodeWithContentDescription("Actualizar API").performClick()

        assertEquals(1, llamadas)
    }
}
