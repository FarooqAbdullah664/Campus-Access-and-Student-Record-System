import java.util.*;

public class CampusEntrySystem {
    private Person[] logs;
    private int logCount;
    private final int CAPACITY = 300;

    // track invalid attempts per ID or per session id input
    private HashMap<String, Integer> invalidAttempts;
    private HashSet<String> lockedIds;

    public CampusEntrySystem() {
        logs = new Person[CAPACITY];
        logCount = 0;
        invalidAttempts = new HashMap<>();
        lockedIds = new HashSet<>();
    }

    // Log a person object (student/staff/visitor)
    public boolean logEntry(Person p) {
        if (logCount >= CAPACITY) {
            System.out.println("Log is full!");
            return false;
        }
        // check locked
        if (lockedIds.contains(p.id)) {
            System.out.println("Entry temporarily locked for ID: " + p.id);
            return false;
        }
        // validate ID
        if (!p.validateID()) {
            int attempts = invalidAttempts.getOrDefault(p.id, 0) + 1;
            invalidAttempts.put(p.id, attempts);
            System.out.println("Invalid ID format. Attempt " + attempts + "/3");
            if (attempts >= 3) {
                lockedIds.add(p.id);
                System.out.println("Entry temporarily locked. Try again later.");
            }
            return false;
        }

        // valid -> reset attempts
        invalidAttempts.remove(p.id);

        logs[logCount++] = p;
        System.out.println("Logged: " + p.name + " (" + p.role + ")");
        return true;
    }

    public void displayAllLogs() {
        if (logCount == 0) {
            System.out.println("No logs yet.");
            return;
        }
        for (int i = 0; i < logCount; i++) logs[i].displayInfo();
    }

    // show only late entries (students and staff late rules)
    public void displayLateEntries() {
        boolean found = false;
        for (int i = 0; i < logCount; i++) {
            Person p = logs[i];
            if (ValidationUtils.isValidTimeFormat(p.entryTime)) {
                int minutes = ValidationUtils.timeToMinutes(p.entryTime);
                if (p.role.equals("student") && minutes > ValidationUtils.timeToMinutes("09:30")) {
                    System.out.println("Late Student: " + p.name + ", ID: " + p.id + ", Time: " + p.entryTime);
                    found = true;
                } else if (p.role.equals("staff") && minutes > ValidationUtils.timeToMinutes("08:45")) {
                    System.out.println("Late Staff: " + p.name + ", ID: " + p.id + ", Time: " + p.entryTime);
                    found = true;
                }
            }
        }
        if (!found) System.out.println("No late entries found.");
    }

    public Person[] getLogs() {
        return Arrays.copyOf(logs, logCount);
    }

    public int getLogCount() {
        return logCount;
    }
}
