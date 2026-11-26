package com.veterinarias.veterinaria.repositories;

import com.veterinarias.veterinaria.models.Especialidad;
import com.veterinarias.veterinaria.models.Veterinario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface VeterinarioRepository extends JpaRepository<Veterinario, Integer> {

    // Todos los veterinarios asignados a una mascota
    @Query("""
           SELECT v
           FROM Veterinario v
           JOIN v.mascotas m
           WHERE m.idMascota = :mascotaId
           """)
    List<Veterinario> findByMascotaId(
            @Param("mascotaId") Integer mascotaId
    );

    // Buscar un veterinario específico asignado a una mascota
    @Query("""
           SELECT v
           FROM Veterinario v
           JOIN v.mascotas m
           WHERE v.idVeterinario = :vetId
           AND m.idMascota = :mascotaId
           """)
    Optional<Veterinario> findVeterinarioByIdAndMascotaId(
            @Param("vetId") Integer vetId,
            @Param("mascotaId") Integer mascotaId
    );

    // Todas las especialidades
    @Query("""
           SELECT v.especialidad
           FROM Veterinario v
           """)
    List<Especialidad> findAllEspecialidades();
}