package pe.edu.upeu.sysflex.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@EqualsAndHashCode(callSuper=false)
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Setter
@Getter
@Entity
@Table(name="DOCUMENTO_DETALLE")
public class DocumentoDetalle {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "tipo_documento_id", nullable = false)
    private TipoDocumento tipoDocumento;

    @Column(name = "observacion", length = 100)
    private String observacion;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "detalle_id", nullable = false)
    private Detalle detalle;

    @Column(name = "url_1", length = 500)
    private String url1;

    @Column(name = "fecha_1")
    private LocalDate fecha1;

    @Column(name = "url_2", length = 500)
    private String url2;

    @Column(name = "fecha_2")
    private LocalDate fecha2;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "estado_id")
    private Estado estado;
}
