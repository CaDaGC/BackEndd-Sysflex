package pe.edu.upeu.sysflex.entity;

import jakarta.persistence.*;
import lombok.*;

@EqualsAndHashCode(callSuper=false)
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Setter
@Getter
@Entity
@Table(name="TIENDA")
public class Tienda {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "tipo_cliente_id", nullable = false)
    private TipoCliente tipoCliente;

    @Column(name = "ruc", length = 15, nullable = false)
    private String ruc;

    @Column(name = "razon_social", length = 50, nullable = false)
    private String razonSocial;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "ubigeo_id", nullable = false)
    private Ubigeo ubigeo;

    @Column(name = "telefono", length = 15, nullable = false)
    private String telefono;

    @Column(name = "vh_inicio", length = 10, nullable = false)
    private String vhInicio;

    @Column(name = "vh_fin", length = 10, nullable = false)
    private String vhFin;

    @Column(name = "direccion", length = 150, nullable = false)
    private String direccion;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "estado_id", nullable = false)
    private Estado estado;
}
