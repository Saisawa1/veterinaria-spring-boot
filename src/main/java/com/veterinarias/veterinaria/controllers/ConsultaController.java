package com.veterinarias.veterinaria.controllers;
 
import com.veterinarias.veterinaria.models.Consulta;
import com.veterinarias.veterinaria.models.EstadoConsulta;
import com.veterinarias.veterinaria.models.Mascota;
import com.veterinarias.veterinaria.models.TipoConsulta;
import com.veterinarias.veterinaria.services.ConsultaServicio;
import com.veterinarias.veterinaria.services.MascotaServicio;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;
 
import java.util.List;
import java.util.Optional;
 
@Controller
@RequestMapping("/consulta")
public class ConsultaController {
 
    
    private final MascotaServicio  mascotaServicio;
    private final ConsultaServicio consultaServicio;
 
    public ConsultaController(MascotaServicio mascotaServicio,
                               ConsultaServicio consultaServicio) {
        this.mascotaServicio  = mascotaServicio;
        this.consultaServicio = consultaServicio;
    }
 
    
    @GetMapping("/ingresar")
    public ModelAndView ingresarConsulta(@RequestParam int id) {
 
        // ✅ Variables locales — sin estado compartido entre peticiones
        List<TipoConsulta>   tipoOptions   = List.of(TipoConsulta.values());
        List<EstadoConsulta> estadoOptions = List.of(EstadoConsulta.values());
 
        ModelAndView mav = new ModelAndView();
 
        Optional<Mascota> mascotaOptional = mascotaServicio.buscar(id);
        Mascota mascota = mascotaOptional.orElse(new Mascota());
 
        if (mascota.getIdMascota() == null) {
            mav.setViewName("mascota/panel");
            mav.addObject("resultado",       "No se encontró una mascota con id: " + id);
            mav.addObject("mascota",         new Mascota());
            mav.addObject("botonIngresar",   true);
            mav.addObject("editarYeliminar", false);
            return mav;
        }
 
        Optional<Consulta> consultaOptional = consultaServicio.buscarPorMascotaId(id);
        Consulta consulta = consultaOptional.orElse(new Consulta());
 
        String resultado;
 
        if (consulta.getIdConsulta() == null) {
            resultado = "La mascota " + mascota.getNombre() + " no tiene consultas";
            mav.addObject("botonIngresar",   true);
            mav.addObject("editarYeliminar", false);
        } else {
            resultado = "Consulta encontrada id: " + consulta.getIdConsulta()
                        + " — " + mascota.getNombre();
            mav.addObject("botonIngresar",   false);
            mav.addObject("editarYeliminar", true);
        }
 
        mav.setViewName("consulta/panel");
        mav.addObject("consulta",      consulta);
        mav.addObject("mascotaid",     id);
        mav.addObject("resultado",     resultado);
        mav.addObject("tipoOptions",   tipoOptions);
        mav.addObject("estadoOptions", estadoOptions);
        return mav;
    }
 
    
    @PostMapping("/procesar")
        public String procesarConsulta(
        @RequestParam("accion") String accion,
        @RequestParam(value = "id", required = false) Integer id, 
        @RequestParam("mascotaid") int mascotaid,
        @Valid @ModelAttribute("consulta") Consulta consulta,
        BindingResult bindingResult,
        Model model) {

        List<TipoConsulta>   tipoOptions   = List.of(TipoConsulta.values());
            List<EstadoConsulta> estadoOptions = List.of(EstadoConsulta.values());

    if (bindingResult.hasErrors()) {
        for (FieldError error : bindingResult.getFieldErrors()) {
            System.out.println("Field: " + error.getField());
            System.out.println("Error: " + error.getDefaultMessage());
        }
        model.addAttribute("mascotaid",    mascotaid);
        model.addAttribute("tipoOptions",  tipoOptions);
        model.addAttribute("estadoOptions", estadoOptions);
        
        if (accion.equals("ingresar")) {
            model.addAttribute("botonIngresar",   true);
            model.addAttribute("editarYeliminar", false);
        } else {
            model.addAttribute("botonIngresar",   false);
            model.addAttribute("editarYeliminar", true);
        }
        return "consulta/panel";
    }
 
        String resultado;
 
        if (accion.equals("ingresar")) {
            Optional<Mascota> mascotaOptional = mascotaServicio.buscar(mascotaid);
            Mascota mascota = mascotaOptional.orElse(new Mascota());
            consulta.setMascota(mascota);
            int nuevoId = consultaServicio.crear(consulta);
            resultado = "Se ingresó la consulta con id: " + nuevoId
                        + " para " + mascota.getNombre();
 
        } else if (accion.equals("editar")) {
            resultado = consultaServicio.actualizar(consulta, id);
 
        } else if (accion.equals("eliminar")) {
            resultado = consultaServicio.eliminar(mascotaid);
 
        } else {
            resultado = "Acción no reconocida: " + accion;
        }
 
        model.addAttribute("botonIngresar",   true);
        model.addAttribute("editarYeliminar", false);
        model.addAttribute("resultado",       resultado);
        model.addAttribute("mascotaid",       mascotaid);
        model.addAttribute("tipoOptions",     tipoOptions);
        model.addAttribute("estadoOptions",   estadoOptions);
        model.addAttribute("consulta",        new Consulta());
        return "consulta/panel";
    }
 
    // ----------------------------------------------------------------
    // GET /consulta/buscarConsulta?mascotaid=1&id=3
    // ----------------------------------------------------------------
    @GetMapping("/buscarConsulta")
    public ModelAndView buscarConsulta(@RequestParam int mascotaid,
                                       @RequestParam int id) {
 
        // ✅ Variables locales
        List<TipoConsulta>   tipoOptions   = List.of(TipoConsulta.values());
        List<EstadoConsulta> estadoOptions = List.of(EstadoConsulta.values());
 
        ModelAndView mav = new ModelAndView("consulta/panel");
 
        Optional<Consulta> optional =
                consultaServicio.findConsultaByIdAndMascotaId(id, mascotaid);
        Consulta consulta = optional.orElse(new Consulta());
 
        String resultado;
 
        if (consulta.getIdConsulta() == null) {
            resultado = "No se encontró consulta id: " + id
                        + " para mascota id: " + mascotaid;
            mav.addObject("botonIngresar",   true);
            mav.addObject("editarYeliminar", false);
        } else {
            resultado = "Consulta encontrada: " + consulta.getIdConsulta();
            mav.addObject("botonIngresar",   false);
            mav.addObject("editarYeliminar", true);
        }
 
        mav.addObject("consulta",      consulta);
        mav.addObject("mascotaid",     mascotaid);
        mav.addObject("resultado",     resultado);
        mav.addObject("tipoOptions",   tipoOptions);
        mav.addObject("estadoOptions", estadoOptions);
        return mav;
    }
 
    // ----------------------------------------------------------------
    // GET /consulta/verConsultas?mascotaid=1&page=1&pageSize=5
    // ----------------------------------------------------------------
    @GetMapping("/verConsultas")
    public ModelAndView verConsultas(@RequestParam int mascotaid,
                                     @RequestParam(defaultValue = "1") int page,
                                     @RequestParam(defaultValue = "5") int pageSize) {
 
        ModelAndView mav = new ModelAndView("consulta/lista");
 
        Page<Consulta> pagina =
                consultaServicio.paginateByMascotaId(mascotaid, page - 1, pageSize);
 
        mav.addObject("consultas",   pagina.getContent());
        mav.addObject("currentPage", page);
        mav.addObject("totalPages",  pagina.getTotalPages());
        mav.addObject("pageSize",    pageSize);
        mav.addObject("mascotaid",   mascotaid);
        mav.addObject("resultado",   "");
        return mav;
    }
}
 