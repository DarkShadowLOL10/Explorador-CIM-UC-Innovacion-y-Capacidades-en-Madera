package com.example.innovamadera_grupo2.model

// Tipos de contenido que muestra el catálogo del CIM UC.
enum class TipoContenido(val etiqueta: String, val plural: String) {
    PROYECTO("Proyecto", "Proyectos"),
    CAPACIDAD("Capacidad I+D", "Capacidades"),
    INTEGRANTE("Integrante", "Integrantes"),
    PUBLICACION("Publicación", "Publicaciones"),
    ACTIVIDAD("Actividad", "Actividades"),
    FORMACION("Formación", "Formación"),
    COLABORACION("Colaboración", "Colaboración")
}

// Clase base del catálogo (todos los datos son ficticios).
// Es "sealed": solo existen las subclases declaradas en este archivo.
sealed class Contenido(
    val id: String,
    val titulo: String,
    val descripcion: String,
    val anio: String,
    val estado: String,
    val etiquetas: List<String>,
    val relacionados: List<String>   // ids de otros contenidos
) {
    // Cada subclase está obligada a indicar su tipo
    abstract val tipo: TipoContenido

    // Polimorfismo: las subclases pueden redefinir estos textos
    open fun fichaEstado(): String = "Estado: $estado  ·  Año: $anio"
    open fun textoContacto(): String = "Quiero que me contacten"
}

class Proyecto(
    id: String, titulo: String, descripcion: String, anio: String,
    estado: String, etiquetas: List<String>, relacionados: List<String>
) : Contenido(id, titulo, descripcion, anio, estado, etiquetas, relacionados) {
    override val tipo = TipoContenido.PROYECTO
    override fun fichaEstado(): String = "Fase: $estado  ·  Año: $anio"
}

class Capacidad(
    id: String, titulo: String, descripcion: String, anio: String,
    estado: String, etiquetas: List<String>, relacionados: List<String>
) : Contenido(id, titulo, descripcion, anio, estado, etiquetas, relacionados) {
    override val tipo = TipoContenido.CAPACIDAD
}

class Integrante(
    id: String, titulo: String, descripcion: String, anio: String,
    estado: String, etiquetas: List<String>, relacionados: List<String>
) : Contenido(id, titulo, descripcion, anio, estado, etiquetas, relacionados) {
    override val tipo = TipoContenido.INTEGRANTE
}

class Publicacion(
    id: String, titulo: String, descripcion: String, anio: String,
    estado: String, etiquetas: List<String>, relacionados: List<String>
) : Contenido(id, titulo, descripcion, anio, estado, etiquetas, relacionados) {
    override val tipo = TipoContenido.PUBLICACION
    override fun fichaEstado(): String = "Publicación: $estado  ·  Año: $anio"
}

class Actividad(
    id: String, titulo: String, descripcion: String, anio: String,
    estado: String, etiquetas: List<String>, relacionados: List<String>
) : Contenido(id, titulo, descripcion, anio, estado, etiquetas, relacionados) {
    override val tipo = TipoContenido.ACTIVIDAD
    override fun fichaEstado(): String = "Agenda: $estado  ·  Año: $anio"
    override fun textoContacto(): String = "Quiero participar"
}

class Formacion(
    id: String, titulo: String, descripcion: String, anio: String,
    estado: String, etiquetas: List<String>, relacionados: List<String>
) : Contenido(id, titulo, descripcion, anio, estado, etiquetas, relacionados) {
    override val tipo = TipoContenido.FORMACION
    override fun fichaEstado(): String = "Convocatoria: $estado  ·  Año: $anio"
    override fun textoContacto(): String = "Quiero inscribirme"
}

class Colaboracion(
    id: String, titulo: String, descripcion: String, anio: String,
    estado: String, etiquetas: List<String>, relacionados: List<String>
) : Contenido(id, titulo, descripcion, anio, estado, etiquetas, relacionados) {
    override val tipo = TipoContenido.COLABORACION
    override fun textoContacto(): String = "Quiero colaborar"
}
