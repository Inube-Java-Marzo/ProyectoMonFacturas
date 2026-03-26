package com.inube.facturas.repository;

import com.inube.facturas.model.Factura;
import com.inube.facturas.model.Pago;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.query.Param;

import java.util.List;

@Repository
public interface PagoRepository extends JpaRepository<Pago, Long> {
    @Query("""
    SELECT COALESCE(SUM(p.monto),0)
    FROM Pago p
    WHERE p.factura.idFactura = :idFactura
    """)
    Double totalPagadoPorFactura(@Param("idFactura") Long idFactura);

    List<Pago> findByFacturaIdFactura(Long idFactura);
}
