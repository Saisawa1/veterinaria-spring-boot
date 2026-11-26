package com.veterinarias.veterinaria.services;
 
import com.veterinarias.veterinaria.models.Consulta;
import com.veterinarias.veterinaria.repositories.ConsultaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
 
import java.util.List;
import java.util.Optional;
 
@Service
public class ConsultaServicio implements DAO<Consulta> {
 
    private final ConsultaRepository consultaRepository;
 
    public ConsultaServicio(ConsultaRepository consultaRepository) {
        this.consultaRepository = consultaRepository;
    }
 
    @Override
    public List<Consulta> list() {
        return consultaRepository.findAll();
    }
 
    @Override
    public Integer crear(Consulta consulta) {
        Consulta consultaCreada = consultaRepository.save(consulta);
        return consultaCreada.getIdConsulta();
    }
 
    @Override
    public Optional<Consulta> buscar(Integer id) {
        return consultaRepository.findById(id);
    }
 
    @Override
    public String actualizar(Consulta consulta, Integer id) {
 
        String resultado;
 
        Optional<Consulta> optional = consultaRepository.findById(id);
 
        if (optional.isPresent()) {
 
            Consulta existing = optional.get();
 
            existing.setTipoConsulta(consulta.getTipoConsulta());
            existing.setFechaConsulta(consulta.getFechaConsulta());
            existing.setCostoTotal(consulta.getCostoTotal());
            existing.setDiagnostico(consulta.getDiagnostico());
            existing.setEstadoConsulta(consulta.getEstadoConsulta());
 
            Consulta actualizada = consultaRepository.save(existing);
 
            resultado = "Se actualizó la consulta con id: "
                        + actualizada.getIdConsulta();
 
        } else {
            resultado = "No se encontró la consulta con id: " + id;
        }
 
        return resultado;
    }
 
    // ✅ Contrato DAO: elimina por id de la consulta
    @Override
    public String eliminar(Integer idConsulta) {
 
        String resultado;
 
        Optional<Consulta> optional = consultaRepository.findById(idConsulta);
 
        if (optional.isPresent()) {
            consultaRepository.deleteById(idConsulta);
            resultado = "Se eliminó la consulta con id: " + idConsulta;
        } else {
            resultado = "No se encontró la consulta con id: " + idConsulta;
        }
 
        return resultado;
    }
 
    // ✅ Método separado: elimina la primera consulta de una mascota
    public String eliminarPorMascotaId(Integer mascotaId) {
 
        String resultado;
 
        Optional<Consulta> optional =
                consultaRepository.buscarPorMascota(mascotaId);
 
        if (optional.isPresent()) {
 
            Consulta consulta = optional.get();
            Integer idConsulta = consulta.getIdConsulta();
 
            consultaRepository.deleteConsultaByIdAndMascotaId(
                    idConsulta, mascotaId);
 
            resultado = "Se eliminó la consulta de la mascota con ID: "
                        + mascotaId;
        } else {
            resultado = "No se pudo eliminar la consulta de la mascota con ID: "
                        + mascotaId;
        }
 
        return resultado;
    }
 
    @Override
    public Integer getTotalElements() {
        return Math.toIntExact(consultaRepository.count());
    }
 
    @Override
    public List<Consulta> myPagination(int pageNumber, int pageSize) {
        Pageable pageable = PageRequest.of(pageNumber, pageSize);
        return consultaRepository.findAll(pageable).getContent();
    }
 
    // Paginación de consultas por mascota
    public Page<Consulta> paginateByMascotaId(Integer mascotaId,
                                               int page,
                                               int pageSize) {
        Pageable pageable = PageRequest.of(page, pageSize);
        return consultaRepository.findByMascotaId(mascotaId, pageable);
    }
 
    // Buscar primera consulta de una mascota
    public Optional<Consulta> buscarPorMascotaId(Integer mascotaId) {
        return consultaRepository.buscarPorMascota(mascotaId);
    }
 
    // Total de consultas de una mascota
    public Integer getTotalConsultasByMascotaId(Integer mascotaId) {
        return consultaRepository.getTotalConsultasByMascotaId(mascotaId);
    }
 
    // Buscar consulta específica por id y mascota
    public Optional<Consulta> findConsultaByIdAndMascotaId(Integer id,
                                                            Integer mascotaId) {
        return consultaRepository.findConsultaByIdAndMascotaId(id, mascotaId);
    }
}