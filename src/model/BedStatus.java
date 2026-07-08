package model;

/**
 * Enum representing the possible states of a hospital bed.
 * 
 * FREE     — bed is available for admission or reservation
 * RESERVED — bed is reserved (held for an incoming patient) but not yet occupied
 * OCCUPIED — bed is currently occupied by a patient
 */
public enum BedStatus {
    FREE,
    RESERVED,
    OCCUPIED;

    @Override
    public String toString() {
        return switch (this) {
            case FREE     -> "Free";
            case RESERVED -> "Reserved";
            case OCCUPIED -> "Occupied";
        };
    }
}
