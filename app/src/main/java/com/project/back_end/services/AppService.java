package com.project.back_end.services;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.HashMap;

import com.project.back_end.DTO.AppointmentDTO;
import com.project.back_end.models.Admin;
import com.project.back_end.models.Appointment;
import com.project.back_end.models.Doctor;
import com.project.back_end.models.Patient;
import com.project.back_end.repo.AdminRepository;
import com.project.back_end.repo.AppointmentRepository;
import com.project.back_end.repo.DoctorRepository;
import com.project.back_end.repo.PatientRepository;

@Service
public class AppService {

    private final TokenService tokenService;
    private final DoctorRepository doctorRepository;
    private final PatientRepository patientRepository;
    private final AdminRepository adminRepository;
    private final AppointmentRepository appointmentRepository;
    private final PatientService patientService;

    public AppService(TokenService tokenService,
                      DoctorRepository doctorRepository,
                      PatientRepository patientRepository,
                      AdminRepository adminRepository,
                      AppointmentRepository appointmentRepository,
                      PatientService patientService) {

        this.tokenService = tokenService;
        this.doctorRepository = doctorRepository;
        this.patientRepository = patientRepository;
        this.adminRepository = adminRepository;
        this.appointmentRepository = appointmentRepository;
        this.patientService = patientService;
    }

    // ============================
    // 1. Validate Token
    // ============================
    public ResponseEntity<?> validateToken(String token, String role) {
        boolean valid = tokenService.validateToken(token, role);

        if (!valid) {
            return ResponseEntity.status(401).body("Invalid or expired token");
        }

        return ResponseEntity.ok("Token valid");
    }

    // ============================
    // 2. Admin Login
    // ============================
    public ResponseEntity<?> validateAdmin(String username, String password) {
        try {
            Admin admin = adminRepository.findByUsername(username);

            if (admin == null) {
                return ResponseEntity.status(401).body("Admin not found");
            }

            if (!admin.getPassword().equals(password)) {
                return ResponseEntity.status(401).body("Incorrect password");
            }

            String token = tokenService.generateToken(admin.getUsername(), "admin");

            Map<String, String> response = new HashMap<>();
            response.put("token", token);

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            return ResponseEntity.status(500).body("Server error");
        }
    }

    // ============================
    // 3. Filter Doctors
    // ============================
    public List<Doctor> filterDoctor(String name, String specialty, String time) {

        if (name == null && specialty == null && time == null) {
            return doctorRepository.findAll();
        }

        if (name != null && specialty != null && time != null) {
            return doctorRepository.filterByNameAndSpecialty(name, specialty);
        }

        if (name != null && specialty != null) {
            return doctorRepository.filterByNameAndSpecialty(name, specialty);
        }

        if (name != null) {
            return doctorRepository.filterByName(name);
        }

        if (specialty != null) {
            return doctorRepository.filterBySpecialty(specialty);
        }

        if (time != null) {
            return doctorRepository.filterByAvailableTime(time);
        }

        return doctorRepository.findAll();
    }

    // ============================
    // 4. Validate Appointment Time
    // ============================
    public int validateAppointment(Long doctorId, String requestedTime) {
        Doctor doctor = doctorRepository.findById(doctorId).orElse(null);

        if (doctor == null) {
            return -1; // doctor not found
        }

        List<String> available = doctor.getAvailableTimes();

        return available.contains(requestedTime) ? 1 : 0;
    }

    // ============================
    // 5. Validate Patient Registration
    // ============================
    public boolean validatePatient(Patient patient) {
        boolean emailExists = patientRepository.findByEmail(patient.getEmail()) != null;
        return !(emailExists);
    }

    // ============================
    // 6. Patient Login
    // ============================
    public ResponseEntity<?> validatePatientLogin(String email, String password) {
        try {
            Patient patient = patientRepository.findByEmail(email);

            if (patient == null) {
                return ResponseEntity.status(401).body("Patient not found");
            }

            if (!patient.getPassword().equals(password)) {
                return ResponseEntity.status(401).body("Incorrect password");
            }

            String token = tokenService.generateToken(patient.getEmail(), "patient");

            Map<String, String> response = new HashMap<>();
            response.put("token", token);

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            return ResponseEntity.status(500).body("Server error");
        }
    }

    // ============================
    // 7. Filter Patient Appointments
    // ============================
    public List<AppointmentDTO> filterPatient(String token, String condition, String doctorName) {

        String email = tokenService.extractEmail(token);
        if (email == null) return null;

        Patient patient = patientRepository.findByEmail(email);
        if (patient == null) return null;

        Long patientId = patient.getId();

        if (condition != null && doctorName != null) {
            return patientService.filterByDoctorAndCondition(patientId, doctorName, condition);
        }

        if (condition != null) {
            return patientService.filterByCondition(patientId, condition);
        }

        if (doctorName != null) {
            return patientService.filterByDoctor(patientId, doctorName);
        }

        return patientService.getPatientAppointment(patientId);
    }
}
