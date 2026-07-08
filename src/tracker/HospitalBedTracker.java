package tracker;

import model.*;
import model.ActivityLogEntry.Action;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Core tracker that maps ward names to Ward objects.
 * 
 * Enhanced with:
 *   - Activity logging (List of ActivityLogEntry)
 *   - Patient search across all wards (Map iteration + stream filtering)
 *   - Patient transfer between beds/wards
 *   - Statistics and analytics
 *   - Ward type support
 * 
 * Data structures used:
 *   Map<String, Ward>          — wardName → Ward (primary structure)
 *   List<ActivityLogEntry>     — chronological event log
 *   Set<String>                — unique ward names
 */
public class HospitalBedTracker {

    private final Map<String, Ward> wards;
    private final List<ActivityLogEntry> activityLog;

    public HospitalBedTracker() {
        this.wards = new LinkedHashMap<>();
        this.activityLog = new ArrayList<>();
    }

    // ══════════════════════════════════════════════════════
    //  WARD MANAGEMENT
    // ══════════════════════════════════════════════════════

    /**
     * Adds a new ward with a type and specified number of beds.
     */
    public boolean addWard(String wardName, String wardType, int numberOfBeds) {
        if (wards.containsKey(wardName)) {
            System.out.println("  ✗ Ward '" + wardName + "' already exists.");
            return false;
        }
        if (numberOfBeds <= 0) {
            System.out.println("  ✗ Number of beds must be positive.");
            return false;
        }
        wards.put(wardName, new Ward(wardName, wardType, numberOfBeds));
        log(Action.ADD_WARD, wardName, null, null,
                "Ward '" + wardName + "' (" + wardType + ") added with " + numberOfBeds + " beds.");
        System.out.println("  ✓ Ward '" + wardName + "' (" + wardType + ") added with " + numberOfBeds + " beds.");
        return true;
    }

    /**
     * Backward-compatible add with default type.
     */
    public boolean addWard(String wardName, int numberOfBeds) {
        return addWard(wardName, "General", numberOfBeds);
    }

    /**
     * Removes a ward. Only allowed if all beds are FREE.
     */
    public boolean removeWard(String wardName) {
        Ward ward = wards.get(wardName);
        if (ward == null) {
            System.out.println("  ✗ Ward '" + wardName + "' not found.");
            return false;
        }
        if (ward.getFreeCount() != ward.getTotalBeds()) {
            System.out.println("  ✗ Cannot remove ward — some beds are still occupied/reserved.");
            return false;
        }
        wards.remove(wardName);
        log(Action.REMOVE_WARD, wardName, null, null, "Ward '" + wardName + "' removed.");
        System.out.println("  ✓ Ward '" + wardName + "' removed.");
        return true;
    }

    // ══════════════════════════════════════════════════════
    //  BED OPERATIONS (Controlled state transitions)
    // ══════════════════════════════════════════════════════

    /**
     * Admits a patient (with full details) to a specific bed.
     */
    public boolean admitPatient(String wardName, String bedId, Patient patient) {
        Ward ward = getWardOrWarn(wardName);
        if (ward == null) return false;

        Bed bed = ward.findBed(bedId);
        if (bed == null) {
            System.out.println("  ✗ Bed '" + bedId + "' not found in ward '" + wardName + "'.");
            return false;
        }

        if (bed.admit(patient)) {
            log(Action.ADMIT, wardName, bedId, patient.getName(),
                    patient.toShortString() + " admitted to bed " + bedId);
            System.out.println("  ✓ Patient '" + patient.getName() + "' admitted to bed " + bedId + " in ward " + wardName + ".");
            return true;
        } else {
            System.out.println("  ✗ Cannot admit — bed " + bedId + " is " + bed.getStatus()
                    + (bed.getPatientName() != null ? " (by " + bed.getPatientName() + ")" : "") + ".");
            return false;
        }
    }

    /**
     * Backward-compatible admit with just a name string.
     */
    public boolean admitPatient(String wardName, String bedId, String patientName) {
        return admitPatient(wardName, bedId, new Patient(patientName));
    }

    /**
     * Auto-admits a patient to the first free bed in a ward.
     */
    public String admitPatientAuto(String wardName, Patient patient) {
        Ward ward = getWardOrWarn(wardName);
        if (ward == null) return null;

        List<Bed> freeBeds = ward.getAvailableBeds();
        if (freeBeds.isEmpty()) {
            System.out.println("  ✗ No free beds available in ward '" + wardName + "'.");
            return null;
        }

        Bed bed = freeBeds.get(0);
        bed.admit(patient);
        log(Action.ADMIT, wardName, bed.getBedId(), patient.getName(),
                patient.toShortString() + " auto-admitted to bed " + bed.getBedId());
        System.out.println("  ✓ Patient '" + patient.getName() + "' auto-admitted to bed " + bed.getBedId()
                + " in ward " + wardName + ".");
        return bed.getBedId();
    }

    /**
     * Backward-compatible auto-admit with just a name string.
     */
    public String admitPatientAuto(String wardName, String patientName) {
        return admitPatientAuto(wardName, new Patient(patientName));
    }

    /**
     * Reserves a bed for an incoming patient.
     */
    public boolean reserveBed(String wardName, String bedId, Patient patient) {
        Ward ward = getWardOrWarn(wardName);
        if (ward == null) return false;

        Bed bed = ward.findBed(bedId);
        if (bed == null) {
            System.out.println("  ✗ Bed '" + bedId + "' not found in ward '" + wardName + "'.");
            return false;
        }

        if (bed.reserve(patient)) {
            log(Action.RESERVE, wardName, bedId, patient.getName(),
                    "Bed " + bedId + " reserved for " + patient.toShortString());
            System.out.println("  ✓ Bed " + bedId + " reserved for patient '" + patient.getName() + "' in ward " + wardName + ".");
            return true;
        } else {
            System.out.println("  ✗ Cannot reserve — bed " + bedId + " is already " + bed.getStatus() + ".");
            return false;
        }
    }

    /**
     * Backward-compatible reserve with just a name string.
     */
    public boolean reserveBed(String wardName, String bedId, String patientName) {
        return reserveBed(wardName, bedId, new Patient(patientName));
    }

    /**
     * Discharges a patient from a bed.
     */
    public boolean dischargePatient(String wardName, String bedId) {
        Ward ward = getWardOrWarn(wardName);
        if (ward == null) return false;

        Bed bed = ward.findBed(bedId);
        if (bed == null) {
            System.out.println("  ✗ Bed '" + bedId + "' not found in ward '" + wardName + "'.");
            return false;
        }

        String patientName = bed.getPatientName();
        BedStatus prevStatus = bed.getStatus();

        if (bed.discharge()) {
            Action action = prevStatus == BedStatus.RESERVED ? Action.CANCEL_RESERVE : Action.DISCHARGE;
            log(action, wardName, bedId, patientName,
                    (patientName != null ? patientName : "Unknown") + " discharged from bed " + bedId);
            System.out.println("  ✓ Patient '" + patientName + "' discharged from bed " + bedId
                    + " in ward " + wardName + ". Bed is now FREE.");
            return true;
        } else {
            System.out.println("  ✗ Bed " + bedId + " is already FREE — nothing to discharge.");
            return false;
        }
    }

    // ══════════════════════════════════════════════════════
    //  TRANSFER  (Move patient between beds/wards)
    // ══════════════════════════════════════════════════════

    /**
     * Transfers a patient from one bed to another (same or different ward).
     * 
     * Steps:
     *   1. Validate source bed is occupied
     *   2. Validate target bed is free
     *   3. Move patient: discharge from source, admit to target
     */
    public boolean transferPatient(String fromWard, String fromBed,
                                   String toWard, String toBed) {
        Ward srcWard = getWardOrWarn(fromWard);
        Ward dstWard = getWardOrWarn(toWard);
        if (srcWard == null || dstWard == null) return false;

        Bed srcBed = srcWard.findBed(fromBed);
        Bed dstBed = dstWard.findBed(toBed);

        if (srcBed == null) {
            System.out.println("  ✗ Source bed '" + fromBed + "' not found.");
            return false;
        }
        if (dstBed == null) {
            System.out.println("  ✗ Destination bed '" + toBed + "' not found.");
            return false;
        }
        if (srcBed.getStatus() != BedStatus.OCCUPIED) {
            System.out.println("  ✗ Source bed is not occupied.");
            return false;
        }
        if (!dstBed.isAvailable()) {
            System.out.println("  ✗ Destination bed is not free — it is " + dstBed.getStatus() + ".");
            return false;
        }

        Patient patient = srcBed.getPatient();
        srcBed.discharge();
        dstBed.admit(patient);

        log(Action.TRANSFER, fromWard, fromBed, patient.getName(),
                patient.toShortString() + " transferred from " + fromBed + " (" + fromWard
                        + ") to " + toBed + " (" + toWard + ")");
        System.out.println("  ✓ Patient '" + patient.getName() + "' transferred from "
                + fromBed + " → " + toBed + ".");
        return true;
    }

    // ══════════════════════════════════════════════════════
    //  SEARCH  (Find patients across all wards)
    // ══════════════════════════════════════════════════════

    /**
     * Searches for patients matching a query (name or ID, partial match).
     * Returns a Map of "wardName → List of matching Beds".
     * Demonstrates Map + List + Stream usage.
     */
    public Map<String, List<Bed>> searchPatients(String query) {
        Map<String, List<Bed>> results = new LinkedHashMap<>();
        for (Map.Entry<String, Ward> entry : wards.entrySet()) {
            List<Bed> matches = entry.getValue().searchPatients(query);
            if (!matches.isEmpty()) {
                results.put(entry.getKey(), matches);
            }
        }
        return results;
    }

    /**
     * Gets all currently admitted patients across all wards.
     * Returns a Map of "wardName → List of Beds with patients".
     */
    public Map<String, List<Bed>> getAllPatients() {
        Map<String, List<Bed>> result = new LinkedHashMap<>();
        for (Map.Entry<String, Ward> entry : wards.entrySet()) {
            List<Bed> occupied = entry.getValue().getBedsByStatus(BedStatus.OCCUPIED);
            List<Bed> reserved = entry.getValue().getBedsByStatus(BedStatus.RESERVED);
            List<Bed> all = new ArrayList<>(occupied);
            all.addAll(reserved);
            if (!all.isEmpty()) {
                result.put(entry.getKey(), all);
            }
        }
        return result;
    }

    // ══════════════════════════════════════════════════════
    //  QUERY / REPORTING
    // ══════════════════════════════════════════════════════

    /** Finds and displays available beds in a ward. */
    public List<Bed> findAvailableBeds(String wardName) {
        Ward ward = getWardOrWarn(wardName);
        if (ward == null) return Collections.emptyList();

        List<Bed> freeBeds = ward.getAvailableBeds();
        if (freeBeds.isEmpty()) {
            System.out.println("  No free beds in ward '" + wardName + "'.");
        } else {
            System.out.println("  Available beds in ward '" + wardName + "':");
            for (Bed b : freeBeds) {
                System.out.println("    • " + b.getBedId());
            }
        }
        return freeBeds;
    }

    /** Displays detailed status of all beds in a ward. */
    public void displayWardDetails(String wardName) {
        Ward ward = getWardOrWarn(wardName);
        if (ward == null) return;

        System.out.println("\n  ┌─────────────────────────────────────────────────────┐");
        System.out.println("  │  Ward: " + String.format("%-44s", wardName + " [" + ward.getWardType() + "]") + "│");
        System.out.println("  ├─────────────────────────────────────────────────────┤");
        System.out.printf("  │  Total: %-4d  Free: %-4d  Reserved: %-4d  Occ: %-4d│%n",
                ward.getTotalBeds(), ward.getFreeCount(), ward.getReservedCount(), ward.getOccupiedCount());
        System.out.printf("  │  Occupancy Rate: %-34.1f%%│%n", ward.getOccupancyRate());
        System.out.println("  ├─────────────────────────────────────────────────────┤");

        for (Bed bed : ward.getBeds().values()) {
            String statusSymbol = switch (bed.getStatus()) {
                case FREE     -> "🟢";
                case RESERVED -> "🟡";
                case OCCUPIED -> "🔴";
            };
            String line = String.format("  │  %s %-8s  %-10s  %-24s│",
                    statusSymbol, bed.getBedId(), bed.getStatus(),
                    bed.getPatientName() != null ? bed.getPatientName() : "—");
            System.out.println(line);
        }
        System.out.println("  └─────────────────────────────────────────────────────┘");
    }

    /** Reports hospital-wide occupancy across all wards. */
    public void reportHospitalOccupancy() {
        if (wards.isEmpty()) {
            System.out.println("  No wards registered in the hospital.");
            return;
        }

        int totalBeds = 0, totalFree = 0, totalReserved = 0, totalOccupied = 0;

        System.out.println("\n  ╔═══════════════════════════════════════════════════════════════════════════╗");
        System.out.println("  ║               HOSPITAL-WIDE BED OCCUPANCY REPORT                        ║");
        System.out.println("  ╠═══════════════════════════════════════════════════════════════════════════╣");
        System.out.printf("  ║  %-14s  %6s  %6s  %9s  %9s  %10s  ║%n",
                "Ward", "Total", "Free", "Reserved", "Occupied", "Occupancy%");
        System.out.println("  ╠═══════════════════════════════════════════════════════════════════════════╣");

        for (Map.Entry<String, Ward> entry : wards.entrySet()) {
            Ward w = entry.getValue();
            totalBeds += w.getTotalBeds();
            totalFree += w.getFreeCount();
            totalReserved += w.getReservedCount();
            totalOccupied += w.getOccupiedCount();

            System.out.printf("  ║  %-14s  %6d  %6d  %9d  %9d  %9.1f%%  ║%n",
                    w.getWardName(), w.getTotalBeds(), w.getFreeCount(),
                    w.getReservedCount(), w.getOccupiedCount(), w.getOccupancyRate());
        }

        double overallRate = totalBeds == 0 ? 0.0 : (double) (totalOccupied + totalReserved) / totalBeds * 100.0;

        System.out.println("  ╠═══════════════════════════════════════════════════════════════════════════╣");
        System.out.printf("  ║  %-14s  %6d  %6d  %9d  %9d  %9.1f%%  ║%n",
                "TOTAL", totalBeds, totalFree, totalReserved, totalOccupied, overallRate);
        System.out.println("  ╚═══════════════════════════════════════════════════════════════════════════╝");
    }

    /** Lists all wards with a brief summary. */
    public void listWards() {
        if (wards.isEmpty()) {
            System.out.println("  No wards registered.");
            return;
        }
        System.out.println("\n  Registered Wards:");
        System.out.println("  " + "─".repeat(90));
        for (Ward w : wards.values()) {
            System.out.println("  " + w);
        }
        System.out.println("  " + "─".repeat(90));
    }

    // ══════════════════════════════════════════════════════
    //  STATISTICS
    // ══════════════════════════════════════════════════════

    /** Total beds across all wards. */
    public int getTotalBeds() {
        return wards.values().stream().mapToInt(Ward::getTotalBeds).sum();
    }

    /** Total free beds across all wards. */
    public int getTotalFree() {
        return wards.values().stream().mapToInt(Ward::getFreeCount).sum();
    }

    /** Total occupied beds across all wards. */
    public int getTotalOccupied() {
        return wards.values().stream().mapToInt(Ward::getOccupiedCount).sum();
    }

    /** Total reserved beds across all wards. */
    public int getTotalReserved() {
        return wards.values().stream().mapToInt(Ward::getReservedCount).sum();
    }

    /** Overall occupancy rate. */
    public double getOverallOccupancyRate() {
        int total = getTotalBeds();
        if (total == 0) return 0.0;
        return (double)(getTotalOccupied() + getTotalReserved()) / total * 100.0;
    }

    /** Returns the most occupied ward. */
    public Ward getMostOccupiedWard() {
        return wards.values().stream()
                .max(Comparator.comparingDouble(Ward::getOccupancyRate))
                .orElse(null);
    }

    /** Returns the least occupied ward. */
    public Ward getLeastOccupiedWard() {
        return wards.values().stream()
                .min(Comparator.comparingDouble(Ward::getOccupancyRate))
                .orElse(null);
    }

    // ══════════════════════════════════════════════════════
    //  ACTIVITY LOG
    // ══════════════════════════════════════════════════════

    /** Returns the full activity log (unmodifiable). */
    public List<ActivityLogEntry> getActivityLog() {
        return Collections.unmodifiableList(activityLog);
    }

    /** Returns the last N log entries. */
    public List<ActivityLogEntry> getRecentActivity(int count) {
        int start = Math.max(0, activityLog.size() - count);
        return activityLog.subList(start, activityLog.size());
    }

    /** Returns log entries filtered by action type. */
    public List<ActivityLogEntry> getLogByAction(ActivityLogEntry.Action action) {
        return activityLog.stream()
                .filter(e -> e.getAction() == action)
                .collect(Collectors.toList());
    }

    private void log(Action action, String ward, String bed, String patient, String details) {
        activityLog.add(new ActivityLogEntry(action, ward, bed, patient, details));
    }

    // ══════════════════════════════════════════════════════
    //  ACCESSORS
    // ══════════════════════════════════════════════════════

    public Set<String> getWardNames() {
        return Collections.unmodifiableSet(wards.keySet());
    }

    public Ward getWard(String wardName) {
        return wards.get(wardName);
    }

    public int getWardCount() {
        return wards.size();
    }

    // ── Helper ───────────────────────────────────────────

    private Ward getWardOrWarn(String wardName) {
        Ward ward = wards.get(wardName);
        if (ward == null) {
            System.out.println("  ✗ Ward '" + wardName + "' not found.");
        }
        return ward;
    }
}
