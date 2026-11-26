package com.veterinarias.veterinaria.repositories;

import com.veterinarias.veterinaria.models.Mascota;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MascotaRepository extends JpaRepository<Mascota, Integer> {

    // Paginación del listado general
    Page<Mascota> findAll(Pageable pageable);

}