package pe.edu.upeu.sysflex.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@EqualsAndHashCode(callSuper=false)
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Setter
@Getter
@Entity
@Table(name="DETALLE")
public class Detalle {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "tienda_id", nullable = false)
    private Tienda tienda;

    @Column(name = "volumen", precision = 10, scale = 2, nullable = false)
    private BigDecimal volumen; // En m³

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "servicio_vehiculo_id", nullable = false)
    private ServicioVehiculo servicioVehiculo;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "estado_id", nullable = false)
    private Estado estado;

    @OneToMany(mappedBy = "detalle", cascade = CascadeType.ALL)
    private List<DocumentoDetalle> documentosDetalle = new ArrayList<>();
}
