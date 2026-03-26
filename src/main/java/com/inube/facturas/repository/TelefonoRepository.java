package com.inube.facturas.repository;
import com.inube.facturas.model.Cliente;
import com.inube.facturas.model.Telefono;
import org.springframework.stereotype.Repository;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

@Repository
public interface TelefonoRepository extends  JpaRepository<Telefono, Long> {
    List<Telefono> findByActivo(Integer activo);
}
