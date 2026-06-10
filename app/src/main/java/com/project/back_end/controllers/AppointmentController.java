package com.project.back_end.controllers;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;
import java.time.LocalDateTime;
import com.project.back_end.models.Patient;
import com.project.back_end.models.Appointment;
import com.project.back_end.services.AppService;
import com.project.back_end.services.AppointmentService;
@RestController
@RequestMapping("/api/appointments")
public class AppointmentController {

    private final AppointmentService appointmentService;

    public AppointmentController(AppointmentService appointmentService) {
        this.appointmentService = appointmentService;
    }

    @GetMapping("/doctor/{doctorId}")
    public ResponseEntity<?> getDoctorAppointments(
            @PathVariable Long doctorId,
            @RequestParam String start,
            @RequestParam String end) {

        LocalDateTime s = LocalDateTime.parse(start);
        LocalDateTime e = LocalDateTime.parse(end);

        return ResponseEntity.ok(
                appointmentService.getAppointmentsForDoctor(doctorId, s, e)
        );
    }

    @PutMapping("/{id}/status/{status}")
    public ResponseEntity<?> updateStatus(@PathVariable long id, @PathVariable int status) {
        appointmentService.updateStatus(id, status);
        return ResponseEntity.ok("Updated");
    }
}

