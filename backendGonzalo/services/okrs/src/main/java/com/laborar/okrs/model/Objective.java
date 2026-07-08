package com.laborar.okrs.model;

import com.laborar.okrs.model.enums.EstadoSalud;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Objetivo (OKR). El progreso vive acá (Opción A) y se actualiza en los check-ins.
 * Capa: model (dominio).
 */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "objective")
public class Objective extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(columnDefinition = "uuid", updatable = false)
    private UUID id;

    @Column(nullable = false, length = 160)
    private String titulo;

    @Column(length = 1000)
    private String descripcion;

    /** Encargado del objetivo (empleado, ref a MS-1). */
    @Column(name = "owner_id", columnDefinition = "uuid", nullable = false)
    private UUID ownerId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "period_id", nullable = false)
    private Period period;

    @Column(nullable = false)
    private int progreso = 0;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado_salud", nullable = false, length = 20)
    private EstadoSalud estadoSalud = EstadoSalud.EN_RIESGO;

    @Column(name = "ultima_actualizacion")
    private OffsetDateTime ultimaActualizacion;

    @OneToMany(mappedBy = "objective", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<KeyResult> keyResults = new ArrayList<>();
}
