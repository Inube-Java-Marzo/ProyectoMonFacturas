package com.inube.facturas.service;
import com.inube.facturas.model.Factura;
import com.inube.facturas.model.Pago;
import com.inube.facturas.model.Telefono;
import com.inube.facturas.repository.FacturaRepository;
import com.inube.facturas.repository.TelefonoRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class FacturaService {
    private final FacturaRepository facturaRepository;

    public FacturaService(FacturaRepository facturaRepository) {
        this.facturaRepository = facturaRepository;
    }

    public List<Factura> findAll() {
        return facturaRepository.findAll();
    }

    //Regresa unicamente facturas activos (ACTIVO =1)
    public List<Factura> findActivos(){
        return facturaRepository.findByActivo(1);
    }

    //Regrea unicamente facturas inactivos (ACTIVO=0)
    public List<Factura> findInactivos(){
        return facturaRepository.findByActivo(0);
    }


    public Optional<Factura> findById(Long id) {
        return facturaRepository.findById(id);
    }

    public Factura save(Factura factura) {
        return facturaRepository.save(factura);
    }



    //En lugar de borrar registros fisicamente, se "desactiva" la factura.
    //Esto es una buena practica llamada "borrado logico"
    public void inactivar(Long id){
        //Busca factura; si no lo encuentra, lanza excepcion
        Factura factura = facturaRepository.findById(id)
                .orElseThrow(() ->new IllegalArgumentException("ID invalido: " + id));

        //Cambia el estado a inactivo
        factura.setActivo(0);

        //Guarda el cambio en la BD
        facturaRepository.save(factura);

    }

    public void activar(Long id){
        Factura factura= facturaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Factura no encontrado"));

        factura.setActivo(1);

        facturaRepository.save(factura);
    }


}
