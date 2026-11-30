package edu.yeditepe.comp301.vehicle.controller;

import edu.yeditepe.comp301.vehicle.dto.AppointmentRequest;
import edu.yeditepe.comp301.vehicle.entity.ServiceAppointment;
import edu.yeditepe.comp301.vehicle.service.AppointmentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class AppointmentController {

    private final AppointmentService appointmentService;

    @PostMapping("/appointments")
    public ResponseEntity<ServiceAppointment> createAppointment(@Valid @RequestBody AppointmentRequest request) {
        return new ResponseEntity<>(appointmentService.createAppointment(request), HttpStatus.CREATED);
    }

    @GetMapping("/appointments/{id}")
    public ResponseEntity<ServiceAppointment> getAppointmentDetails(@PathVariable Long id) {
        return ResponseEntity.ok(appointmentService.getAppointmentById(id));
    }

    @GetMapping("/customers/{id}/appointments")
    public ResponseEntity<List<ServiceAppointment>> getCustomerAppointments(@PathVariable Long id) {
        return ResponseEntity.ok(appointmentService.getAppointmentsByCustomerId(id));
    }

    @GetMapping("/vehicles/{id}/appointments")
    public ResponseEntity<List<ServiceAppointment>> getVehicleAppointments(@PathVariable Long id) {
        return ResponseEntity.ok(appointmentService.getAppointmentsByVehicleId(id));
    }

    @GetMapping("/customers/{id}/appointments/total")
    public ResponseEntity<?> getCustomerAppointmentsTotal(@PathVariable Long id) {
        BigDecimal total = appointmentService.getCustomerAppointmentsTotal(id);
        Map<String, Object> response = new HashMap<>();
        response.put("customerId", id);
        response.put("totalEstimated", total);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/appointments/search")
    public ResponseEntity<List<ServiceAppointment>> searchByStatusAndDateAfter(
            @RequestParam String status,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate afterDate) {
        return ResponseEntity.ok(appointmentService.getAppointmentsByStatusAndDateAfter(status, afterDate));
    }
}