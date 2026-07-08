package com.laborar.identity.model;

import com.laborar.identity.model.enums.Role;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

/**
 * Usuario del sistema. Se asocia (opcionalmente) a un empleado de MS-1 vía {@code employeeId}:
 * ese id es el que viaja en el token y con el que cada microservicio resuelve la "propiedad" (ownership).
 * Capa: model (dominio).
 */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "app_user")
public class User extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(columnDefinition = "uuid", updatable = false)
    private UUID id;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(name = "password_hash", nullable = false)
    private String passwordHash;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Role role;

    /** Empleado de MS-1 al que representa este usuario (null para cuentas sin legajo, ej. dirección). */
    @Column(name = "employee_id", columnDefinition = "uuid")
    private UUID employeeId;

    @Column(nullable = false)
    private boolean activo = true;
}
