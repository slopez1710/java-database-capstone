/*
Import the overlay function for booking appointments from loggedPatient.js

  Import the deleteDoctor API function to remove doctors (admin role) from docotrServices.js

  Import function to fetch patient details (used during booking) from patientServices.js

  Function to create and return a DOM element for a single doctor card
    Create the main container for the doctor card
    Retrieve the current user role from localStorage
    Create a div to hold doctor information
    Create and set the doctor’s name
    Create and set the doctor's specialization
    Create and set the doctor's email
    Create and list available appointment times
    Append all info elements to the doctor info container
    Create a container for card action buttons
    === ADMIN ROLE ACTIONS ===
      Create a delete button
      Add click handler for delete button
     Get the admin token from localStorage
        Call API to delete the doctor
        Show result and remove card if successful
      Add delete button to actions container
   
    === PATIENT (NOT LOGGED-IN) ROLE ACTIONS ===
      Create a book now button
      Alert patient to log in before booking
      Add button to actions container
  
    === LOGGED-IN PATIENT ROLE ACTIONS === 
      Create a book now button
      Handle booking logic for logged-in patient   
        Redirect if token not available
        Fetch patient data with token
        Show booking overlay UI with doctor and patient info
      Add button to actions container
   
  Append doctor info and action buttons to the car
  Return the complete doctor card element
*/
// Imports
import { openBookingOverlay } from "./loggedPatient.js";
import { deleteDoctor } from "./doctorServices.js";
import { getPatientDetails } from "./patientServices.js";

export function createDoctorCard(doctor) {
  const userRole = localStorage.getItem("role"); // "ADMIN", "PATIENT", null
  const token = localStorage.getItem("token");

  // === CARD CONTAINER ===
  const card = document.createElement("div");
  card.className = "doctor-card";

  // === DOCTOR INFO SECTION ===
  const info = document.createElement("div");
  info.className = "doctor-info";

  const name = document.createElement("h3");
  name.textContent = doctor.name;

  const specialty = document.createElement("p");
  specialty.textContent = `Specialty: ${doctor.specialty}`;

  const email = document.createElement("p");
  email.textContent = `Email: ${doctor.email}`;

  // Available times
  const timesLabel = document.createElement("p");
  timesLabel.textContent = "Available Times:";

  const timesList = document.createElement("ul");
  doctor.availableTimes?.forEach(t => {
    const li = document.createElement("li");
    li.textContent = t;
    timesList.appendChild(li);
  });

  info.appendChild(name);
  info.appendChild(specialty);
  info.appendChild(email);
  info.appendChild(timesLabel);
  info.appendChild(timesList);

  // === ACTION BUTTONS SECTION ===
  const actions = document.createElement("div");
  actions.className = "doctor-actions";

  // ============================
  // ADMIN ROLE — DELETE DOCTOR
  // ============================
  if (userRole === "ADMIN") {
    const deleteBtn = document.createElement("button");
    deleteBtn.textContent = "Delete Doctor";
    deleteBtn.className = "delete-btn";

    deleteBtn.addEventListener("click", async () => {
      const adminToken = localStorage.getItem("token");

      if (!adminToken) {
        alert("Admin token missing. Please log in again.");
        return;
      }

      const confirmed = confirm(`Delete Dr. ${doctor.name}?`);
      if (!confirmed) return;

      const result = await deleteDoctor(doctor.id, adminToken);

      if (result.success) {
        alert("Doctor deleted successfully.");
        card.remove();
      } else {
        alert("Failed to delete doctor.");
      }
    });

    actions.appendChild(deleteBtn);
  }

  // ==========================================
  // PATIENT NOT LOGGED IN — SHOW LOGIN ALERT
  // ==========================================
  else if (userRole === "PATIENT" && !token) {
    const bookBtn = document.createElement("button");
    bookBtn.textContent = "Book Now";
    bookBtn.className = "book-btn";

    bookBtn.addEventListener("click", () => {
      alert("Please log in to book an appointment.");
      window.location.href = "/login.html";
    });

    actions.appendChild(bookBtn);
  }

  // ==========================================
  // LOGGED-IN PATIENT — BOOKING OVERLAY
  // ==========================================
  else if (userRole === "PATIENT" && token) {
    const bookBtn = document.createElement("button");
    bookBtn.textContent = "Book Now";
    bookBtn.className = "book-btn";

    bookBtn.addEventListener("click", async () => {
      const patient = await getPatientDetails(token);

      if (!patient) {
        alert("Unable to load patient details. Please log in again.");
        return;
      }

      // Open booking overlay UI
      openBookingOverlay({
        doctor,
        patient,
        token
      });
    });

    actions.appendChild(bookBtn);
  }

  // Append everything
  card.appendChild(info);
  card.appendChild(actions);

  return card;
}
