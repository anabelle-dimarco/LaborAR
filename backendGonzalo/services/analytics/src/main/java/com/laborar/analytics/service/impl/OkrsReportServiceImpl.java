package com.laborar.analytics.service.impl;

import com.laborar.analytics.client.EmployeesClient;
import com.laborar.analytics.client.OkrsClient;
import com.laborar.analytics.client.dto.ExtEmployee;
import com.laborar.analytics.client.dto.ExtObjective;
import com.laborar.analytics.client.dto.ExtTaskSummary;
import com.laborar.analytics.dto.OkrsSummaryResponse;
import com.laborar.analytics.dto.OwnerOkrsRow;
import com.laborar.analytics.dto.TaskSummaryResponse;
import com.laborar.analytics.service.OkrsReportService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

/** Implementación de los reportes de OKRs y tareas. Capa: service (aplicación / negocio). */
@Service
public class OkrsReportServiceImpl implements OkrsReportService {

    private final OkrsClient okrsClient;
    private final EmployeesClient employeesClient;

    public OkrsReportServiceImpl(OkrsClient okrsClient, EmployeesClient employeesClient) {
        this.okrsClient = okrsClient;
        this.employeesClient = employeesClient;
    }

    @Override
    public OkrsSummaryResponse consolidado() {
        List<ExtObjective> objs = okrsClient.objectives(null);
        long total = objs.size();
        double promedio = objs.stream().mapToInt(ExtObjective::progreso).average().orElse(0);
        long saludables = objs.stream().filter(o -> "SALUDABLE".equals(o.estadoSalud())).count();
        long precaucion = objs.stream().filter(o -> "PRECAUCION".equals(o.estadoSalud())).count();
        long enRiesgo = objs.stream().filter(o -> "EN_RIESGO".equals(o.estadoSalud())).count();
        double tasa = total == 0 ? 0 : Math.round(saludables * 1000.0 / total) / 10.0;
        return new OkrsSummaryResponse(total, round(promedio), saludables, precaucion, enRiesgo, tasa);
    }

    @Override
    public List<OwnerOkrsRow> porOwner() {
        Map<UUID, ExtEmployee> empleados = employeesClient.all().stream()
                .collect(Collectors.toMap(ExtEmployee::id, Function.identity()));
        Map<UUID, List<ExtObjective>> porOwner = okrsClient.objectives(null).stream()
                .collect(Collectors.groupingBy(ExtObjective::ownerId));

        return porOwner.entrySet().stream().map(e -> {
            ExtEmployee emp = empleados.get(e.getKey());
            double promedio = e.getValue().stream().mapToInt(ExtObjective::progreso).average().orElse(0);
            return new OwnerOkrsRow(
                    e.getKey(),
                    emp != null ? emp.nombreCompleto() : null,
                    emp != null ? emp.areaNombre() : null,
                    e.getValue().size(),
                    round(promedio));
        }).toList();
    }

    @Override
    public TaskSummaryResponse resumenTareas() {
        ExtTaskSummary s = okrsClient.taskSummary();
        return new TaskSummaryResponse(s.total(), s.completadas(), s.proximasAVencer(), s.bloqueadas());
    }

    private double round(double v) {
        return Math.round(v * 10.0) / 10.0;
    }
}
