package com.inube.facturas.mvcController;

import com.inube.facturas.model.Cliente;
import com.inube.facturas.model.Telefono;
import com.inube.facturas.service.ClienteService;
import com.inube.facturas.service.TelefonoService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller

@RequestMapping("/web/telefonos")
public class TelefonoMvcController{
    private final TelefonoService telefonoService;
    private final ClienteService clienteService;
    public TelefonoMvcController(TelefonoService telefonoService, ClienteService clienteService) {
        this.telefonoService = telefonoService;
        this.clienteService= clienteService;
    }

    // GET /web/telefonos
    // Lista todos los teléfonos con su cliente asociado
    @GetMapping
    public String listarTelefonos(Model model) {
        model.addAttribute("telefonos", telefonoService.findAll());
        return "telefonos/list"; // → templates/telefonos/list.html
    }

    // GET /web/telefonos/new — muestra el formulario para agregar teléfono
    @GetMapping({"/new", "/edit/{id}"})
    public String showFormularioTelefono(@PathVariable(required = false) Long id, Model model) {
        Telefono telefono;
        if (id!=null){
            telefono = telefonoService.findById(id)
                    .orElseThrow(() -> new IllegalArgumentException("ID inválido: " + id));
            model.addAttribute("action", "edit");
        } else {
            telefono=new Telefono();
            model.addAttribute("action", "new");
        }
        model.addAttribute("telefono", telefono);
        model.addAttribute("clientes", clienteService.findAll()); // llena el combo box
        return "telefonos/form";
    }

    // GET /web/telefonos/activos
    @GetMapping("/activos")
    public String listarActivos(Model model) {
        model.addAttribute("telefonos", telefonoService.findActivos());
        model.addAttribute("filtro", "activos");
        return "telefonos/list";
    }

    //GET /web/telefonos/inactivos
    @GetMapping("/inactivos")
    public String listarInactivos(Model model){
        model.addAttribute("telefonos", telefonoService.findInactivos());
        model.addAttribute("filtro", "inactivos");
        return "telefonos/list";
    }


    // POST /web/telefonos — guarda el nuevo teléfono
    @PostMapping
    public String saveTelefono(@ModelAttribute Telefono telefono) {

        Long idCliente = telefono.getCliente().getIdCliente();
        clienteService.findById(idCliente).ifPresent(telefono::setCliente);

        telefonoService.save(telefono);
        return "redirect:/web/telefonos";
    }



    //=================================================================
    //ACTIVAR / DESACTIVAR TELEFONO
    //======================================

    //GET /web/telefonos/inactivar/{id}
    @GetMapping("/inactivar/{id}")
    public String inactivarTelefono(@PathVariable Long id){
        telefonoService.inactivar(id);
        return "redirect:/web/telefonos";
    }

    //GET /web/telefonos/activar/{id}
    @GetMapping("/activar/{id}")
    public String activarTelefono(@PathVariable Long id){
        telefonoService.activar(id);
        return "redirect:/web/telefonos";
    }
}
