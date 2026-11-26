package com.veterinarias.veterinaria.services;

import com.veterinarias.veterinaria.models.Mascota;
import com.veterinarias.veterinaria.repositories.MascotaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class MascotaServicio implements DAO<Mascota> {

    private final MascotaRepository mascotaRepositorio;

    public MascotaServicio(MascotaRepository mascotaRepositorio) {
        this.mascotaRepositorio = mascotaRepositorio;
    }

    @Override
    public List<Mascota> list() {
        return mascotaRepositorio.findAll();
    }

    @Override
    public Integer crear(Mascota mascota) {
        Mascota mascotaCreada = mascotaRepositorio.save(mascota);
        return mascotaCreada.getIdMascota();
    }

    @Override
    public Optional<Mascota> buscar(Integer id) {
        return mascotaRepositorio.findById(id);
    }

    @Override
    public String actualizar(Mascota mascota, Integer id) {

        String resultado;

        Optional<Mascota> optionalMascota =
                mascotaRepositorio.findById(id);

        if (optionalMascota.isPresent()) {

            Mascota existingMascota =
                    optionalMascota.get();

            existingMascota.setNombre(mascota.getNombre());
            existingMascota.setEspecie(mascota.getEspecie());
            existingMascota.setRaza(mascota.getRaza());
            existingMascota.setEdadAnios(mascota.getEdadAnios());
            existingMascota.setActivo(mascota.getActivo());

            Mascota mascotaActualizada =
                    mascotaRepositorio.save(existingMascota);

            resultado =
                    "Se actualizó la mascota con id: "
                            + mascotaActualizada.getIdMascota();

        } else {

            resultado =
                    "No se encontró la mascota con id: " + id;
        }

        return resultado;
    }

    @Override
    public String eliminar(Integer id) {

        String resultado;

        Optional<Mascota> optionalMascota =
                mascotaRepositorio.findById(id);

        if (optionalMascota.isPresent()) {

            mascotaRepositorio.deleteById(id);

            resultado =
                    "Se eliminó la mascota con id: " + id;

        } else {

            resultado =
                    "No se encontró la mascota con id: " + id;
        }

        return resultado;
    }

    @Override
    public Integer getTotalElements() {
        return Math.toIntExact(mascotaRepositorio.count());
    }

    @Override
    public List<Mascota> myPagination(
            int pageNumber,
            int pageSize) {

        Pageable pageable =
                PageRequest.of(pageNumber, pageSize);

        return mascotaRepositorio
                .findAll(pageable)
                .getContent();
    }

    // Paginación para el listado general
    public Page<Mascota> getMascotasPaginated(
            int pageNumber,
            int pageSize) {

        Pageable pageable =
                PageRequest.of(pageNumber, pageSize);

        return mascotaRepositorio.findAll(pageable);
    }
}