package com.springboot.app.incidentes.controller;

import com.springboot.app.incidentes.dto.request.EstadoIncidenciaRequest;
import com.springboot.app.incidentes.dto.request.IncidenciaRequest;
import com.springboot.app.incidentes.dto.response.IncidenciaResponse;
import com.springboot.app.incidentes.enums.EstadoIncidencia;
import com.springboot.app.incidentes.enums.Prioridad;
import com.springboot.app.incidentes.service.IncidenciaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/incidencias")
@RequiredArgsConstructor
public class IncidenciaController {

    private final IncidenciaService incidenciaService;

    @GetMapping
    public ResponseEntity<Page<IncidenciaResponse>> listarIncidencias(
            @RequestParam(required = false) EstadoIncidencia estado,
            @RequestParam(required = false) Prioridad prioridad,
            @RequestParam(required = false) Long idCategoria,
            @RequestParam(required = false) String titulo,
            @PageableDefault(size = 10, sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        return ResponseEntity.ok(incidenciaService.listarIncidencias(estado, prioridad, idCategoria, titulo, pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<IncidenciaResponse> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(incidenciaService.obtenerPorId(id));
    }

    @PostMapping
    public ResponseEntity<IncidenciaResponse> crearIncidencia(
            @Valid @RequestBody IncidenciaRequest request, Authentication authentication) {
        IncidenciaResponse incidencia = incidenciaService.crearIncidencia(request, authentication.getName());
        return ResponseEntity.status(HttpStatus.CREATED).body(incidencia);
    }

    @PutMapping("/{id}")
    public ResponseEntity<IncidenciaResponse> actualizarIncidencia(
            @PathVariable Long id, @Valid @RequestBody IncidenciaRequest request) {
        return ResponseEntity.ok(incidenciaService.actualizarIncidencia(id, request));
    }

    @PatchMapping("/{id}/estado")
    public ResponseEntity<IncidenciaResponse> cambiarEstado(
            @PathVariable Long id, @Valid @RequestBody EstadoIncidenciaRequest request) {
        return ResponseEntity.ok(incidenciaService.cambiarEstado(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarIncidencia(@PathVariable Long id) {
        incidenciaService.eliminarIncidencia(id);
        return ResponseEntity.noContent().build();
    }

}
