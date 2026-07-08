package model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Represents a single event in the hospital's activity log.
 * 
 * Every admit, discharge, reserve, transfer, and ward-add is logged
 * with a timestamp, action type, and descriptive details.
 */
public class ActivityLogEntry {

    public enum Action {
        ADMIT("Admitted"),
        DISCHARGE("Discharged"),
        RESERVE("Reserved"),
        TRANSFER("Transferred"),
        CANCEL_RESERVE("Reservation Cancelled"),
        ADD_WARD("Ward Added"),
        REMOVE_WARD("Ward Removed");

        private final String label;

        Action(String label) { this.label = label; }

        public String getLabel() { return label; }
    }

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("HH:mm:ss");

    private final LocalDateTime timestamp;
    private final Action action;
    private final String wardName;
    private final String bedId;
    private final String patientName;
    private final String details;

    public ActivityLogEntry(Action action, String wardName, String bedId, String patientName, String details) {
        this.timestamp = LocalDateTime.now();
        this.action = action;
        this.wardName = wardName;
        this.bedId = bedId;
        this.patientName = patientName;
        this.details = details;
    }

    // ── Getters ──────────────────────────────────────────

    public LocalDateTime getTimestamp() { return timestamp; }
    public Action getAction()          { return action; }
    public String getWardName()        { return wardName; }
    public String getBedId()           { return bedId; }
    public String getPatientName()     { return patientName; }
    public String getDetails()         { return details; }

    public String getFormattedTime() {
        return timestamp.format(FMT);
    }

    @Override
    public String toString() {
        return String.format("[%s] %s — %s | Ward: %s, Bed: %s | %s",
                getFormattedTime(), action.getLabel(), patientName != null ? patientName : "—",
                wardName != null ? wardName : "—", bedId != null ? bedId : "—", details);
    }
}
