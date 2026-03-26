package com.inube.facturas.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

@Data

//Genera un consntructor vacio (Sin parámentros)
@NoArgsConstructor

//Genera un constructor con todos los parametros
@AllArgsConstructor

//@Builder permite crear objetos usando el patrón Builder
//Facilita instanciar objetos de forma más legible
@Builder

//Indica que esta clase es una entidad JPA y se mapeará a una tabla de BD
@Entity

//Especifica el nombre de la tabla a la que se mapeará en la base de datos
@Table(name= "FACTURAS")
public class Factura {
    //Indica que este atributo es la llave primaria
    @Id

    //Configuracion para que el ID se genere mediante una secuencia(Oracle)
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "factura_seq")

    //Define la secuencia de Oracle que usará JPA para generar los IDs
    @SequenceGenerator(
            name="factura_seq",
            sequenceName="SEC_ID_FACTURA",
            allocationSize = 1
    )

    //Mapea el atributo con la columna ID_Factura(NOT NULL)
    @Column(name ="ID_FACTURA", nullable =false )
    private Long idFactura;//NUMBER en ORACLE -> Long en Java

    //Relacion con la tabla CLIENTES
    //Muchas facturas pueden pertenecer a un Cliente (ManyToOne)
    @ManyToOne
    @JsonIgnore //Para evitar que se cicle por la relacion con cliente
    @JoinColumn(name="ID_CLIENTE", nullable = false,
            referencedColumnName = "ID_CLIENTE",
            foreignKey = @jakarta.persistence.ForeignKey(name="FK_ID_CLIENTE_FACTURAS"))
    private Cliente cliente; //Asume que tienes una entidad cliente


    //Mapea la columna NOMBRE, obligatoria (NOT NULL) con longitud maxima 40
    @Column(name="MONTO_TOTAL", nullable=false, length=40)
    private Long montoTotal;

    @Column(name = "folio", insertable = false, updatable = false)
    private String folio;

    @Column(name = "anio", insertable = false, updatable = false)
    private Integer anio;

    //Mapea la columna FECHA_ALTA (DATE) y asigna la fecha actual por defecto
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    @Column(name="FECHA_FACTURA")
    private LocalDate fechaFactura= LocalDate.now();

    //Campo ACTIVO obligatorio 1=activo, 0=inactivo.
    @Column(name = "ACTIVO", nullable=false)
    private Integer activo =1;



}
