# Architecture summary

This Spring Boot application uses both MVC and REST controllers To manage Clinic Appointments. Thymeleaf templates are used for the frontend interface such as dashboard,schedule an apponitment(user),see current appointments,patient prescriptions while REST APIs serve all other modules(create an appointment (POST),Delete An appointment, Update an appointment). The application interacts with two databases—MySQL (for patient, doctor, appointment, and admin data) and MongoDB (for prescriptions). All controllers route requests through a common service layer, which in turn delegates to the appropriate repositories. MySQL uses JPA entities while MongoDB uses document models

# Numbered Flow of Data and Control
1. User accesses AdminDashboard or Appointment pages.
2. The action is routed to the appropriate Thymeleaf or REST controller.
3. The controller calls the service layer
4. The Service layer calls the appropiate repository (patient,doctors,appointments)
5. Each repository will execute an operation (CRUD)
6. The Repository will return the data requested 
7. The user will see the data requested 