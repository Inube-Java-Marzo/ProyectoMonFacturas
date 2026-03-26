package com.inube.facturas.model;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDate;
import java.util.List;
//@Data es una anotación de lombox que genera automáticamente
// -Getters y Setters
// -toString()
// -equals() y hashcode()
// -Además, evita escribir todo ese código manualmente
@Data

//Genera un consntructir vacpio (Sin parámentros)
@NoArgsConstructor

//Genera un constructos con todos los parametros
@AllArgsConstructor

//@Builder permite crear objetos usando el patrón Builder
//Facilita instanciar objetos de forma más legible
@Builder

//Indica que esta clase es una entidad JPA y se mapeará a una tabla de BD
@Entity

//Especifica el nombre de la tabla a la que se mapeará en la base de datos
@Table(name= "CLIENTES")

public class Cliente {

    //Indica que este atributo es la llave primaria
    @Id

    //Configuracion para que el ID se genere mediante una secuencia(Oracle)
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "cliente_seq")

    //Define la secuencia de Oracle que usará JPA para generar los IDs
    @SequenceGenerator(
            name="cliente_seq",
            sequenceName="SEC_ID_CLIENTE",
            allocationSize = 1
    )

    //Mapea el atributo con la columna ID_Cliente(NOT NULL)
    @Column(name ="ID_CLIENTE", nullable =false )
    private Long idCliente;//NUMBER en ORACLE -> Long en Java

    //Mapea la columna NOMBRE, obligatoria (NOT NULL) con longitud maxima 40
    @Column(name="NOMBRE", nullable=false, length=40)
    private String nombre;

    //Mapea APATERNO, obligatorio
    @Column(name="APATERNO", nullable=false,length = 40)
    private String apellidoPaterno;

    //Mapea AMATERNO, este es opcional porque NO tiene nullable=false
    @Column(name="AMATERNO", length = 40)
    private String apellidoMaterno;

    //Campo RFC opcional con longitud màxima de 13 caracteres
    @Column(name="RFC", length = 13)
    private String rfc;

    //Mapea la columna FECHA_ALTA (DATE) y asigna la fecha actual por defecto
    @Column(name="FECHA_ALTA")
    private LocalDate fechaAlta = LocalDate.now();

    //Campo ACTIVO obligatorio 1=activo, 0=inactivo.
    @Column(name = "ACTIVO", nullable=false)
    private Integer activo =1;

    //Relacion Uno a Muchos con la entidad TELEFONO
    // -mappedBy = "cliente": indica que la FK està en la tabla TELEFONOS
    // -cascade =ALL:al guardar o borrar un cliente, sus telefonos también
    // -fetch = LAZY: solo carga los teléfonos cuando se necesitan
    @OneToMany(mappedBy = "cliente", cascade=CascadeType.ALL, fetch=FetchType.LAZY)
    private List<Telefono>telefonos;
}
