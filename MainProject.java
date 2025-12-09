import java.util.*;

public class MainProject {
    static Scanner sc = new Scanner(System.in);
    static CampusEntrySystem campus = new CampusEntrySystem();
    static StudentRecordSystem srs = new StudentRecordSystem();

    public static void main(String[] args) {
        System.out.println("=== Multi-Module Campus Access & Student Record System ===");

        while (true) {
            showMenu();
            int c = -1;
            try {
                System.out.print("Choose: ");
                c = Integer.parseInt(sc.nextLine().trim());
            } catch (Exception e) {
                System.out.println("Invalid choice.");
                continue;
            }

            switch (c) {
                case 1: enterCampus(); break;
                case 2: addStudentInteractive(); break;
                case 3: srs.viewAllStudents(); break;
                case 4: campus.displayAllLogs(); break;
                case 5: campus.displayLateEntries(); break;
                case 6: srs.departmentSummary(); break;
                case 7: searchStudent(); break;
                case 8: top3Menu(); break;
                case 9: addStaffInteractive(); break;
                case 10:
                    System.out.println("Exiting...");
                    return;
                default:
                    System.out.println("Invalid option.");
            }
        }
    }

    static void showMenu() {
        System.out.println("\n====== MENU ======");
        System.out.println("1. Enter Campus");
        System.out.println("2. Add Student");
        System.out.println("3. View Students");
        System.out.println("4. View Campus Entry Log");
        System.out.println("5. View Late Entries");
        System.out.println("6. Dept Summary");
        System.out.println("7. Search Student by ID");
        System.out.println("8. View Top 3 Students by CGPA");
        System.out.println("9. Add Staff");
        System.out.println("10. Exit");
    }

    // Option 1
    static void enterCampus() {
        System.out.print("ID: ");
        String id = sc.nextLine().trim();
        System.out.print("Name: ");
        String name = sc.nextLine().trim();
        System.out.print("Role (student/staff/visitor): ");
        String role = sc.nextLine().trim().toLowerCase();
        String dept = null;
        if (role.equals("student") || role.equals("staff")) {
            System.out.print("Department: ");
            dept = sc.nextLine().trim();
        }
        System.out.print("Entry Time (HH:MM): ");
        String time = sc.nextLine().trim();

        // Basic validations
        if (ValidationUtils.isEmptyName(name) || ValidationUtils.nameHasDigits(name) || ValidationUtils.hasRepeatedChars(name)) {
            System.out.println("Invalid name. Empty, contains digits, or repeated characters detected.");
            // Log as invalid attempt under the ID
            campus.logEntry(new Person(id, name, role, dept, time)); // this will register invalid ID attempt if id invalid
            return;
        }

        if (!ValidationUtils.isValidTimeFormat(time)) {
            System.out.println("Invalid time format.");
            campus.logEntry(new Person(id, name, role, dept, time));
            return;
        }

        // Role-specific behavior
        if (role.equals("student")) {
            // If student exists in records, get that object and update entry & attendance
            Student st = srs.findByID(id);
            if (st != null) {
                // ask which day index to mark (0-29) - in simple prototype user provides day number
                System.out.print("Mark attendance for day (1-30): ");
                int day = 1;
                try { day = Integer.parseInt(sc.nextLine().trim()); } catch (Exception e) { day = 1; }
                int dayIndex = Math.max(0, Math.min(29, day - 1));
                st.markEntry(time, dayIndex);
                // log the student object (we create a new Student object for log copy to keep original student data consistent)
                Student logCopy = new Student(st.id, st.name, st.department, st.semester, st.marks);
                logCopy.entryTime = st.entryTime;
                logCopy.lateCount = st.lateCount;
                campus.logEntry(logCopy);
            } else {
                // not in records: create a Person attempt (this will check ID format & can be blocked)
                Person p = new Person(id, name, "student", dept, time);
                boolean ok = campus.logEntry(p);
                if (ok) System.out.println("Warning: Student not found in records. Add student via menu if needed.");
            }
        } else if (role.equals("staff")) {
            // For staff entry, ask shift (optional)
            System.out.print("Shift (e.g., morning/evening): ");
            String shift = sc.nextLine().trim();
            Staff stf = new Staff(id, name, dept, shift);
            // check time: visitors allowed only after 10:00; staff late after 08:45
            int minutes = ValidationUtils.timeToMinutes(time);
            if (minutes < ValidationUtils.timeToMinutes("00:00")) {
                System.out.println("Invalid time.");
                campus.logEntry(stf);
                return;
            }
            // log staff entry
            stf.entryTime = time;
            campus.logEntry(stf);
        } else if (role.equals("visitor")) {
            // visitors allowed only after 10:00
            int minutes = ValidationUtils.timeToMinutes(time);
            if (minutes < ValidationUtils.timeToMinutes("10:00")) {
                System.out.println("Visitors allowed only after 10:00. Access Denied.");
                // still record as a failed attempt for that id
                campus.logEntry(new Person(id, name, "visitor", dept, time));
                return;
            } else {
                Person visitor = new Person(id, name, "visitor", dept, time);
                campus.logEntry(visitor);
            }
        } else {
            System.out.println("Unknown role: Access Denied.");
            campus.logEntry(new Person(id, name, role, dept, time));
        }
    }

    // Option 2 - add student
    static void addStudentInteractive() {
        System.out.print("ID (format STxxxxxx): ");
        String id = sc.nextLine().trim();
        System.out.print("Name: ");
        String name = sc.nextLine().trim();
        if (ValidationUtils.isEmptyName(name) || ValidationUtils.nameHasDigits(name) || ValidationUtils.hasRepeatedChars(name)) {
            System.out.println("Invalid name. Aborting.");
            return;
        }
        if (!ValidationUtils.isValidStudentID(id)) {
            System.out.println("Invalid Student ID format.");
            return;
        }
        System.out.print("Department: ");
        String dept = sc.nextLine().trim();
        System.out.print("Semester (number): ");
        int sem = 1;
        try { sem = Integer.parseInt(sc.nextLine().trim()); } catch (Exception e) { sem = 1; }

        System.out.print("Number of subjects (3-5): ");
        int n = 3;
        try { n = Integer.parseInt(sc.nextLine().trim()); } catch (Exception e) { n = 3; }
        n = Math.max(3, Math.min(5, n));
        double[] marks = new double[n];
        for (int i = 0; i < n; i++) {
            System.out.print("Mark " + (i + 1) + " (0-100): ");
            try {
                marks[i] = Double.parseDouble(sc.nextLine().trim());
            } catch (Exception e) {
                marks[i] = 0;
            }
        }

        Student s = new Student(id, name, dept, sem, marks);
        srs.addStudent(s);
    }

    // Option 9 - add staff
    static void addStaffInteractive() {
        System.out.print("ID (format SFxxxxx): ");
        String id = sc.nextLine().trim();
        System.out.print("Name: ");
        String name = sc.nextLine().trim();
        if (ValidationUtils.isEmptyName(name) || ValidationUtils.nameHasDigits(name) || ValidationUtils.hasRepeatedChars(name)) {
            System.out.println("Invalid name. Aborting.");
            return;
        }
        if (!ValidationUtils.isValidStaffID(id)) {
            System.out.println("Invalid Staff ID format.");
            return;
        }
        System.out.print("Department: ");
        String dept = sc.nextLine().trim();
        System.out.print("Shift: ");
        String shift = sc.nextLine().trim();
        Staff st = new Staff(id, name, dept, shift);
        // We do not have a separate staff record array; staff can be logged when entering
        System.out.println("Staff added. Use Enter Campus to log staff entries.");
    }

    // Option 7
    static void searchStudent() {
        System.out.print("Enter ID: ");
        String id = sc.nextLine().trim();
        Student s = srs.findByID(id);
        if (s == null) System.out.println("Not Found");
        else s.displayInfo();
    }

    // Option 8
    static void top3Menu() {
        System.out.print("Top 3 for (enter dept name) or leave blank for overall: ");
        String dept = sc.nextLine().trim();
        if (dept.isEmpty()) dept = null;
        srs.top3ByDepartment(dept);
    }
}
