package com.project.back_end.controllers;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;
import com.project.back_end.DTO.Login;
import com.project.back_end.models.Patient;
import com.project.back_end.repo.PatientRepository;
import com.project.back_end.services.AppService;
import com.project.back_end.services.PatientService;
@RestController
@RequestMapping("/api/patients")
public class PatientController {

    private final PatientService patientService;

    public PatientController(PatientService patientService) {
        this.patientService = patientService;
    }

    @GetMapping("/email/{email}")
    public ResponseEntity<?> getByEmail(@PathVariable String email) {
        Patient p = patientService.getPatientByEmail(email);
        return ResponseEntity.ok(p);
    }

    @GetMapping("/lookup")
    public ResponseEntity<?> getByEmailOrPhone(
            @RequestParam String email,
            @RequestParam String phone) {

        Patient p = patientService.getPatientByEmailOrPhone(email, phone);
        return ResponseEntity.ok(p);
    }
}
