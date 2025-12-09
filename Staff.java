public class Staff extends Person {
    public String shift;

    public Staff(String id, String name, String department, String shift) {
        super(id, name, "staff", department, null);
        this.shift = shift;
    }

    @Override
    public void displayInfo() {
        super.displayInfo();
        System.out.println("Shift: " + shift);
    }
}
