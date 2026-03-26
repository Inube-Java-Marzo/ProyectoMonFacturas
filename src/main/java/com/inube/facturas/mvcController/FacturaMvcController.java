package com.inube.facturas.mvcController;

import com.inube.facturas.model.Factura;
import com.inube.facturas.model.Telefono;
import com.inube.facturas.service.ClienteService;
import com.inube.facturas.service.FacturaService;
import com.inube.facturas.service.PagoService;
import com.inube.facturas.service.TelefonoService;
import org.springframework.stereotype.Controller;
import org.springframework.stereotype.Repository;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping ("/web/facturas")

public class FacturaMvcController {
    private final FacturaService facturaService;
    private final ClienteService clienteService;
    private final PagoService pagoService;
    public FacturaMvcController(FacturaService facturaService, ClienteService clienteService, PagoService pagoService) {
        this.facturaService = facturaService;
        this.clienteService= clienteService;
        this.pagoService=pagoService;
    }

    // GET /web/telefonos
    // Lista todas las facturas con su cliente asociado
    @GetMapping
    public String listarFacturas(Model model) {

        List<Factura> facturas =
                facturaService.findAll();

        Map<Long, Double> montosPagados =
                new HashMap<>();

        Map<Long, Double> montosRestantes =
                new HashMap<>();

        for (Factura f : facturas) {

            Double pagado = pagoService.calcularMontoPagado(f.getIdFactura());

            Double restante = pagoService.calcularSaldo(f.getIdFactura());
            montosPagados.put(f.getIdFactura(), pagado);

            montosRestantes.put(f.getIdFactura(), restante);
        }

        model.addAttribute("facturas", facturas);
        model.addAttribute("montosPagados", montosPagados);
        model.addAttribute("montosRestantes", montosRestantes);
        model.addAttribute("facturas", facturaService.findAll());
        return "facturas/list"; // → templates/facturas/list.html
    }

    // GET /web/facturas/new — muestra el formulario para agregar factura
    @GetMapping({"/new", "/edit/{id}"})
    public String showFormularioFactura(@PathVariable(required = false) Long id, Model model) {
        Factura factura;
        if (id!=null){
            factura = facturaService.findById(id)
                    .orElseThrow(() -> new IllegalArgumentException("ID inválido: " + id));
            model.addAttribute("action", "edit");
        } else {
            factura=new Factura();
            model.addAttribute("action", "new");
        }
        model.addAttribute("factura", factura);
        model.addAttribute("clientes", clienteService.findAll()); // llena el combo box
        return "facturas/form";
    }

     //GET /web/facturas/activos
    @GetMapping("/activos")
    public String listarActivos(Model model) {
        List<Factura> facturas = facturaService.findActivos();

        model.addAttribute("facturas", facturas);
        model.addAttribute("filtro", "activos");

        cargarMontos(facturas, model);

        return "facturas/list";
    }

    //GET /web/facturas/inactivos
    @GetMapping("/inactivos")
    public String listarInactivos(Model model){
        List<Factura> facturas = facturaService.findInactivos();

        model.addAttribute("facturas", facturas);
        model.addAttribute("filtro", "inactivos");

        cargarMontos(facturas, model);

        return "facturas/list";
    }


    // POST /web/facturas — guarda la nueva factura
    @PostMapping
    public String saveFactura(@ModelAttribute Factura factura) {

        Long idCliente = factura.getCliente().getIdCliente();
        clienteService.findById(idCliente).ifPresent(factura::setCliente);

        facturaService.save(factura);
        return "redirect:/web/facturas";
    }



    //=================================================================
    //ACTIVAR / DESACTIVAR TELEFONO
    //======================================

    //GET /web/telefonos/inactivar/{id}
    @GetMapping("/inactivar/{id}")
    public String inactivarFactura(@PathVariable Long id){

        facturaService.inactivar(id);
        return "redirect:/web/facturas";
    }

    //GET /web/telefonos/activar/{id}
    @GetMapping("/activar/{id}")
    public String activarFactura(@PathVariable Long id){
        facturaService.activar(id);
        return "redirect:/web/facturas";
    }


    //
    private void cargarMontos(List<Factura> facturas, Model model) {

        Map<Long, Double> montosPagados = new HashMap<>();

        Map<Long, Double> montosRestantes = new HashMap<>();

        for (Factura f : facturas) {
            Double pagado = pagoService.calcularMontoPagado(f.getIdFactura());
            Double restante = pagoService.calcularSaldo(f.getIdFactura());
            montosPagados.put(f.getIdFactura(), pagado);
            montosRestantes.put(f.getIdFactura(), restante);
        }

        model.addAttribute("montosPagados", montosPagados);
        model.addAttribute("montosRestantes", montosRestantes);
    }
}
