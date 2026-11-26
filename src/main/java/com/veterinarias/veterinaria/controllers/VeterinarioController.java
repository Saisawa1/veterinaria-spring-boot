package com.veterinarias.veterinaria.controllers;

import com.veterinarias.veterinaria.models.Especialidad;
import com.veterinarias.veterinaria.models.Mascota;
import com.veterinarias.veterinaria.models.Veterinario;
import com.veterinarias.veterinaria.services.MascotaServicio;
import com.veterinarias.veterinaria.services.VeterinarioServicio;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/veterinario")
public class VeterinarioController {

    private final MascotaServicio mascotaServicio;
    private final VeterinarioServicio veterinarioServicio;

    private final List<Especialidad> especialidadOptions =
            List.of(Especialidad.values());

    public VeterinarioController(
            MascotaServicio mascotaServicio,
            VeterinarioServicio veterinarioServicio) {

        this.mascotaServicio = mascotaServicio;
        this.veterinarioServicio = veterinarioServicio;
    }

    @GetMapping("/ingresar")
    public ModelAndView ingresarVeterinario(@RequestParam int id) {

        ModelAndView mav = new ModelAndView();

        String resultado = "";

        Optional<Mascota> mascotaOptional =
                mascotaServicio.buscar(id);

        Mascota mascota =
                mascotaOptional.orElse(new Mascota());

        if (mascota.getIdMascota() == null) {

            resultado =
                    "No se encontró una mascota con id: " + id;

            mav.setViewName("mascota/panel");
            mav.addObject("resultado", resultado);
            mav.addObject("mascota", new Mascota());
            mav.addObject("botonIngresar", true);
            mav.addObject("editarYeliminar", false);

            return mav;
        }

        List<Veterinario> veterinariosAsignados =
                veterinarioServicio.findByMascotaId(id);

        List<Veterinario> todosVeterinarios =
                veterinarioServicio.list();

        mav.setViewName("veterinario/panel");
        mav.addObject("veterinario", new Veterinario());
        mav.addObject("mascotaid", id);
        mav.addObject("mascota", mascota);
        mav.addObject("veterinariosAsignados", veterinariosAsignados);
        mav.addObject("todosVeterinarios", todosVeterinarios);
        mav.addObject("especialidadOptions", especialidadOptions);
        mav.addObject("botonIngresar", true);
        mav.addObject("editarYeliminar", false);
        mav.addObject("resultado",
                "Veterinarios de: " + mascota.getNombre());

        return mav;
    }

    @PostMapping("/procesar")
public String procesarVeterinario(
        @RequestParam("accion") String accion,
        // ¡EL CAMBIO VA AQUÍ! Pasamos a Integer y permitimos que sea opcional
        @RequestParam(value = "id", required = false) Integer id,
        @RequestParam("mascotaid") int mascotaid,
        @Valid @ModelAttribute("veterinario") Veterinario veterinario,
        BindingResult bindingResult,
        Model model) {

    if (bindingResult.hasErrors()) {

        for (FieldError error : bindingResult.getFieldErrors()) {
            System.out.println("Field: " + error.getField());
            System.out.println("Error: " + error.getDefaultMessage());
        }

        model.addAttribute("mascotaid", mascotaid);
        model.addAttribute("especialidadOptions", especialidadOptions);
        model.addAttribute(
                "veterinariosAsignados",
                veterinarioServicio.findByMascotaId(mascotaid)
        );
        model.addAttribute(
                "todosVeterinarios",
                veterinarioServicio.list()
        );

        if (accion.equals("ingresar")) {
            model.addAttribute("botonIngresar", true);
            model.addAttribute("editarYeliminar", false);
        } else {
            model.addAttribute("botonIngresar", false);
            model.addAttribute("editarYeliminar", true);
        }

        return "veterinario/panel";
    }
    
    

        String resultado = "";

        if (accion.equals("ingresar")) {

            int nuevoId =
                    veterinarioServicio.crear(veterinario);

            resultado =
                    veterinarioServicio.asignarAMascota(
                            nuevoId,
                            mascotaid
                    );

            resultado +=
                    " | Veterinario creado id: " + nuevoId;

        } else if (accion.equals("editar")) {

            resultado =
                    veterinarioServicio.actualizar(
                            veterinario,
                            id
                    );

        } else if (accion.equals("eliminar")) {

            resultado =
                    veterinarioServicio.eliminar(id);
        }

        model.addAttribute("botonIngresar", true);
        model.addAttribute("editarYeliminar", false);
        model.addAttribute("resultado", resultado);
        model.addAttribute("mascotaid", mascotaid);
        model.addAttribute("especialidadOptions", especialidadOptions);
        model.addAttribute(
                "veterinariosAsignados",
                veterinarioServicio.findByMascotaId(mascotaid)
        );
        model.addAttribute(
                "todosVeterinarios",
                veterinarioServicio.list()
        );
        model.addAttribute(
                "veterinario",
                new Veterinario()
        );

        return "veterinario/panel";
    }

    @GetMapping("/buscarVeterinario")
    public ModelAndView buscarVeterinario(
            @RequestParam int mascotaid,
            @RequestParam int id) {

        ModelAndView mav =
                new ModelAndView("veterinario/panel");

        String resultado = "";

        Optional<Veterinario> optional =
                veterinarioServicio.findVeterinarioByIdAndMascotaId(
                        id,
                        mascotaid
                );

        Veterinario veterinario =
                optional.orElse(new Veterinario());

        if (veterinario.getIdVeterinario() == null) {

            resultado =
                    "No se encontró veterinario id: "
                            + id
                            + " asignado a mascota id: "
                            + mascotaid;

            mav.addObject("botonIngresar", true);
            mav.addObject("editarYeliminar", false);

        } else {

            resultado =
                    "Veterinario encontrado: "
                            + veterinario.getNombreCompleto();

            mav.addObject("botonIngresar", false);
            mav.addObject("editarYeliminar", true);
        }

        mav.addObject("veterinario", veterinario);
        mav.addObject("mascotaid", mascotaid);
        mav.addObject("resultado", resultado);
        mav.addObject("especialidadOptions", especialidadOptions);
        mav.addObject(
                "veterinariosAsignados",
                veterinarioServicio.findByMascotaId(mascotaid)
        );
        mav.addObject(
                "todosVeterinarios",
                veterinarioServicio.list()
        );

        return mav;
    }

    @GetMapping("/verVeterinarios")
    public ModelAndView verVeterinarios(
            @RequestParam int mascotaid) {

        ModelAndView mav =
                new ModelAndView("veterinario/lista");

        List<Veterinario> veterinarios =
                veterinarioServicio.findByMascotaId(mascotaid);

        Optional<Mascota> mascotaOptional =
                mascotaServicio.buscar(mascotaid);

        Mascota mascota =
                mascotaOptional.orElse(new Mascota());

        mav.addObject("veterinarios", veterinarios);
        mav.addObject("mascotaid", mascotaid);
        mav.addObject("mascota", mascota);
        mav.addObject("resultado", "");

        return mav;
    }

    @PostMapping("/asignar")
    public String asignarVeterinario(
            @RequestParam int mascotaid,
            @RequestParam int vetId,
            Model model) {

        String resultado =
                veterinarioServicio.asignarAMascota(
                        vetId,
                        mascotaid
                );

        model.addAttribute("botonIngresar", true);
        model.addAttribute("editarYeliminar", false);
        model.addAttribute("resultado", resultado);
        model.addAttribute("mascotaid", mascotaid);
        model.addAttribute("especialidadOptions", especialidadOptions);
        model.addAttribute(
                "veterinariosAsignados",
                veterinarioServicio.findByMascotaId(mascotaid)
        );
        model.addAttribute(
                "todosVeterinarios",
                veterinarioServicio.list()
        );
        model.addAttribute(
                "veterinario",
                new Veterinario()
        );

        return "veterinario/panel";
    }
}
