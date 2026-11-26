package com.veterinarias.veterinaria.services;
 
import com.veterinarias.veterinaria.models.HistorialMedico;
import com.veterinarias.veterinaria.repositories.HistorialMedicoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
 
import java.util.List;
import java.util.Optional;
 
@Service
public class HistorialMedicoServicio implements DAO<HistorialMedico> {
 
    private final HistorialMedicoRepository historialMedicoRepository;
 
    public HistorialMedicoServicio(
            HistorialMedicoRepository historialMedicoRepository) {
        this.historialMedicoRepository = historialMedicoRepository;
    }
 
    @Override
    public List<HistorialMedico> list() {
        return historialMedicoRepository.findAll();
    }
 
    @Override
    public Integer crear(HistorialMedico historialMedico) {
        HistorialMedico creado = historialMedicoRepository.save(historialMedico);
        return creado.getIdHistorial();
    }
 
    @Override
    public Optional<HistorialMedico> buscar(Integer id) {
        return historialMedicoRepository.findById(id);
    }
 
    @Override
    public String actualizar(HistorialMedico historialMedico, Integer id) {
 
        String resultado;
 
        Optional<HistorialMedico> optional =
                historialMedicoRepository.findById(id);
 
        if (optional.isPresent()) {
 
            HistorialMedico existing = optional.get();
 
            existing.setFechaApertura(historialMedico.getFechaApertura());
            existing.setAlergias(historialMedico.getAlergias());
            existing.setPesoKg(historialMedico.getPesoKg());
            existing.setObservaciones(historialMedico.getObservaciones());
 
            HistorialMedico actualizado =
                    historialMedicoRepository.save(existing);
 
            resultado = "Se actualizó el historial con id: "
                        + actualizado.getIdHistorial();
 
        } else {
            resultado = "No se encontró el historial con id: " + id;
        }
 
        return resultado;
    }
 
    // ✅ Contrato DAO: elimina por id del historial
    @Transactional
    @Override
    public String eliminar(Integer idHistorial) {
 
        String resultado;
 
        Optional<HistorialMedico> optional =
                historialMedicoRepository.findById(idHistorial);
 
        if (optional.isPresent()) {
            historialMedicoRepository.deleteById(idHistorial);
            resultado = "Se eliminó el historial con id: " + idHistorial;
        } else {
            resultado = "No se encontró el historial con id: " + idHistorial;
        }
 
        return resultado;
    }
 
    // ✅ Método separado: elimina el historial de una mascota por su mascotaId
    @Transactional
    public String eliminarPorMascotaId(Integer mascotaId) {
 
        String resultado;
 
        Optional<HistorialMedico> optional =
                historialMedicoRepository.buscarPorMascota(mascotaId);
 
        if (optional.isPresent()) {
 
            HistorialMedico historial = optional.get();
            Integer idHistorial = historial.getIdHistorial();
 
            historialMedicoRepository
                    .deleteHistorialByIdAndMascotaId(idHistorial, mascotaId);
 
            resultado = "Se eliminó el historial de la mascota con ID: "
                        + mascotaId;
 
        } else {
            resultado = "No se pudo eliminar el historial de la mascota con ID: "
                        + mascotaId;
        }
 
        return resultado;
    }
 
    @Override
    public Integer getTotalElements() {
        return Math.toIntExact(historialMedicoRepository.count());
    }
 
    @Override
    public List<HistorialMedico> myPagination(int pageNumber, int pageSize) {
        return List.of();
    }
 
    // Buscar historial por ID de mascota
    public Optional<HistorialMedico> buscarPorMascotaId(Integer mascotaId) {
        return historialMedicoRepository.buscarPorMascota(mascotaId);
    }
}