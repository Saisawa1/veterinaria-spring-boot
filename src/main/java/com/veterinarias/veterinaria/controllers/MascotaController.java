package com.veterinarias.veterinaria.controllers;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;

import com.veterinarias.veterinaria.models.Especie;
import com.veterinarias.veterinaria.models.Mascota;
import com.veterinarias.veterinaria.services.MascotaServicio;

import jakarta.validation.Valid;

@Controller
@RequestMapping("/mascota")
public class MascotaController {

    private final MascotaServicio mascotaServicio;
    private final List<Especie> especieOptions = List.of(Especie.values());

    public MascotaController(MascotaServicio mascotaServicio) {
        this.mascotaServicio = mascotaServicio;
    }

    @GetMapping("/lista")
    public ModelAndView listarMascotas(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "5") int pageSize) {

        ModelAndView mav = new ModelAndView("mascota/lista");

        Page<Mascota> paginaMascotas =
                mascotaServicio.getMascotasPaginated(page - 1, pageSize);

        mav.addObject("mascotas", paginaMascotas.getContent());
        mav.addObject("currentPage", page);
        mav.addObject("totalPages", paginaMascotas.getTotalPages());
        mav.addObject("pageSize", pageSize);
        mav.addObject("resultado", "");

        return mav;
    }

    @GetMapping("/panel")
    public ModelAndView panelMascota(
            @RequestParam(defaultValue = "0") int id) {

        ModelAndView mav = new ModelAndView("mascota/panel");
        String resultado;

        if (id == 0) {
            mav.addObject("mascota", new Mascota());
            mav.addObject("botonIngresar", true);
            mav.addObject("editarYeliminar", false);
            mav.addObject("resultado", "");
        } else {
            Optional<Mascota> optional = mascotaServicio.buscar(id);
            Mascota mascota = optional.orElse(new Mascota());

            if (mascota.getIdMascota() == null) {
                resultado = "No se encontró una mascota con id: " + id;
                mav.addObject("botonIngresar", true);
                mav.addObject("editarYeliminar", false);
            } else {
                resultado = "Mascota encontrada: " + mascota.getNombre();
                mav.addObject("botonIngresar", false);
                mav.addObject("editarYeliminar", true);
            }

            mav.addObject("mascota", mascota);
            mav.addObject("resultado", resultado);
        }

        mav.addObject("especieOptions", especieOptions);
        return mav;
    }

    @PostMapping("/procesar")
    public String procesarMascota(
            @RequestParam("accion") String accion,
            @Valid @ModelAttribute("mascota") Mascota mascota,
            BindingResult bindingResult,
            Model model) {

        if (bindingResult.hasErrors()) {
            for (FieldError error : bindingResult.getFieldErrors()) {
                System.out.println("Field: " + error.getField());
                System.out.println("Error: " + error.getDefaultMessage());
            }

            model.addAttribute("especieOptions", especieOptions);

            if (accion.equals("ingresar")) {
                model.addAttribute("botonIngresar", true);
                model.addAttribute("editarYeliminar", false);
            } else {
                model.addAttribute("botonIngresar", false);
                model.addAttribute("editarYeliminar", true);
            }

            return "mascota/panel";
        }

        String resultado = "";
        Integer idMascota = mascota.getIdMascota();

        if (accion.equals("ingresar")) {
            int nuevoId = mascotaServicio.crear(mascota);
            resultado = "Se ingresó la mascota con id: " + nuevoId;

        } else if (accion.equals("editar")) {
            resultado = mascotaServicio.actualizar(mascota, idMascota);

        } else if (accion.equals("eliminar")) {
            // ✅ Con la cascada configurada en Mascota.java, esto borrará:
            // - El historial médico
            // - Las consultas
            // - Las relaciones con veterinarios
            // - La mascota misma
            resultado = mascotaServicio.eliminar(idMascota);
        }

        model.addAttribute("especieOptions", especieOptions);
        model.addAttribute("botonIngresar", true);
        model.addAttribute("editarYeliminar", false);
        model.addAttribute("resultado", resultado);
        model.addAttribute("mascota", new Mascota());

        return "mascota/panel";
    }

    @GetMapping("/buscar")
    public ModelAndView buscarMascota(
            @RequestParam int id) {

        ModelAndView mav = new ModelAndView("mascota/panel");
        String resultado;

        Optional<Mascota> optional = mascotaServicio.buscar(id);
        Mascota mascota = optional.orElse(new Mascota());

        if (mascota.getIdMascota() == null) {
            resultado = "No se encontró mascota con id: " + id;
            mav.addObject("botonIngresar", true);
            mav.addObject("editarYeliminar", false);
        } else {
            resultado = "Mascota encontrada: " + mascota.getNombre();
            mav.addObject("botonIngresar", false);
            mav.addObject("editarYeliminar", true);
        }

        mav.addObject("mascota", mascota);
        mav.addObject("resultado", resultado);
        mav.addObject("especieOptions", especieOptions);

        return mav;
    }
}
