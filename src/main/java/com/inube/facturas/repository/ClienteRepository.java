package com.inube.facturas.repository;
import com.inube.facturas.model.Cliente;
import org.springframework.data.jpa.repository.JpaRepository;
import  org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ClienteRepository extends JpaRepository<Cliente,Long> {
    //Consulta personalizada usando JPQL
    //LFT JOIN FETCH: carga al cliente y sus telefonos en una sola consulta (evita LazyInitializationException)
    //WHERE c.idCLiente = :id -> filtra por el ID recibido como aprametro
    //
     //Optional<Cliente>: devuelve un cliente envuelto en optional para manejar el caso de "no encontrado".
    @Query("""
        SELECT c
        FROM Cliente c
        LEFT JOIN FETCH c.telefonos
        WHERE c.idCliente = :id
    """)
    Optional<Cliente> findByIdWithPhones(Long id);

    //Igual que arriba: genera la consulta automaticamente
    //SELECT *FROM CLIENTES
     List<Cliente> findByActivo(Integer activo);
}
