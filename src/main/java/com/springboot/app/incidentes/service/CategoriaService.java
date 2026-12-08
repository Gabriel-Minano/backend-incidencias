package com.springboot.app.incidentes.service;

import com.springboot.app.incidentes.dto.request.CategoriaRequest;
import com.springboot.app.incidentes.dto.response.CategoriaResponse;
import com.springboot.app.incidentes.exception.BusinessException;
import com.springboot.app.incidentes.exception.DuplicateResourceException;
import com.springboot.app.incidentes.exception.ResourceNotFoundException;
import com.springboot.app.incidentes.model.Categoria;
import com.springboot.app.incidentes.repository.CategoriaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CategoriaService {

    private final CategoriaRepository categoriaRepository;

    public Page<CategoriaResponse> listarCategorias(Pageable pageable) {
        return categoriaRepository.findAll(pageable).map(this::toResponse);
    }

    public List<CategoriaResponse> listarActivas() {

        List<CategoriaResponse> categorias = new ArrayList<>();

        for (Categoria categoria : categoriaRepository.findByActivoTrueOrderByNombreAsc()) {
            categorias.add(toResponse(categoria));
        }

        return categorias;
    }

    public CategoriaResponse obtenerPorId(Long id) {
        return toResponse(buscarCategoriaPorId(id));
    }

    public Categoria buscarCategoriaPorId(Long id) {
        return categoriaRepository.findById(id).orElseThrow(
                () -> new ResourceNotFoundException("Categoría no encontrada con el id: " + id)
        );
    }

    public Categoria buscarCategoriaActiva(Long id) {
        Categoria categoria = buscarCategoriaPorId(id);
        if (!Boolean.TRUE.equals(categoria.getActivo())) {
            throw new BusinessException("La categoría está desactivada");
        }
        return categoria;
    }

    @Transactional
    public CategoriaResponse crearCategoria(CategoriaRequest request) {
        String nombre = request.nombre().trim();
        if (categoriaRepository.existsByNombreIgnoreCase(nombre)) {
            throw new DuplicateResourceException("El nombre de la categoría ya existe");
        }
        Categoria categoria = new Categoria();
        categoria.setNombre(nombre);
        categoria.setDescripcion(request.descripcion());
        return toResponse(categoriaRepository.save(categoria));
    }

    @Transactional
    public CategoriaResponse actualizarCategoria(Long id, CategoriaRequest request) {
        Categoria categoria = buscarCategoriaPorId(id);
        String nombre = request.nombre().trim();
        if (categoriaRepository.existsByNombreIgnoreCaseAndIdNot(nombre, id)) {
            throw new DuplicateResourceException("El nombre de la categoría ya existe");
        }
        categoria.setNombre(nombre);
        categoria.setDescripcion(request.descripcion());
        return toResponse(categoriaRepository.save(categoria));
    }

    @Transactional
    public void desactivarCategoria(Long id) {
        Categoria categoria = buscarCategoriaPorId(id);
        categoria.setActivo(false);
        categoriaRepository.save(categoria);
    }

    @Transactional
    public CategoriaResponse reactivarCategoria(Long id) {
        Categoria categoria = buscarCategoriaPorId(id);
        categoria.setActivo(true);
        return toResponse(categoriaRepository.save(categoria));
    }

    public CategoriaResponse toResponse(Categoria categoria) {
        return new CategoriaResponse(
                categoria.getId(), categoria.getNombre(), categoria.getDescripcion(), categoria.getActivo()
        );
    }

}
