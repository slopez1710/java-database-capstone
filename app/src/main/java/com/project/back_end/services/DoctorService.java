package com.project.back_end.services;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import com.project.back_end.models.Doctor;
import com.project.back_end.repo.AppointmentRepository;
import com.project.back_end.repo.DoctorRepository;

@Service
public class DoctorService {

    private final DoctorRepository doctorRepository;
    private final AppointmentRepository appointmentRepository;
    private final TokenService tokenService;

    public DoctorService(DoctorRepository doctorRepository,
                         AppointmentRepository appointmentRepository,
                         TokenService tokenService) {
        this.doctorRepository = doctorRepository;
        this.appointmentRepository = appointmentRepository;
        this.tokenService = tokenService;
    }

    // ============================
    // 1. Doctor Availability
    // ============================
    @Transactional
    public List<LocalTime> getDoctorAvailability(Long doctorId, LocalDate date) {

        Doctor doctor = doctorRepository.findById(doctorId).orElse(null);
        if (doctor == null) return List.of();

        // Convert available times (String → LocalTime)
        List<LocalTime> availableTimes = doctor.getAvailableTimes()
                .stream()
                .map(LocalTime::parse)
                .toList();

        // Get booked times for that date
        List<LocalTime> bookedTimes = appointmentRepository
                .findByDoctorIdAndAppointmentTimeBetween(
                        doctorId,
                        date.atStartOfDay(),
                        date.atTime(LocalTime.MAX)
                )
                .stream()
                .map(a -> a.getAppointmentTime().toLocalTime())
                .toList();

        // Filter out booked times
        return availableTimes.stream()
                .filter(time -> !bookedTimes.contains(time))
                .toList();
    }

    // ============================
    // 2. Save Doctor
    // ============================
    @Transactional
    public int saveDoctor(Doctor doctor) {
        try {
            if (doctorRepository.findByEmail(doctor.getEmail()) != null) {
                return -1; // Email conflict
            }
            doctorRepository.save(doctor);
            return 1;
        } catch (Exception e) {
            e.printStackTrace();
            return 0;
        }
    }

    // ============================
    // 3. Update Doctor
    // ============================
    @Transactional
    public int updateDoctor(Doctor doctor) {
        try {
            if (!doctorRepository.existsById(doctor.getId())) {
                return -1; // Not found
            }
            doctorRepository.save(doctor);
            return 1;
        } catch (Exception e) {
            e.printStackTrace();
            return 0;
        }
    }

    // ============================
    // 4. Get All Doctors
    // ============================
    @Transactional
    public List<Doctor> getDoctors() {
        return doctorRepository.findAll();
    }

    // ============================
    // 5. Delete Doctor
    // ============================
    @Transactional
    public int deleteDoctor(Long doctorId) {
        try {
            if (!doctorRepository.existsById(doctorId)) {
                return -1;
            }

            doctorRepository.deleteById(doctorId);
            appointmentRepository.deleteAllByDoctorId(doctorId);

            return 1;
        } catch (Exception e) {
            e.printStackTrace();
            return 0;
        }
    }

    // ============================
    // 6. Doctor Login
    // ============================
    @Transactional
    public String validateDoctor(String email, String password) {
        try {
            Doctor doctor = doctorRepository.findByEmail(email);

            if (doctor == null) return "Doctor not found";
            if (!doctor.getPassword().equals(password)) return "Invalid password";

            // Token contains email + role
            return tokenService.generateToken(email, "doctor");

        } catch (Exception e) {
            e.printStackTrace();
            return "Failed to validate doctor";
        }
    }

    // ============================
    // 7. Search by Name
    // ============================
    @Transactional
    public List<Doctor> findDoctorByName(String name) {
        return doctorRepository.findByNameContainingIgnoreCase(name);
    }

    // ============================
    // 8. Filtering Logic
    // ============================
    @Transactional
    public List<Doctor> filterDoctorsByNameSpecilityandTime(String name, String specialty, String time) {
        List<Doctor> doctors =
                doctorRepository.findByNameContainingIgnoreCaseAndSpecialtyIgnoreCase(name, specialty);

        return filterDoctorByTime(doctors, time);
    }

    @Transactional
    public List<Doctor> filterDoctorByTime(List<Doctor> doctors, String time) {
        return doctors.stream()
                .filter(doctor -> doctor.getAvailableTimes().stream()
                        .anyMatch(t -> {
                            LocalTime lt = LocalTime.parse(t);
                            return time.equalsIgnoreCase("AM")
                                    ? lt.isBefore(LocalTime.NOON)
                                    : lt.equals(LocalTime.NOON) || lt.isAfter(LocalTime.NOON);
                        }))
                .toList();
    }

    @Transactional
    public List<Doctor> filterDoctorByNameAndTime(String name, String time) {
        return filterDoctorByTime(
                doctorRepository.findByNameContainingIgnoreCase(name),
                time
        );
    }

    @Transactional
    public List<Doctor> filterByNameAndSpecialty(String name, String specialty) {
        return doctorRepository.findByNameContainingIgnoreCaseAndSpecialtyIgnoreCase(name, specialty);
    }

    @Transactional
    public List<Doctor> filterDoctorByTimeAndSpecility(String specialty, String time) {
        return filterDoctorByTime(
                doctorRepository.findBySpecialtyIgnoreCase(specialty),
                time
        );
    }

    @Transactional
    public List<Doctor> filterDoctorBySpecility(String specialty) {
        return doctorRepository.findBySpecialtyIgnoreCase(specialty);
    }

    @Transactional
    public List<Doctor> filterDoctorsByTime(String time) {
        return filterDoctorByTime(doctorRepository.findAll(), time);
    }
}
