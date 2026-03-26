package com.inube.facturas.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;


import jakarta.validation.constraints.Min;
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
@Table(name= "PAGOS")
public class Pago {
    //Indica que este atributo es la llave primaria
    @Id

    //Configuracion para que el ID se genere mediante una secuencia(Oracle)
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "pago_seq")

    //Define la secuencia de Oracle que usará JPA para generar los IDs
    @SequenceGenerator(
            name="pago_seq",
            sequenceName="SEC_ID_PAGO",
            allocationSize = 1
    )

    //Mapea el atributo con la columna ID_Factura(NOT NULL)
    @Column(name ="ID_PAGO", nullable =false )
    private Long idPago;//NUMBER en ORACLE -> Long en Java

    //Relacion con la tabla FACTURAS
    //Muchas facturas pueden pertenecer a un Factura (ManyToOne)
    @ManyToOne
    @JsonIgnore //Para evitar que se cicle por la relacion con facturas
    @JoinColumn(name="ID_FACTURA", nullable = false,
            referencedColumnName = "ID_FACTURA",
            foreignKey = @jakarta.persistence.ForeignKey(name="FK_ID_FACTURA_PAGOS"))
    private Factura factura; //Asume que tienes una entidad cliente

    //Mapea la columna NOMBRE, obligatoria (NOT NULL) con longitud maxima 40
    //@Column(name="MONTO", nullable=false, length=40)
    //private Long monto;

    //Mapea la columna FECHA_ALTA (DATE) y asigna la fecha actual por defecto
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    @Column(name="FECHA_PAGO")
    private LocalDate fechaPago= LocalDate.now();


    @NotNull(message = "El monto es obligatorio")
    @Min(value = 1, message = "El monto debe ser mayor que 0")
    @Column(name="MONTO", nullable=false)
    private Double monto;
}
