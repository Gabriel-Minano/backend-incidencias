package com.springboot.app.incidentes.service;

import com.springboot.app.incidentes.dto.request.EstadoIncidenciaRequest;
import com.springboot.app.incidentes.dto.request.IncidenciaRequest;
import com.springboot.app.incidentes.dto.response.IncidenciaResponse;
import com.springboot.app.incidentes.enums.EstadoIncidencia;
import com.springboot.app.incidentes.enums.Prioridad;
import com.springboot.app.incidentes.exception.BusinessException;
import com.springboot.app.incidentes.exception.ResourceNotFoundException;
import com.springboot.app.incidentes.model.Incidencia;
import com.springboot.app.incidentes.model.Usuario;
import com.springboot.app.incidentes.repository.IncidenciaRepository;
import com.springboot.app.incidentes.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.authentication.DisabledException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class IncidenciaService {

    private final IncidenciaRepository incidenciaRepository;

    private final UsuarioRepository usuarioRepository;

    private final CategoriaService categoriaService;

    private final UsuarioService usuarioService;

    public Page<IncidenciaResponse> listarIncidencias(
            EstadoIncidencia estado, Prioridad prioridad, Long idCategoria, String titulo, Pageable pageable) {
        Set<String> camposOrdenables = Set.of("id", "titulo", "prioridad", "estado", "fechaRegistro", "fechaResolucion");
        for (Sort.Order orden : pageable.getSort()) {
            if (!camposOrdenables.contains(orden.getProperty())) {
                throw new BusinessException("Campo de ordenamiento no permitido: " + orden.getProperty());
            }
        }
        String filtroTitulo = titulo == null ? "" : titulo.trim();
        return incidenciaRepository.buscarIncidencias(estado, prioridad, idCategoria, filtroTitulo, pageable)
                .map(this::toResponse);
    }

    public IncidenciaResponse obtenerPorId(Long id) {
        Incidencia incidencia = incidenciaRepository.findById(id).orElseThrow(
                () -> new ResourceNotFoundException("Incidencia no encontrada con el id: " + id)
        );
        return toResponse(incidencia);
    }

    @Transactional
    public IncidenciaResponse crearIncidencia(IncidenciaRequest request, String email) {
        Usuario usuario = usuarioRepository.findByEmailIgnoreCase(email).orElseThrow(
                () -> new DisabledException("Usuario no disponible")
        );
        if (!Boolean.TRUE.equals(usuario.getActivo())) {
            throw new DisabledException("Usuario inactivo");
        }

        Incidencia incidencia = new Incidencia();
        incidencia.setTitulo(request.titulo().trim());
        incidencia.setDescripcion(request.descripcion().trim());
        incidencia.setPrioridad(request.prioridad());
        incidencia.setCategoria(categoriaService.buscarCategoriaActiva(request.idCategoria()));
        incidencia.setUsuario(usuario);
        return toResponse(incidenciaRepository.save(incidencia));
    }

    @Transactional
    public IncidenciaResponse actualizarIncidencia(Long id, IncidenciaRequest request) {
        Incidencia incidencia = buscarParaActualizar(id);
        validarModificable(incidencia);
        incidencia.setTitulo(request.titulo().trim());
        incidencia.setDescripcion(request.descripcion().trim());
        incidencia.setPrioridad(request.prioridad());
        incidencia.setCategoria(categoriaService.buscarCategoriaActiva(request.idCategoria()));
        return toResponse(incidenciaRepository.save(incidencia));
    }

    @Transactional
    public IncidenciaResponse cambiarEstado(Long id, EstadoIncidenciaRequest request) {
        Incidencia incidencia = buscarParaActualizar(id);
        validarModificable(incidencia);
        EstadoIncidencia nuevoEstado = request.estado();

        if (nuevoEstado == EstadoIncidencia.CERRADO && incidencia.getEstado() != EstadoIncidencia.RESUELTO) {
            throw new BusinessException("Solo se pueden cerrar incidencias previamente resueltas");
        }

        if (nuevoEstado == EstadoIncidencia.RESUELTO) {
            if (request.solucion() == null || request.solucion().isBlank()) {
                throw new BusinessException("Debe registrar una solución para resolver la incidencia");
            }
            incidencia.setSolucion(request.solucion().trim());
            if (incidencia.getEstado() != EstadoIncidencia.RESUELTO) {
                incidencia.setFechaResolucion(LocalDateTime.now().truncatedTo(ChronoUnit.MICROS));
            }
        } else if (nuevoEstado != EstadoIncidencia.CERRADO) {
            incidencia.setSolucion(null);
            incidencia.setFechaResolucion(null);
        }

        incidencia.setEstado(nuevoEstado);
        return toResponse(incidenciaRepository.save(incidencia));
    }

    @Transactional
    public void eliminarIncidencia(Long id) {
        incidenciaRepository.delete(buscarParaActualizar(id));
    }

    private Incidencia buscarParaActualizar(Long id) {
        return incidenciaRepository.buscarParaActualizar(id).orElseThrow(
                () -> new ResourceNotFoundException("Incidencia no encontrada con el id: " + id)
        );
    }

    private void validarModificable(Incidencia incidencia) {
        if (incidencia.getEstado() == EstadoIncidencia.CERRADO) {
            throw new BusinessException("Las incidencias cerradas no pueden modificarse");
        }
    }

    private IncidenciaResponse toResponse(Incidencia incidencia) {
        return new IncidenciaResponse(
                incidencia.getId(), incidencia.getTitulo(), incidencia.getDescripcion(),
                incidencia.getPrioridad(), incidencia.getEstado(), incidencia.getFechaRegistro(),
                incidencia.getFechaResolucion(), incidencia.getSolucion(),
                categoriaService.toResponse(incidencia.getCategoria()),
                usuarioService.toResponse(incidencia.getUsuario())
        );
    }

}
