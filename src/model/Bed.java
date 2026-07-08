package model;

/**
 * Represents a single hospital bed within a ward.
 * 
 * Each bed has:
 *   - a unique ID (e.g., "ICU-1")
 *   - a status (FREE, RESERVED, or OCCUPIED)
 *   - an optional Patient object (null when free)
 * 
 * State transitions are controlled:
 *   FREE → RESERVED (reserve)
 *   FREE → OCCUPIED (direct admit)
 *   RESERVED → OCCUPIED (confirm reservation, same patient only)
 *   RESERVED → FREE (cancel reservation)
 *   OCCUPIED → FREE (discharge)
 */
public class Bed {

    private final String bedId;
    private BedStatus status;
    private Patient patient;   // null when bed is FREE

    public Bed(String bedId) {
        this.bedId = bedId;
        this.status = BedStatus.FREE;
        this.patient = null;
    }

    // ── Getters ──────────────────────────────────────────

    public String getBedId() {
        return bedId;
    }

    public BedStatus getStatus() {
        return status;
    }

    public Patient getPatient() {
        return patient;
    }

    /**
     * Convenience method — returns patient name or null.
     */
    public String getPatientName() {
        return patient != null ? patient.getName() : null;
    }

    // ── State-transition methods ─────────────────────────

    /**
     * Reserves this bed for an incoming patient.
     * Transition: FREE → RESERVED
     */
    public boolean reserve(Patient patient) {
        if (status != BedStatus.FREE) {
            return false;
        }
        this.status = BedStatus.RESERVED;
        this.patient = patient;
        return true;
    }

    /**
     * Backward-compatible reserve with just a name.
     */
    public boolean reserve(String patientName) {
        return reserve(new Patient(patientName));
    }

    /**
     * Admits a patient — transitions the bed to OCCUPIED.
     * Allowed from FREE (direct admit) or RESERVED (confirm reservation).
     */
    public boolean admit(Patient patient) {
        if (status == BedStatus.OCCUPIED) {
            return false;
        }
        // If reserved, only the same patient can be admitted
        if (status == BedStatus.RESERVED && this.patient != null
                && !this.patient.getName().equalsIgnoreCase(patient.getName())) {
            return false;
        }
        this.status = BedStatus.OCCUPIED;
        this.patient = patient;
        return true;
    }

    /**
     * Backward-compatible admit with just a name.
     */
    public boolean admit(String patientName) {
        return admit(new Patient(patientName));
    }

    /**
     * Discharges the patient — transitions the bed back to FREE.
     * Works for both OCCUPIED → FREE and RESERVED → FREE.
     */
    public boolean discharge() {
        if (status == BedStatus.FREE) {
            return false;
        }
        this.status = BedStatus.FREE;
        this.patient = null;
        return true;
    }

    /**
     * Checks if this bed is available (FREE).
     */
    public boolean isAvailable() {
        return status == BedStatus.FREE;
    }

    @Override
    public String toString() {
        String info = "Bed " + bedId + " [" + status + "]";
        if (patient != null) {
            info += " — " + patient.toShortString();
        }
        return info;
    }
}
