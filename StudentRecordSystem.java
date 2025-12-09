import java.util.*;

public class StudentRecordSystem {
    private Student[] students;
    private int studentCount;
    private final int CAPACITY = 300;

    public StudentRecordSystem() {
        students = new Student[CAPACITY];
        studentCount = 0;
    }

    public boolean addStudent(Student s) {
        if (studentCount >= CAPACITY) {
            System.out.println("Student storage full!");
            return false;
        }
        // simple duplicate ID check
        for (int i = 0; i < studentCount; i++)
            if (students[i].id.equals(s.id)) {
                System.out.println("Student with this ID already exists.");
                return false;
            }
        students[studentCount++] = s;
        System.out.println("Student added: " + s.name);
        return true;
    }

    public Student findByID(String id) {
        for (int i = 0; i < studentCount; i++)
            if (students[i].id.equals(id)) return students[i];
        return null;
    }

    public void viewAllStudents() {
        if (studentCount == 0) {
            System.out.println("No students added yet.");
            return;
        }
        for (int i = 0; i < studentCount; i++) students[i].displayInfo();
    }

    // Department-wise counts
    public void departmentSummary() {
        if (studentCount == 0) {
            System.out.println("No students.");
            return;
        }
        HashMap<String, Integer> map = new HashMap<>();
        for (int i = 0; i < studentCount; i++) {
            String d = students[i].department == null ? "Unknown" : students[i].department.trim().toUpperCase();
            map.put(d, map.getOrDefault(d, 0) + 1);
        }
        for (String d : map.keySet()) System.out.println(d + ": " + map.get(d));
    }

    // Top 3 students by CGPA across all departments OR per department if dept != null
    public void top3ByDepartment(String department) {
        if (studentCount == 0) {
            System.out.println("No students.");
            return;
        }
        ArrayList<Student> list = new ArrayList<>();
        for (int i = 0; i < studentCount; i++) {
            if (department == null || ValidationUtils.equalsDept(students[i].department, department))
                list.add(students[i]);
        }
        if (list.size() == 0) {
            System.out.println("No students in department: " + department);
            return;
        }
        // sort descending by cgpa
        Collections.sort(list, new Comparator<Student>() {
            public int compare(Student a, Student b) {
                return Double.compare(b.cgpa, a.cgpa);
            }
        });

        int limit = Math.min(3, list.size());
        System.out.println("Top " + limit + (department == null ? " students overall:" : " in " + department + ":"));
        for (int i = 0; i < limit; i++) list.get(i).displayInfo();
    }

    public Student[] getAllStudents() {
        return Arrays.copyOf(students, studentCount);
    }

    public int getStudentCount() {
        return studentCount;
    }
}
