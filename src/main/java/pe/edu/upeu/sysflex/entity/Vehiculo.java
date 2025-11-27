package pe.edu.upeu.sysflex.entity;


import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@EqualsAndHashCode(callSuper=false)
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Setter
@Getter
@Entity
@Table(name="VEHICULO")
public class Vehiculo {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "placa", length = 7, nullable = false)
    private String placa;

    @Column(name = "modelo", length = 50, nullable = false)
    private String modelo;

    @Column(name = "capacidad", precision = 10, scale = 2, nullable = false)
    private BigDecimal capacidad;

    @Column(name = "precio", precision = 10, scale = 2, nullable = false)
    private BigDecimal precio;

    @Column(name = "altura", nullable = false)
    private Integer altura;

    @ManyToOne
    @JoinColumn(name = "estado_id", nullable = false)
    private Estado estado;
}
