public class Student extends Person {
    public int semester;
    public double[] marks;        // 3-5 subjects allowed
    public double cgpa;           // computed
    public int[] attendance;      // 30 days, 1 = present, 0 = absent
    public int lateCount;         // late entries counter

    public Student(String id, String name, String department, int semester, double[] marks) {
        super(id, name, "student", department, null);
        this.semester = semester;
        this.marks = marks == null ? new double[0] : marks;
        this.attendance = new int[30];
        this.lateCount = 0;
        calculateCGPA();
    }

    // When student enters campus, we set entry time and update attendance for a day index (0-29)
    public void markEntry(String entryTime, int dayIndex) {
        if (ValidationUtils.isValidTimeFormat(entryTime)) {
            this.entryTime = entryTime;
            if (dayIndex >= 0 && dayIndex < attendance.length) attendance[dayIndex] = 1;
            // Late check: students late after 09:30
            int minutes = ValidationUtils.timeToMinutes(entryTime);
            if (minutes > ValidationUtils.timeToMinutes("09:30")) lateCount++;
        }
    }

    public void calculateCGPA() {
        if (marks == null || marks.length == 0) {
            cgpa = 0.0;
            return;
        }
        double sum = 0;
        for (double m : marks) sum += m;
        double avg = sum / marks.length; // assume marks out of 100
        cgpa = avg / 25.0; // normalize to 4.0 scale (100 -> 4.0). You can adjust this formula if needed.
    }

    // Example grade using if-else (based on average)
    public String getGrade() {
        if (marks == null || marks.length == 0) return "N/A";
        double sum = 0;
        for (double m : marks) sum += m;
        double avg = sum / marks.length;

        if (avg >= 85) return "A+";
        if (avg >= 75) return "A";
        if (avg >= 65) return "B";
        if (avg >= 55) return "C";
        if (avg >= 45) return "D";
        return "F";
    }

    @Override
    public void displayInfo() {
        super.displayInfo();
        System.out.printf("Semester: %d, CGPA: %.2f, Grade: %s, LateCount: %d%n", semester, cgpa, getGrade(), lateCount);
    }
}
