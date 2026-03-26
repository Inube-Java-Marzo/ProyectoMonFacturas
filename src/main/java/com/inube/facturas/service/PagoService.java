package com.inube.facturas.service;


import com.inube.facturas.model.Factura;
import com.inube.facturas.model.Pago;
import com.inube.facturas.repository.FacturaRepository;
import com.inube.facturas.repository.PagoRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class PagoService {
    private final PagoRepository pagoRepository;
    private final FacturaRepository facturaRepository;

    public PagoService(PagoRepository pagoRepository, FacturaRepository facturaRepository) {
        this.pagoRepository = pagoRepository;
        this.facturaRepository=facturaRepository;
    }

    public List<Pago> findAll() {
        return pagoRepository.findAll();
    }


    public Optional<Pago> findById(Long id) {
        return pagoRepository.findById(id);
    }

    public Pago save(Pago pago) {
        return pagoRepository.save(pago);
    }


    public Double calcularSaldo(Long idFactura) {

        Factura factura = facturaRepository.findById(idFactura)
                .orElseThrow();

        Double totalPagado = pagoRepository.totalPagadoPorFactura(idFactura);

        return factura.getMontoTotal() - totalPagado;
    }
    public Double calcularMontoPagado(Long idFactura) {

        return pagoRepository.totalPagadoPorFactura(idFactura);
    }

    //Buscar pagos por factura
    public List<Pago> findByFacturaId(Long idFactura) {

        return pagoRepository.findByFacturaIdFactura(idFactura);

    }


    public void guardar(Pago pago) {
        Long idFactura = pago.getFactura().getIdFactura();

        Factura factura = facturaRepository.findById(idFactura).orElseThrow();

        // 1. Validar factura activa
        if (factura.getActivo() == 0) {
            throw new RuntimeException("No se pueden registrar pagos a una factura inactiva");
        }

        if (pago.getMonto() <= 0) {
            throw new RuntimeException("El monto debe ser mayor que 0");
        }

        Double saldo = calcularSaldo(idFactura);

        Double montoPermitido;

        // SI ES EDICIÓN
        if (pago.getIdPago() != null) {

            Pago pagoOriginal = pagoRepository.findById(pago.getIdPago())
                            .orElseThrow();

            montoPermitido = saldo + pagoOriginal.getMonto();

        }
        // SI ES NUEVO
        else {

            montoPermitido = saldo;

        }
        if (montoPermitido <= 0) {
            throw new RuntimeException("La factura ya está pagada");
        }
        // VALIDACIÓN CORRECTA
        if (pago.getMonto() > montoPermitido) {
            throw new RuntimeException("El pago excede el saldo permitido: " + montoPermitido);
        }
        pagoRepository.save(pago);
    }


}
