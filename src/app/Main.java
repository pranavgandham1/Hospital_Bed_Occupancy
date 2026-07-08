package app;

import model.Patient;
import tracker.HospitalBedTracker;
import model.Bed;
import model.ActivityLogEntry;

import java.util.*;

/**
 * Interactive console application for the Hospital Bed Occupancy Tracker.
 * 
 * Enhanced with:
 *   - Patient details (age, gender, diagnosis)
 *   - Patient search
 *   - Patient transfer
 *   - Activity log view
 *   - GUI launcher
 */
public class Main {

    private static final Scanner scanner = new Scanner(System.in);
    private static final HospitalBedTracker tracker = new HospitalBedTracker();

    public static void main(String[] args) {
        System.out.println("╔══════════════════════════════════════════════════╗");
        System.out.println("║     HOSPITAL BED OCCUPANCY TRACKER (PS-78)      ║");
        System.out.println("║     Collections Framework: Map, List, Set       ║");
        System.out.println("╚══════════════════════════════════════════════════╝");

        boolean running = true;
        while (running) {
            printMenu();
            int choice = readInt("Enter choice: ");
            System.out.println();

            switch (choice) {
                case 1  -> addWard();
                case 2  -> admitPatient();
                case 3  -> admitPatientAuto();
                case 4  -> reserveBed();
                case 5  -> dischargePatient();
                case 6  -> findAvailableBeds();
                case 7  -> viewWardDetails();
                case 8  -> tracker.reportHospitalOccupancy();
                case 9  -> tracker.listWards();
                case 10 -> searchPatient();
                case 11 -> transferPatient();
                case 12 -> viewActivityLog();
                case 13 -> runDemoScenario();
                case 14 -> launchGUI();
                case 0  -> {
                    running = false;
                    System.out.println("  Exiting. Goodbye!");
                }
                default -> System.out.println("  Invalid choice. Please try again.");
            }
            System.out.println();
        }
        scanner.close();
    }

    private static void printMenu() {
        System.out.println("┌────────────────── MENU ──────────────────┐");
        System.out.println("│  1. Add Ward                             │");
        System.out.println("│  2. Admit Patient (specific bed)         │");
        System.out.println("│  3. Admit Patient (auto-assign)          │");
        System.out.println("│  4. Reserve Bed                          │");
        System.out.println("│  5. Discharge Patient                    │");
        System.out.println("│  6. Find Available Beds in Ward          │");
        System.out.println("│  7. View Ward Details                    │");
        System.out.println("│  8. Hospital-Wide Occupancy Report       │");
        System.out.println("│  9. List All Wards                       │");
        System.out.println("│ 10. Search Patient                       │");
        System.out.println("│ 11. Transfer Patient                     │");
        System.out.println("│ 12. View Activity Log                    │");
        System.out.println("│ 13. Run Demo Scenario                    │");
        System.out.println("│ 14. Launch GUI                           │");
        System.out.println("│  0. Exit                                 │");
        System.out.println("└──────────────────────────────────────────┘");
    }

    // ── Menu Handlers ────────────────────────────────────

    private static void addWard() {
        String name = readString("Ward name: ");
        String type = readString("Ward type (General/ICU/Emergency/Pediatrics/Maternity): ");
        int beds = readInt("Number of beds: ");
        tracker.addWard(name, type.isEmpty() ? "General" : type, beds);
    }

    private static void admitPatient() {
        String ward = readString("Ward name: ");
        String bedId = readString("Bed ID (e.g., ICU-1): ");
        String name = readString("Patient name: ");
        int age = readInt("Age: ");
        String gender = readString("Gender (Male/Female/Other): ");
        String diagnosis = readString("Diagnosis: ");
        Patient patient = new Patient(name, age, gender, "", diagnosis);
        tracker.admitPatient(ward, bedId, patient);
    }

    private static void admitPatientAuto() {
        String ward = readString("Ward name: ");
        String name = readString("Patient name: ");
        int age = readInt("Age: ");
        String gender = readString("Gender (Male/Female/Other): ");
        String diagnosis = readString("Diagnosis: ");
        Patient patient = new Patient(name, age, gender, "", diagnosis);
        tracker.admitPatientAuto(ward, patient);
    }

    private static void reserveBed() {
        String ward = readString("Ward name: ");
        String bedId = readString("Bed ID (e.g., ICU-1): ");
        String patient = readString("Patient name: ");
        tracker.reserveBed(ward, bedId, patient);
    }

    private static void dischargePatient() {
        String ward = readString("Ward name: ");
        String bedId = readString("Bed ID (e.g., ICU-1): ");
        tracker.dischargePatient(ward, bedId);
    }

    private static void findAvailableBeds() {
        String ward = readString("Ward name: ");
        tracker.findAvailableBeds(ward);
    }

    private static void viewWardDetails() {
        String ward = readString("Ward name: ");
        tracker.displayWardDetails(ward);
    }

    private static void searchPatient() {
        String query = readString("Search (patient name or ID): ");
        Map<String, List<Bed>> results = tracker.searchPatients(query);
        if (results.isEmpty()) {
            System.out.println("  No patients found matching '" + query + "'.");
        } else {
            System.out.println("\n  Search Results:");
            for (Map.Entry<String, List<Bed>> entry : results.entrySet()) {
                System.out.println("  ▶ Ward: " + entry.getKey());
                for (Bed bed : entry.getValue()) {
                    System.out.println("     Bed " + bed.getBedId() + " — " + bed.getPatient());
                }
            }
        }
    }

    private static void transferPatient() {
        String fromWard = readString("From ward: ");
        String fromBed  = readString("From bed ID: ");
        String toWard   = readString("To ward: ");
        String toBed    = readString("To bed ID: ");
        tracker.transferPatient(fromWard, fromBed, toWard, toBed);
    }

    private static void viewActivityLog() {
        List<ActivityLogEntry> log = tracker.getRecentActivity(20);
        if (log.isEmpty()) {
            System.out.println("  No activity recorded yet.");
        } else {
            System.out.println("\n  Recent Activity (last " + log.size() + " events):");
            System.out.println("  " + "─".repeat(80));
            for (ActivityLogEntry entry : log) {
                System.out.println("  " + entry);
            }
            System.out.println("  " + "─".repeat(80));
        }
    }

    private static void launchGUI() {
        System.out.println("  Launching GUI...");
        SwingThread thread = new SwingThread();
        thread.start();
    }

    // ── Demo Scenario ────────────────────────────────────

    private static void runDemoScenario() {
        System.out.println("  ═══════════════════════════════════════════════════");
        System.out.println("  Running Demo Scenario...");
        System.out.println("  ═══════════════════════════════════════════════════\n");

        System.out.println("  ── Step 1: Adding Wards ──");
        tracker.addWard("ICU", "ICU", 5);
        tracker.addWard("General", "General", 10);
        tracker.addWard("Pediatrics", "Pediatrics", 6);
        tracker.addWard("Maternity", "Maternity", 4);
        System.out.println();

        System.out.println("  ── Step 2: Admitting Patients (with details) ──");
        tracker.admitPatient("ICU", "ICU-1", new Patient("Rahul Sharma", 45, "Male", "9876543210", "Cardiac Arrest"));
        tracker.admitPatient("ICU", "ICU-2", new Patient("Priya Patel", 38, "Female", "9876543211", "Respiratory Failure"));
        tracker.admitPatient("ICU", "ICU-3", new Patient("Amit Singh", 62, "Male", "9876543212", "Post-Surgery"));
        tracker.admitPatient("General", "General-1", new Patient("Sunita Verma", 29, "Female", "", "Dengue Fever"));
        tracker.admitPatient("General", "General-4", new Patient("Rajesh Kumar", 55, "Male", "", "Fracture"));
        tracker.admitPatientAuto("Pediatrics", new Patient("Baby Arjun", 2, "Male", "", "High Fever"));
        tracker.admitPatientAuto("Pediatrics", new Patient("Child Meera", 7, "Female", "", "Asthma"));
        tracker.admitPatient("Maternity", "Maternity-1", new Patient("Lakshmi Devi", 26, "Female", "", "Normal Delivery"));
        System.out.println();

        System.out.println("  ── Step 3: Reserving Beds ──");
        tracker.reserveBed("ICU", "ICU-4", "Vikram Rao");
        tracker.reserveBed("General", "General-7", "Neha Gupta");
        System.out.println();

        System.out.println("  ── Step 4: Searching for a Patient ──");
        Map<String, List<Bed>> results = tracker.searchPatients("Rahul");
        for (Map.Entry<String, List<Bed>> entry : results.entrySet()) {
            System.out.println("  Found in ward '" + entry.getKey() + "': " + entry.getValue().get(0));
        }
        System.out.println();

        System.out.println("  ── Step 5: Transferring Patient ──");
        tracker.transferPatient("General", "General-1", "General", "General-8");
        System.out.println();

        System.out.println("  ── Step 6: Discharging ──");
        tracker.dischargePatient("ICU", "ICU-2");
        System.out.println();

        System.out.println("  ── Step 7: Hospital-Wide Report ──");
        tracker.reportHospitalOccupancy();

        System.out.println("\n  ── Step 8: Activity Log ──");
        for (ActivityLogEntry entry : tracker.getRecentActivity(10)) {
            System.out.println("  " + entry);
        }

        System.out.println("\n  ═══════════════════════════════════════════════════");
        System.out.println("  Demo Complete!");
        System.out.println("  ═══════════════════════════════════════════════════");
    }

    // ── Input Helpers ────────────────────────────────────

    private static String readString(String prompt) {
        System.out.print("  " + prompt);
        return scanner.nextLine().trim();
    }

    private static int readInt(String prompt) {
        System.out.print("  " + prompt);
        while (!scanner.hasNextInt()) {
            System.out.print("  Invalid input. " + prompt);
            scanner.next();
        }
        int value = scanner.nextInt();
        scanner.nextLine();
        return value;
    }

    /**
     * Thread to launch the GUI without blocking the console.
     */
    private static class SwingThread extends Thread {
        @Override
        public void run() {
            javax.swing.SwingUtilities.invokeLater(() -> {
                new ui.HospitalGUI().setVisible(true);
            });
        }
    }
}
