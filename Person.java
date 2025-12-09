public class Person {
    protected String id;
    protected String name;
    protected String role; // "student", "staff", "visitor"
    protected String department; // may be null for visitors
    protected String entryTime; // "HH:MM"

    public Person(String id, String name, String role, String department, String entryTime) {
        this.id = id;
        this.name = name;
        this.role = role == null ? "visitor" : role.toLowerCase();
        this.department = department;
        this.entryTime = entryTime;
    }

    // Basic ID validation using ValidationUtils
    public boolean validateID() {
        if (role.equals("student")) return ValidationUtils.isValidStudentID(id);
        if (role.equals("staff")) return ValidationUtils.isValidStaffID(id);
        // visitors: allow alphanumeric but no repeated invalid patterns (simple check)
        return id != null && id.matches("[A-Za-z0-9\\-]+");
    }

    public void displayInfo() {
        System.out.println("ID: " + id + ", Name: " + name + ", Role: " + role +
                (department != null ? ", Dept: " + department : "") + ", Entry: " + entryTime);
    }
}
