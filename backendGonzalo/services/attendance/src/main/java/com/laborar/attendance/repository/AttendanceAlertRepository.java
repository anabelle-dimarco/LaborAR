package com.laborar.attendance.repository;

import com.laborar.attendance.model.AttendanceAlert;
import com.laborar.attendance.model.enums.EstadoAlerta;
import com.laborar.attendance.model.enums.TipoAlerta;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

/**
 * Acceso a datos de {@link AttendanceAlert}. Capa: repository (persistencia).
 * (El motor que las genera se implementa en la próxima iteración.)
 */
public interface AttendanceAlertRepository extends JpaRepository<AttendanceAlert, UUID> {

    List<AttendanceAlert> findByEstado(EstadoAlerta estado);

    List<AttendanceAlert> findByTipoAndEstado(TipoAlerta tipo, EstadoAlerta estado);

    List<AttendanceAlert> findByTipo(TipoAlerta tipo);

    /** Evita alertas duplicadas al re-ejecutar el motor sobre la misma fecha. */
    boolean existsByEmployeeIdAndTipoAndFechaAndEstado(
            UUID employeeId, TipoAlerta tipo, java.time.LocalDate fecha, EstadoAlerta estado);
}
