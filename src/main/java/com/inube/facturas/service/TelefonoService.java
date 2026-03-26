package com.inube.facturas.service;

import com.inube.facturas.model.Cliente;
import com.inube.facturas.model.Telefono;
import com.inube.facturas.repository.TelefonoRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class TelefonoService {
    private final TelefonoRepository telefonoRepository;

    public TelefonoService(TelefonoRepository telefonoRepository) {
        this.telefonoRepository = telefonoRepository;
    }

    public List<Telefono> findAll() {
        return telefonoRepository.findAll();
    }

    //Regresa unicamente telefonos activos (ACTIVO =1)
    public List<Telefono> findActivos(){
        return telefonoRepository.findByActivo(1);
    }

    //Regrea unicamente telefonos inactivos (ACTIVO=0)
    public List<Telefono> findInactivos(){
        return telefonoRepository.findByActivo(0);
    }


    public Optional<Telefono> findById(Long id) {
        return telefonoRepository.findById(id);
    }

    public Telefono save(Telefono telefono) {
        return telefonoRepository.save(telefono);
    }

    public void deleteById(Long id) {
        telefonoRepository.deleteById(id);
    }

    //En lugar de borrar registros fisicamente, se "desactiva" el cliente.
    //Esto es una buena practica llamada "borrado logico"
    public void inactivar(Long id){
        //Busca el cliente; si no lo encuentra, lanza excepcion
        Telefono telefono = telefonoRepository.findById(id)
                .orElseThrow(() ->new IllegalArgumentException("ID invalido: " + id));

        //Cambia el estado a inactivo
        telefono.setActivo(0);

        //Guarda el cambio en la BD
        telefonoRepository.save(telefono);

    }

    public void activar(Long id){
        Telefono telefono= telefonoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Telefono no encontrado"));

        telefono.setActivo(1);

        telefonoRepository.save(telefono);
    }
}
