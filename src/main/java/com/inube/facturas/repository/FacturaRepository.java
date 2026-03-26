package com.inube.facturas.repository;

import com.inube.facturas.model.Factura;
import com.inube.facturas.model.Telefono;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FacturaRepository extends JpaRepository<Factura, Long > {
    List<Factura> findByActivo(Integer activo);
}
