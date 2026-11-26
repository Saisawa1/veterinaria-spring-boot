package com.veterinarias.veterinaria.services;

import com.veterinarias.veterinaria.models.Mascota;
import com.veterinarias.veterinaria.models.Veterinario;
import com.veterinarias.veterinaria.repositories.MascotaRepository;
import com.veterinarias.veterinaria.repositories.VeterinarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class VeterinarioServicio implements DAO<Veterinario> {

    private final VeterinarioRepository veterinarioRepository;
    private final MascotaRepository mascotaRepository;

    public VeterinarioServicio(
            VeterinarioRepository veterinarioRepository,
            MascotaRepository mascotaRepository) {

        this.veterinarioRepository = veterinarioRepository;
        this.mascotaRepository = mascotaRepository;
    }

    @Override
    public List<Veterinario> list() {
        return veterinarioRepository.findAll();
    }

    @Override
    public Integer crear(Veterinario veterinario) {

        Veterinario creado =
                veterinarioRepository.save(veterinario);

        return creado.getIdVeterinario();
    }

    @Override
    public Optional<Veterinario> buscar(Integer id) {
        return veterinarioRepository.findById(id);
    }

    @Override
    public String actualizar(
            Veterinario veterinario,
            Integer id) {

        String resultado;

        Optional<Veterinario> optional =
                veterinarioRepository.findById(id);

        if (optional.isPresent()) {

            Veterinario existing =
                    optional.get();

            existing.setNombreCompleto(
                    veterinario.getNombreCompleto());

            existing.setEspecialidad(
                    veterinario.getEspecialidad());

            existing.setNumeroLicencia(
                    veterinario.getNumeroLicencia());

            existing.setDisponible(
                    veterinario.getDisponible());

            existing.setTelefono(
                    veterinario.getTelefono());

            Veterinario actualizado =
                    veterinarioRepository.save(existing);

            resultado =
                    "Se actualizó el veterinario con id: "
                            + actualizado.getIdVeterinario();

        } else {

            resultado =
                    "No se encontró el veterinario con id: "
                            + id;
        }

        return resultado;
    }

    @Transactional
    @Override
    public String eliminar(Integer id) {

        String resultado;

        Optional<Veterinario> optional =
                veterinarioRepository.findById(id);

        if (optional.isPresent()) {

            Veterinario veterinario =
                    optional.get();

            List<Mascota> mascotas =
                    List.copyOf(veterinario.getMascotas());

            for (Mascota mascota : mascotas) {

                mascota.getVeterinarios()
                        .remove(veterinario);

                mascotaRepository.save(mascota);
            }

            veterinarioRepository.deleteById(id);

            resultado =
                    "Se eliminó el veterinario con id: "
                            + id;

        } else {

            resultado =
                    "No se encontró el veterinario con id: "
                            + id;
        }

        return resultado;
    }

    @Override
    public Integer getTotalElements() {
        return Math.toIntExact(
                veterinarioRepository.count());
    }

    @Override
    public List<Veterinario> myPagination(
            int pageNumber,
            int pageSize) {

        return List.of();
    }

    // Listar veterinarios asignados a una mascota
    public List<Veterinario> findByMascotaId(
            Integer mascotaId) {

        return veterinarioRepository
                .findByMascotaId(mascotaId);
    }

    // Buscar veterinario específico asignado a una mascota
    public Optional<Veterinario> findVeterinarioByIdAndMascotaId(
            Integer vetId,
            Integer mascotaId) {

        return veterinarioRepository
                .findVeterinarioByIdAndMascotaId(
                        vetId,
                        mascotaId
                );
    }

    // Asignar veterinario a mascota
    @Transactional
    public String asignarAMascota(
            Integer vetId,
            Integer mascotaId) {

        Optional<Veterinario> optVet =
                veterinarioRepository.findById(vetId);

        Optional<Mascota> optMascota =
                mascotaRepository.findById(mascotaId);

        if (optVet.isPresent() &&
            optMascota.isPresent()) {

            Mascota mascota =
                    optMascota.get();

            mascota.getVeterinarios()
                    .add(optVet.get());

            mascotaRepository.save(mascota);

            return "Se asignó el veterinario "
                    + vetId
                    + " a la mascota "
                    + mascotaId;
        }

        return "No se pudo asignar: verifique los IDs";
    }
}