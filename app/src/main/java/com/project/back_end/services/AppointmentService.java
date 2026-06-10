package com.project.back_end.services;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import com.project.back_end.models.Appointment;
import com.project.back_end.repo.AppointmentRepository;
import com.project.back_end.repo.PatientRepository;
import com.project.back_end.repo.DoctorRepository;
import com.project.back_end.services.TokenService;
@Service
public class AppointmentService {
    private final AppointmentRepository appointmentRepository;
    private final TokenService tokenService;
    private final PatientRepository patientRepository;
    private final DoctorRepository doctorRepository;
    public AppointmentService(AppointmentRepository appointmentRepository, TokenService tokenService, PatientRepository patientRepository, DoctorRepository doctorRepository) {
        this.appointmentRepository = appointmentRepository;
        this.tokenService = tokenService;
        this.patientRepository = patientRepository;
        this.doctorRepository = doctorRepository;
    }
    @Transactional
    public int bookAppointment(Appointment appointment) {
        try {
            appointmentRepository.save(appointment);
            return 1; // Success
        } catch (Exception e) {
            e.printStackTrace();
            return 0; // Failure
        }
    }
    @Transactional
    public String updateAppointment(Appointment appointment, Long patientId) {
        try {
            Appointment existingAppointment = appointmentRepository.findById(appointment.getId()).orElse(null);     
            if (existingAppointment == null) {
                return "Appointment not found";
            }
            if (!existingAppointment.getPatient().getId().equals(patientId)) {
                return "Unauthorized: Patient ID does not match";
            }
            if (!isAppointmentAvailable(appointment.getDoctor().getId(), appointment.getAppointmentTime(), appointment.getId())) {
                return "Doctor is not available at the specified time";
            }
            existingAppointment.setDoctor(appointment.getDoctor());
            existingAppointment.setAppointmentTime(appointment.getAppointmentTime());
            appointmentRepository.save(existingAppointment);
            return "Appointment updated successfully";
        } catch (Exception e) {
            e.printStackTrace();
            return "Failed to update appointment";
        }
    }
    private boolean isAppointmentAvailable(Long doctorId, LocalDateTime appointmentTime, Long excludeAppointmentId) {
        for (Appointment existing : appointmentRepository.findAll()) {
            if (existing.getDoctor() != null
                    && existing.getDoctor().getId().equals(doctorId)
                    && existing.getAppointmentTime() != null
                    && existing.getAppointmentTime().equals(appointmentTime)
                    && (excludeAppointmentId == null || !existing.getId().equals(excludeAppointmentId))) {
                return false;
            }
        }
        return true;
    }
    @Transactional
    public String cancelAppointment(Long appointmentId, Long patientId) {
        try {
            Appointment existingAppointment = appointmentRepository.findById(appointmentId).orElse(null);
            if (existingAppointment == null) {      
                return "Appointment not found";
            }
            if (!existingAppointment.getPatient().getId().equals(patientId)) {
                return "Unauthorized: Patient ID does not match";
            }
            appointmentRepository.delete(existingAppointment);
            return "Appointment canceled successfully"; 
        } catch (Exception e) {
            e.printStackTrace();
            return "Failed to cancel appointment";
        }
    }
    @Transactional
    public List<Appointment> getAppointments(Long doctorId, LocalDate date, String patientName) {
        LocalDateTime startOfDay = date.atStartOfDay();
        LocalDateTime endOfDay = date.atTime(LocalTime.MAX);
        if (patientName != null && !patientName.isEmpty()) {
            return appointmentRepository.findByDoctorIdAndPatient_NameContainingIgnoreCaseAndAppointmentTimeBetween(        
                    doctorId, patientName, startOfDay, endOfDay);
        } else {
            return appointmentRepository.findByDoctorIdAndAppointmentTimeBetween(doctorId, startOfDay, endOfDay);
        }
    }
    @Transactional
    public String changeStatus(Long appointmentId, int status) {
        try {
            appointmentRepository.updateStatus(status, appointmentId);
            return "Appointment status updated successfully";
        } catch (Exception e) {
            e.printStackTrace();    
            return "Failed to update appointment status";
        }
    }

    public void updateStatus(long id, int status) {
        appointmentRepository.updateStatus(status, id);
    }
      public List<Appointment> getAppointmentsForDoctor(Long doctorId, LocalDateTime start, LocalDateTime end) {
        return appointmentRepository.findByDoctorIdAndAppointmentTimeBetween(doctorId, start, end);
    }
    }   

// 1. **Add @Service Annotation**:
//    - To indicate that this class is a service layer class for handling business logic.
//    - The `@Service` annotation should be added before the class declaration to mark it as a Spring service component.
//    - Instruction: Add `@Service` above the class definition.

// 2. **Constructor Injection for Dependencies**:
//    - The `AppointmentService` class requires several dependencies like `AppointmentRepository`, `Service`, `TokenService`, `PatientRepository`, and `DoctorRepository`.
//    - These dependencies should be injected through the constructor.
//    - Instruction: Ensure constructor injection is used for proper dependency management in Spring.

// 3. **Add @Transactional Annotation for Methods that Modify Database**:
//    - The methods that modify or update the database should be annotated with `@Transactional` to ensure atomicity and consistency of the operations.
//    - Instruction: Add the `@Transactional` annotation above methods that interact with the database, especially those modifying data.

// 4. **Book Appointment Method**:
//    - Responsible for saving the new appointment to the database.
//    - If the save operation fails, it returns `0`; otherwise, it returns `1`.
//    - Instruction: Ensure that the method handles any exceptions and returns an appropriate result code.

// 5. **Update Appointment Method**:
//    - This method is used to update an existing appointment based on its ID.
//    - It validates whether the patient ID matches, checks if the appointment is available for updating, and ensures that the doctor is available at the specified time.
//    - If the update is successful, it saves the appointment; otherwise, it returns an appropriate error message.
//    - Instruction: Ensure proper validation and error handling is included for appointment updates.

// 6. **Cancel Appointment Method**:
//    - This method cancels an appointment by deleting it from the database.
//    - It ensures the patient who owns the appointment is trying to cancel it and handles possible errors.
//    - Instruction: Make sure that the method checks for the patient ID match before deleting the appointment.

// 7. **Get Appointments Method**:
//    - This method retrieves a list of appointments for a specific doctor on a particular day, optionally filtered by the patient's name.
//    - It uses `@Transactional` to ensure that database operations are consistent and handled in a single transaction.
//    - Instruction: Ensure the correct use of transaction boundaries, especially when querying the database for appointments.

// 8. **Change Status Method**:
//    - This method updates the status of an appointment by changing its value in the database.
//    - It should be annotated with `@Transactional` to ensure the operation is executed in a single transaction.
//    - Instruction: Add `@Transactional` before this method to ensure atomicity when updating appointment status.



