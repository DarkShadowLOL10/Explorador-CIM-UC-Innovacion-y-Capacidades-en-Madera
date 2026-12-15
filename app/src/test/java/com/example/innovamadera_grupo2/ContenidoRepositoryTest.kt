package com.example.innovamadera_grupo2

import com.example.innovamadera_grupo2.repository.ContenidoRepository
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.collections.shouldNotBeEmpty
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe

// Pruebas del repositorio local del catálogo de contenidos
class ContenidoRepositoryTest : StringSpec({

    "obtenerPorId retorna el contenido correcto" {
        val contenido = ContenidoRepository.obtenerPorId("P-01").shouldNotBeNull()

        contenido.id shouldBe "P-01"
        contenido.titulo.isNotEmpty() shouldBe true
    }

    "buscar por palabra clave filtra correctamente" {
        val resultados = ContenidoRepository.buscar("Bosque", null)

        resultados.shouldNotBeEmpty()
        resultados.all {
            it.titulo.contains("Bosque", ignoreCase = true) ||
                it.descripcion.contains("Bosque", ignoreCase = true)
        } shouldBe true
    }

    "obtenerRelacionados no incluye al propio contenido" {
        val contenido = ContenidoRepository.obtenerPorId("P-01").shouldNotBeNull()
        val relacionados = ContenidoRepository.obtenerRelacionados(contenido)

        relacionados.none { it.id == contenido.id } shouldBe true
    }

    "cada subclase define su propio texto (polimorfismo)" {
        val formacion = ContenidoRepository.obtenerPorId("F-01").shouldNotBeNull()
        val proyecto = ContenidoRepository.obtenerPorId("P-01").shouldNotBeNull()
        formacion.textoContacto() shouldBe "Quiero inscribirme"
        proyecto.textoContacto() shouldBe "Quiero que me contacten"
        proyecto.fichaEstado().startsWith("Fase:") shouldBe true
    }
})
