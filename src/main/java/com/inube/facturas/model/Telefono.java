package com.inube.facturas.model;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.time.LocalDate;

@Data//Incluye @Getter, @Setter, @ToString, @EqualsAndHashCode, y @RequiredArgsConstructor
@NoArgsConstructor //Genera un constructor sin argumentos
@Entity

@Table(name="TELEFONOS")
public class Telefono {
    @Id
    //Configuracion para bases de datos Oracle (secuencia)
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator ="telefono_seq" )
    @SequenceGenerator(name="telefono_seq", sequenceName = "SEC_ID_TELEFONO", allocationSize = 1)
    @Column(name="ID_TELEFONO", nullable = false)
    private Long idTelefono; //Usamos Long para el ID de tipo NUMBER

    //Relacion con la tabla CLIENTES
    //Muchos telefonos pueden pertenecer a un Cliente (ManyToOne)
    @ManyToOne
    @JsonIgnore //Para evitar que se cicle por la relacion con cliente
    @JoinColumn(name="ID_CLIENTE", nullable = false,
    referencedColumnName = "ID_CLIENTE",
    foreignKey = @jakarta.persistence.ForeignKey(name="FK_ID_CLIENTE_TELEFONOS"))
    private Cliente cliente; //Asume que tienes una entidad cliente

    @Column (name = "TELEFONO", nullable = false, length = 15)
    private String telefono; //varchar2(15) se mapea a String

    @Override
    public String toString(){
        return "Telefono{" +
                "id=" + idTelefono +
                ", telefono='" + telefono + '\'' +
                ", idCliente=" + (cliente != null ? cliente.getIdCliente() : null) +
                '}';

    }

    //Campo ACTIVO obligatorio 1=activo, 0=inactivo.
    @Column(name = "ACTIVO", nullable=false)
    private Integer activo =1;

}
