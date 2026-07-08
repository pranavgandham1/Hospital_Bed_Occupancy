package model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Represents a patient in the hospital.
 * 
 * Stores demographic info and admission metadata.
 * Patient IDs are auto-generated (P-001, P-002, ...).
 */
public class Patient {

    private static int idCounter = 1;
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd-MMM-yyyy HH:mm");

    private final String patientId;
    private final String name;
    private final int age;
    private final String gender;       // "Male", "Female", "Other"
    private final String contact;
    private final String diagnosis;
    private final LocalDateTime admissionTime;

    public Patient(String name, int age, String gender, String contact, String diagnosis) {
        this.patientId = String.format("P-%03d", idCounter++);
        this.name = name;
        this.age = age;
        this.gender = gender;
        this.contact = contact;
        this.diagnosis = diagnosis;
        this.admissionTime = LocalDateTime.now();
    }

    /**
     * Quick constructor for simple cases (name only).
     */
    public Patient(String name) {
        this(name, 0, "—", "—", "—");
    }

    // ── Getters ──────────────────────────────────────────

    public String getPatientId()    { return patientId; }
    public String getName()         { return name; }
    public int getAge()             { return age; }
    public String getGender()       { return gender; }
    public String getContact()      { return contact; }
    public String getDiagnosis()    { return diagnosis; }
    public LocalDateTime getAdmissionTime() { return admissionTime; }

    public String getFormattedAdmissionTime() {
        return admissionTime.format(FMT);
    }

    @Override
    public String toString() {
        return String.format("[%s] %s (Age: %d, %s) — %s | Admitted: %s",
                patientId, name, age, gender, diagnosis, getFormattedAdmissionTime());
    }

    /**
     * Compact string for UI display.
     */
    public String toShortString() {
        return name + " (" + patientId + ")";
    }
}
