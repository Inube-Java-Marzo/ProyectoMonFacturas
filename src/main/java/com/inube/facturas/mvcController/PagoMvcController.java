package com.inube.facturas.mvcController;

import com.inube.facturas.model.Factura;
import com.inube.facturas.model.Pago;
import com.inube.facturas.service.ClienteService;
import com.inube.facturas.service.FacturaService;
import com.inube.facturas.service.PagoService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/web/pagos")
public class PagoMvcController {
    private final PagoService pagoService;
    private final FacturaService facturaService;
    public PagoMvcController(PagoService pagoService, FacturaService facturaService) {
        this.pagoService = pagoService;
        this.facturaService= facturaService;
    }

    // GET /web/pagos
    // Lista todos los pagos con su factura asociada
    @GetMapping
    public String listarPagos(Model model) {
        model.addAttribute("pagos",pagoService.findAll());
        return "pagos/list"; // → templates/pagos/list.html
    }

    // GET /web/pagos/new — muestra el formulario para agregar pago
    @GetMapping({"/new", "/edit/{id}"})
    public String showFormularioPago(@PathVariable(required = false) Long id, Model model) {
        Pago pago;
        if (id!=null){
            pago = pagoService.findById(id)
                    .orElseThrow(() -> new IllegalArgumentException("ID inválido: " + id));
            Double saldo = pagoService.calcularSaldo(pago.getFactura().getIdFactura());
            //SUmar monto original
            saldo=saldo + pago.getMonto();


            model.addAttribute("saldo", saldo);

            model.addAttribute("action", "edit");
        } else {
            pago=new Pago();
            model.addAttribute("action", "new");
        }
        model.addAttribute("pago", pago);
        model.addAttribute("facturas", facturaService.findAll()); // llena el combo box
        return "pagos/form";
    }

    // GET /web/pagos/new/{idFactura}
// Abre el formulario con la factura ya seleccionada
    @GetMapping("/new/{idFactura}")
    public String newPagoPorFactura(@PathVariable Long idFactura,
                                    Model model) {
        Pago pago = new Pago();
        Factura factura = facturaService.findById(idFactura)
                        .orElseThrow(() ->
                                new IllegalArgumentException("Factura no encontrada"));

        pago.setFactura(factura);
        // validar activa
        if (factura.getActivo()==0) {
            model.addAttribute("error", "La factura está inactiva");
            return "redirect:/web/facturas";
        }
        Double saldo= pagoService.calcularSaldo(idFactura);
        // validar pagada
        if (saldo <= 0) {
            model.addAttribute("error", "La factura ya está pagada");
            return "redirect:/web/facturas";
        }

        model.addAttribute("pago", pago);
        model.addAttribute("saldo", saldo);
        model.addAttribute("facturas", facturaService.findAll());

        model.addAttribute("action", "new");

        return "pagos/form";
    }


    @PostMapping
    public String savePago(@Valid @ModelAttribute Pago pago, BindingResult result, Model model) {

        if (result.hasErrors()) {
            model.addAttribute("facturas", facturaService.findAll());
            return "pagos/form";
        }

        // validar factura seleccionada
        if (pago.getFactura() == null || pago.getFactura().getIdFactura() == null) {
            model.addAttribute("error", "Debe seleccionar una factura");
            model.addAttribute("facturas", facturaService.findAll());

            return "pagos/form";
        }
        try {
            pagoService.guardar(pago);

        }catch (RuntimeException e) {
                Double saldo = pagoService.calcularSaldo(pago.getFactura().getIdFactura());

                // Si es edición, sumar el monto original
                if (pago.getIdPago() != null) {
                    Optional<Pago> pagoOriginal = pagoService.findById(pago.getIdPago());
                    if (pagoOriginal.isPresent()) {
                        saldo = saldo + pagoOriginal.get().getMonto();
                    }
                }

                model.addAttribute("saldo", saldo);
                model.addAttribute("action", pago.getIdPago() != null ? "edit" : "new");
                model.addAttribute("facturas", facturaService.findAll());
                model.addAttribute("error", e.getMessage());
                return "pagos/form";
            }

        return "redirect:/web/facturas";
    }


    // GET /web/facturas/activos
//    @GetMapping("/activos")
//    public String listarActivos(Model model) {
//        model.addAttribute("facturas", facturaService.findActivos());
//        model.addAttribute("filtro", "activos");
//        return "facturas/list";
//    }
//
//    //GET /web/facturas/inactivos
//    @GetMapping("/inactivos")
//    public String listarInactivos(Model model){
//        model.addAttribute("facturas", facturaService.findInactivos());
//        model.addAttribute("filtro", "inactivos");
//        return "facturas/list";
//    }


    // POST /web/pagos — guarda el nuevo pago
//    @PostMapping
//    public String savePago(@ModelAttribute Pago pago) {
//
//        Long idFactura = pago.getFactura().getIdFactura();
//        facturaService.findById(idFactura).ifPresent(pago::setFactura);
//
//        pagoService.save(pago);
//        return "redirect:/web/pagos";
//    }

//    @PostMapping
//    public String savePago(@ModelAttribute Pago pago) {
//
//        pagoService.guardar(pago);
//
//        return "redirect:/web/pagos";
//    }


    @GetMapping("/factura/{id}")
    public String verPagosPorFactura(@PathVariable Long id, Model model) {

        List<Pago> pagos = pagoService.findByFacturaId(id);
        Factura factura = facturaService.findById(id).orElseThrow();
        model.addAttribute("pagos", pagos);
        model.addAttribute("factura", factura);
        return "pagos/list";
    }
}
