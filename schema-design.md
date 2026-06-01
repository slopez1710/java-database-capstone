## MySQL Database Design
# patients, doctors, appointments, admin
### Table: Doctors
- id: INT, Primary Key, Auto Increment
- Name: TEXT, not null
- Last_Name: TEXT , not null
- Username: TEXT, Not Null, Unique
- Sex/Gender: foreign Key -> gender(id) ISO 5218
- Speciality: Foreign Key -> speciality(id)
- Language_Id: Foreign Key -> language(id)
- Id_location: foreign Key -> location(id)
### Table: Patients
- id: INT, Primary Key, Auto Increment

- first_name: TEXT, Not Null
- last_name: TEXT, Not Null

- gender_id: INT, Foreign Key → gender(id)

- dob: DATE, Not Null

- address: TEXT, Not Null

- email: TEXT, Not Null

- phone: TEXT, Not Null

- doctor_id: INT, Foreign Key → doctors(id)
- language_id: INT, Foreign Key -> language(id)
- location_id: INT, Foreign Key → location(id)
### Table: Language
- id: INT, Primary Key, Auto Increment

- name: TEXT, Not Null
### Table: admin 
- id: INT, Primary Key, Auto Increment

- username: TEXT, Not Null, Unique

- password_hash: TEXT, Not Null

- email: TEXT, Not Null

- role: TEXT, Not Null

- created_at: DATETIME, Not Null

- updated_at: DATETIME, Not Null
### Table: appointments
- id: INT, Primary Key, Auto Increment
- doctor_id: INT, Foreign Key → doctors(id)
- patient_id: INT, Foreign Key → patients(id)
- appointment_time: DATETIME, Not Null
- status: INT (0 = Scheduled, 1 = Completed, 2 = Cancelled)

### Table: Gender According to ISO 5218
- id: INT, Primary Key

- gender: TEXT, Not Null

0 = Not known

1 = Male

2 = Female

9 = Not applicable

## MongoDB Database Design
# prescriptions, feedback, logs, messages

### Collection: prescriptions

```json
{
  "_id": "ObjectId('64abc123456')",
  "patientName": "John Smith",
  "appointmentId": 51,
  "medication": "Paracetamol",
  "dosage": "500mg",
  "doctorNotes": "Take 1 tablet every 6 hours.",
  "refillCount": 2,
  "pharmacy": {
    "name": "Walgreens SF",
    "location": "Market Street"
  }
}
```

### Collection: Feedback
```json
{
  "_id": "ObjectId('64def987654')",
  "patientId": 51,
  "doctorId": 12,
  "appointmentId": 51,
  "rating": 4,
  "comment": "Doctor was very helpful and explained everything clearly.",
  "createdAt": "2024-05-01T11:00:00Z"
}

```
### Collection: logs
```json
{
  "_id": "ObjectId('64fed123abc')",
  "adminId": 3,
  "action": "Created new appointment",
  "target": {
    "type": "appointment",
    "id": 51
  },
  "ipAddress": "192.168.1.10",
  "timestamp": "2024-05-01T09:45:00Z"
}

```
### Collection: messages
```json
{
  "_id": "ObjectId('64aaa222bbb')",
  "senderId": 12,
  "receiverId": 51,
  "senderRole": "doctor",
  "receiverRole": "patient",
  "message": "Please remember to take your medication.",
  "appointmentId": 51,
  "timestamp": "2024-05-01T12:15:00Z",
  "read": false
}

```
