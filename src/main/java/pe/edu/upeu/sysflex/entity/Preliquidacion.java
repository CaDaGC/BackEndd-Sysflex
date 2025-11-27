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
@Table(name="PRELIQUIDACION")
public class Preliquidacion {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "servicio_vehiculo_id", nullable = false)
    private ServicioVehiculo servicioVehiculo;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ruta_id", nullable = false)
    private TipoRuta ruta;

    @Column(name = "costo_base", nullable = false, precision = 10, scale = 2)
    private BigDecimal costoBase;

    @Column(name = "gasto_adicional", precision = 10, scale = 2)
    private BigDecimal gastoAdicional;

    @Column(name = "motivo_ga", length = 50)
    private String motivoGa;

    @Column(name = "costo", nullable = false, precision = 10, scale = 2)
    private BigDecimal costo;
}
