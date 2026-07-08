package com.laborar.okrs.model;

import com.laborar.okrs.model.enums.EstadoCheckIn;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Check-in semanal de un autor: narrativa + avances de progreso por objetivo (items).
 * Capa: model (dominio).
 */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "check_in")
public class CheckIn extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(columnDefinition = "uuid", updatable = false)
    private UUID id;

    /** Quién hace el check-in (empleado, ref a MS-1). */
    @Column(name = "autor_id", columnDefinition = "uuid", nullable = false)
    private UUID autorId;

    @Column(nullable = false)
    private LocalDate fecha;

    @Column(length = 2000)
    private String victorias;

    @Column(length = 2000)
    private String impedimentos;

    @Column(name = "comentarios_gerencia", length = 2000)
    private String comentariosGerencia;

    @Column(name = "solicita_apoyo", nullable = false)
    private boolean solicitaApoyo = false;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EstadoCheckIn estado = EstadoCheckIn.BORRADOR;

    @OneToMany(mappedBy = "checkIn", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<CheckInItem> items = new ArrayList<>();
}
