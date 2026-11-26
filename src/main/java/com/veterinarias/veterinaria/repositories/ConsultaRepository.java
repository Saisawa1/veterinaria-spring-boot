package com.veterinarias.veterinaria.repositories;

import com.veterinarias.veterinaria.models.Consulta;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

public interface ConsultaRepository extends JpaRepository<Consulta, Integer> {

    // Listar consultas de una mascota con paginación
    @Query("SELECT c FROM Consulta c WHERE c.mascota.idMascota = :mascotaId")
    Page<Consulta> findByMascotaId(@Param("mascotaId") Integer mascotaId,
                                   Pageable pageable);

    // Buscar una consulta específica por su id y el id de la mascota
    @Query("""
           SELECT c
           FROM Consulta c
           WHERE c.idConsulta = :id
           AND c.mascota.idMascota = :mascotaId
           """)
    Optional<Consulta> findConsultaByIdAndMascotaId(
            @Param("id") Integer id,
            @Param("mascotaId") Integer mascotaId
    );

    // Buscar primer consulta de una mascota
    @Query("""
           SELECT c
           FROM Consulta c
           WHERE c.mascota.idMascota = :mascotaId
           ORDER BY c.idConsulta ASC
           """)
    Optional<Consulta> buscarPorMascota(
            @Param("mascotaId") Integer mascotaId
    );

    // Total de consultas de una mascota
    @Query("""
           SELECT COUNT(c)
           FROM Consulta c
           WHERE c.mascota.idMascota = :mascotaId
           """)
    Integer getTotalConsultasByMascotaId(
            @Param("mascotaId") Integer mascotaId
    );

    // Eliminar consulta dado su id y el id de la mascota
    @Modifying
    @Transactional
    @Query("""
           DELETE FROM Consulta c
           WHERE c.idConsulta = :consultaId
           AND c.mascota.idMascota = :mascotaId
           """)
    void deleteConsultaByIdAndMascotaId(
            @Param("consultaId") Integer consultaId,
            @Param("mascotaId") Integer mascotaId
    );
}
