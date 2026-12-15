package com.innovamadera.backend.controller;

import com.innovamadera.backend.entity.ContactoEntity;
import com.innovamadera.backend.repository.ContactoRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/contactos")
@CrossOrigin(origins = "*")
public class ContactoController {

    private final ContactoRepository repository;

    public ContactoController(ContactoRepository repository) {
        this.repository = repository;
    }

    // GET /api/contactos - Obtener todos los registros
    @GetMapping
    public List<ContactoEntity> listarTodos() {
        return repository.findAll();
    }

    // GET /api/contactos/{id} - Obtener por ID
    @GetMapping("/{id}")
    public ResponseEntity<ContactoEntity> obtenerPorId(@PathVariable Long id) {
        return repository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // POST /api/contactos - Crear un nuevo contacto
    @PostMapping
    public ResponseEntity<ContactoEntity> crear(@Valid @RequestBody ContactoEntity contacto) {
        contacto.setId(null); // un POST siempre crea: evita sobrescribir otro registro
        ContactoEntity nuevo = repository.save(contacto);
        return ResponseEntity.status(HttpStatus.CREATED).body(nuevo);
    }

    // PUT /api/contactos/{id} - Actualizar contacto existente
    @PutMapping("/{id}")
    public ResponseEntity<ContactoEntity> actualizar(@PathVariable Long id, @Valid @RequestBody ContactoEntity detalles) {
        return repository.findById(id).map(existente -> {
            existente.setNombre(detalles.getNombre());
            existente.setEmail(detalles.getEmail());
            existente.setTelefono(detalles.getTelefono());
            existente.setEmpresa(detalles.getEmpresa());
            existente.setInteres(detalles.getInteres());
            existente.setMensaje(detalles.getMensaje());
            ContactoEntity actualizado = repository.save(existente);
            return ResponseEntity.ok(actualizado);
        }).orElse(ResponseEntity.notFound().build());
    }

    // DELETE /api/contactos/{id} - Eliminar contacto
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        if (repository.existsById(id)) {
            repository.deleteById(id);
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
}
