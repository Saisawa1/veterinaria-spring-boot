package com.veterinarias.veterinaria.repositories;
 
import com.veterinarias.veterinaria.models.HistorialMedico;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;
 
import java.util.Optional;
 
public interface HistorialMedicoRepository extends JpaRepository<HistorialMedico, Integer> {
 
    // Buscar historial por ID de mascota
    @Query("SELECT h FROM HistorialMedico h WHERE h.mascota.idMascota = :mascotaId")
    Optional<HistorialMedico> buscarPorMascota(@Param("mascotaId") Integer mascotaId);
 
    // Eliminar historial dado el id del historial y el id de la mascota
    @Modifying
    @Transactional
    @Query("DELETE FROM HistorialMedico h WHERE h.idHistorial = :historialId AND h.mascota.idMascota = :mascotaId")
    void deleteHistorialByIdAndMascotaId(@Param("historialId") Integer historialId,
                                         @Param("mascotaId")   Integer mascotaId);
}
 
