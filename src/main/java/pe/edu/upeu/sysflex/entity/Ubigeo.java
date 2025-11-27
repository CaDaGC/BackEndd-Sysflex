package pe.edu.upeu.sysflex.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;


@EqualsAndHashCode(callSuper=false)
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Setter
@Getter
@Entity
@Table(name="UBIGEO")
public class Ubigeo {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "nombre", length = 50, nullable = false)
    private String nombre;

    @Column(name = "nivel", nullable = false)
    private Integer nivel;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "ubigeo_id", nullable = false)
    @JsonIgnore
    private Ubigeo ubigeo;
}
