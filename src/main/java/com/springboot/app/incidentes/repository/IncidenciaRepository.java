package com.springboot.app.incidentes.repository;

import com.springboot.app.incidentes.enums.EstadoIncidencia;
import com.springboot.app.incidentes.enums.Prioridad;
import com.springboot.app.incidentes.model.Incidencia;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface IncidenciaRepository extends JpaRepository<Incidencia, Long> {

    @Query("""
            SELECT i
            FROM Incidencia i
            WHERE (:estado IS NULL OR i.estado = :estado)
              AND (:prioridad IS NULL OR i.prioridad = :prioridad)
              AND (:idCategoria IS NULL OR i.categoria.id = :idCategoria)
              AND LOWER(i.titulo) LIKE LOWER(CONCAT('%', :titulo, '%'))
            """)
    Page<Incidencia> buscarIncidencias(
            @Param("estado") EstadoIncidencia estado,
            @Param("prioridad") Prioridad prioridad,
            @Param("idCategoria") Long idCategoria,
            @Param("titulo") String titulo,
            Pageable pageable
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT i FROM Incidencia i WHERE i.id = :id")
    Optional<Incidencia> buscarParaActualizar(@Param("id") Long id);

}
