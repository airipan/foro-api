package com.example.foro.controller;

import com.example.foro.dto.*;
import com.example.foro.service.TopicoService;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/topicos")
public class TopicoController {

    private final TopicoService service;

    public TopicoController(TopicoService service) {
        this.service = service;
    }

    // Create (POST /topicos) - requiere autenticación
    @PostMapping
    public ResponseEntity<TopicoResponseDTO> crear(@Valid @RequestBody TopicoCreateDTO dto) {
        TopicoResponseDTO created = service.crearTopico(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    // List all (GET /topicos) - público
    @GetMapping
    public ResponseEntity<List<TopicoResponseDTO>> listar() {
        return ResponseEntity.ok(service.listarTopicos());
    }

    // Get by id (GET /topicos/{id}) - público
    @GetMapping("/{id}")
    public ResponseEntity<TopicoResponseDTO> detalle(@PathVariable Long id) {
        return ResponseEntity.ok(service.obtenerPorId(id));
    }

    // Update (PUT /topicos/{id}) - requiere autenticación
    @PutMapping("/{id}")
    public ResponseEntity<TopicoResponseDTO> actualizar(@PathVariable Long id,
                                                        @Valid @RequestBody TopicoUpdateDTO dto) {
        return ResponseEntity.ok(service.actualizarTopico(id, dto));
    }

    // Delete (DELETE /topicos/{id}) - requiere autenticación
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        service.eliminarTopico(id);
        return ResponseEntity.noContent().build();
    }
}
