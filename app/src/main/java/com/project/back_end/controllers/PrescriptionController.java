package com.project.back_end.controllers;

import com.project.back_end.models.Prescription;
import com.project.back_end.services.PrescriptionService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/prescriptions")
public class PrescriptionController {

    private final PrescriptionService prescriptionService;

    public PrescriptionController(PrescriptionService prescriptionService) {
        this.prescriptionService = prescriptionService;
    }

    @PostMapping
    public ResponseEntity<?> savePrescription(@RequestBody Prescription prescription) {
        Map<String, Object> result = prescriptionService.savePrescription(prescription);
        return ResponseEntity.status((int) result.get("status")).body(result);
    }

    @GetMapping("/{appointmentId}")
    public ResponseEntity<?> getPrescription(@PathVariable Long appointmentId) {
        Map<String, Object> result = prescriptionService.getPrescription(appointmentId);
        return ResponseEntity.status((int) result.get("status")).body(result);
    }
}
