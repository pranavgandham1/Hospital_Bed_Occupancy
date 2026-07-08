package model;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Represents a hospital ward containing a fixed set of beds.
 * 
 * Internally uses a LinkedHashMap&lt;String, Bed&gt; to map bed IDs to Bed
 * objects, preserving insertion order for consistent display.
 * 
 * Enhanced with:
 *   - Patient search across all beds
 *   - Transfer support
 *   - Detailed statistics
 */
public class Ward {

    private final String wardName;
    private final String wardType;      // e.g., "ICU", "General", "Emergency"
    private final Map<String, Bed> beds; // bedId → Bed

    /**
     * Creates a ward with a type and given number of beds.
     */
    public Ward(String wardName, String wardType, int numberOfBeds) {
        this.wardName = wardName;
        this.wardType = wardType;
        this.beds = new LinkedHashMap<>();
        for (int i = 1; i <= numberOfBeds; i++) {
            String bedId = wardName + "-" + i;
            beds.put(bedId, new Bed(bedId));
        }
    }

    /**
     * Creates a ward with default type "General".
     */
    public Ward(String wardName, int numberOfBeds) {
        this(wardName, "General", numberOfBeds);
    }

    // ── Getters ──────────────────────────────────────────

    public String getWardName() { return wardName; }
    public String getWardType() { return wardType; }
    public int getTotalBeds()   { return beds.size(); }

    public Map<String, Bed> getBeds() {
        return Collections.unmodifiableMap(beds);
    }

    // ── Query methods ────────────────────────────────────

    /** Returns a List of all beds that are currently FREE. */
    public List<Bed> getAvailableBeds() {
        return beds.values().stream()
                .filter(Bed::isAvailable)
                .collect(Collectors.toList());
    }

    /** Returns a List of beds matching a specific status. */
    public List<Bed> getBedsByStatus(BedStatus status) {
        return beds.values().stream()
                .filter(b -> b.getStatus() == status)
                .collect(Collectors.toList());
    }

    /** Returns the count of occupied beds. */
    public int getOccupiedCount() {
        return (int) beds.values().stream()
                .filter(b -> b.getStatus() == BedStatus.OCCUPIED).count();
    }

    /** Returns the count of reserved beds. */
    public int getReservedCount() {
        return (int) beds.values().stream()
                .filter(b -> b.getStatus() == BedStatus.RESERVED).count();
    }

    /** Returns the count of free beds. */
    public int getFreeCount() {
        return (int) beds.values().stream()
                .filter(Bed::isAvailable).count();
    }

    /** Finds a Bed object by its ID. Returns null if not found. */
    public Bed findBed(String bedId) {
        return beds.get(bedId);
    }

    /**
     * Searches for a patient by name (case-insensitive, partial match).
     * Returns the Bed the patient is in, or null.
     */
    public Bed findPatientBed(String patientName) {
        String search = patientName.toLowerCase();
        return beds.values().stream()
                .filter(b -> b.getPatientName() != null
                        && b.getPatientName().toLowerCase().contains(search))
                .findFirst()
                .orElse(null);
    }

    /**
     * Returns all beds that have a patient whose name matches the search.
     */
    public List<Bed> searchPatients(String query) {
        String search = query.toLowerCase();
        return beds.values().stream()
                .filter(b -> b.getPatient() != null && (
                        b.getPatient().getName().toLowerCase().contains(search)
                        || b.getPatient().getPatientId().toLowerCase().contains(search)))
                .collect(Collectors.toList());
    }

    /**
     * Computes occupancy rate for this ward.
     * Counts both OCCUPIED and RESERVED beds as "in use".
     */
    public double getOccupancyRate() {
        if (beds.isEmpty()) return 0.0;
        long inUse = beds.values().stream()
                .filter(b -> b.getStatus() != BedStatus.FREE).count();
        return (double) inUse / beds.size() * 100.0;
    }

    @Override
    public String toString() {
        return String.format("Ward %-12s [%s] | Total: %d | Free: %d | Reserved: %d | Occupied: %d | Occupancy: %.1f%%",
                wardName, wardType, getTotalBeds(), getFreeCount(), getReservedCount(), getOccupiedCount(), getOccupancyRate());
    }
}
