package com.veterinarias.veterinaria.controllers;

import com.veterinarias.veterinaria.models.HistorialMedico;
import com.veterinarias.veterinaria.models.Mascota;
import com.veterinarias.veterinaria.services.HistorialMedicoServicio;
import com.veterinarias.veterinaria.services.MascotaServicio;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import java.util.Optional;

@Controller
@RequestMapping("/historial")
public class HistorialMedicoController {

    private final MascotaServicio mascotaServicio;
    private final HistorialMedicoServicio historialMedicoServicio;

    public HistorialMedicoController(
            MascotaServicio mascotaServicio,
            HistorialMedicoServicio historialMedicoServicio) {

        this.mascotaServicio = mascotaServicio;
        this.historialMedicoServicio = historialMedicoServicio;
    }

    @GetMapping("/ingresar")
    public ModelAndView ingresarHistorial(@RequestParam int id) {

        ModelAndView mav = new ModelAndView();
        String resultado;

        Optional<Mascota> mascotaOptional = mascotaServicio.buscar(id);
        Mascota mascota = mascotaOptional.orElse(new Mascota());

        if (mascota.getIdMascota() == null) {
            mav.setViewName("mascota/panel");
            mav.addObject("resultado", "No se encontró una mascota con id: " + id);
            mav.addObject("mascota", new Mascota());
            mav.addObject("botonIngresar", true);
            mav.addObject("editarYeliminar", false);
            return mav;
        }

        Optional<HistorialMedico> historialOptional =
                historialMedicoServicio.buscarPorMascotaId(id);

        HistorialMedico historial = historialOptional.orElse(new HistorialMedico());

        if (historial.getIdHistorial() == null) {
            resultado = "La mascota " + mascota.getNombre()
                        + " no tiene historial médico";
            mav.addObject("botonIngresar", true);
            mav.addObject("editarYeliminar", false);
        } else {
            resultado = "La mascota " + mascota.getNombre()
                        + " tiene historial médico id: "
                        + historial.getIdHistorial();
            mav.addObject("botonIngresar", false);
            mav.addObject("editarYeliminar", true);
        }

        mav.setViewName("historial/panel");
        mav.addObject("historial", historial);
        mav.addObject("mascotaid", id);
        mav.addObject("resultado", resultado);
        return mav;
    }

    @PostMapping("/procesar")
    public String procesarHistorial(
            @RequestParam("accion") String accion,
            @RequestParam(value = "id", required = false) Integer id,
            @RequestParam(value = "mascotaid", required = false) Integer mascotaid,
            @Valid @ModelAttribute("historial") HistorialMedico historial,
            BindingResult bindingResult,
            Model model) {

        if (bindingResult.hasErrors()) {
            for (FieldError error : bindingResult.getFieldErrors()) {
                System.out.println("Field: " + error.getField());
                System.out.println("Error: " + error.getDefaultMessage());
            }
            model.addAttribute("mascotaid", mascotaid);
            if (accion.equals("ingresar")) {
                model.addAttribute("botonIngresar", true);
                model.addAttribute("editarYeliminar", false);
            } else {
                model.addAttribute("botonIngresar", false);
                model.addAttribute("editarYeliminar", true);
            }
            
            return "historial/panel";
        }

        String resultado;

        if (accion.equals("ingresar")) {
            Optional<Mascota> mascotaOptional = mascotaServicio.buscar(mascotaid);
            Mascota mascota = mascotaOptional.orElse(new Mascota());

            historial.setMascota(mascota);

            int nuevoId = historialMedicoServicio.crear(historial);
            historial.setIdHistorial(nuevoId);

            resultado = "Se ingresó el historial id: " + nuevoId
                        + " para " + mascota.getNombre();

        } else if (accion.equals("editar")) {
            resultado = historialMedicoServicio.actualizar(historial, id);

        } else if (accion.equals("eliminar")) {
            resultado = historialMedicoServicio.eliminarPorMascotaId(mascotaid);

        } else {
            resultado = "Acción no reconocida: " + accion;
        }

        model.addAttribute("botonIngresar", true);
        model.addAttribute("editarYeliminar", false);
        model.addAttribute("resultado", resultado);
        model.addAttribute("mascotaid", mascotaid);
        model.addAttribute("historial", new HistorialMedico());
        return "historial/panel";
    }
}