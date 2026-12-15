package model;

public class Internship extends Opportunity {

    private boolean paid;
    private double stipend;
    private int durationMonths;

    public Internship(int id, int companyId, String companyName, String role, String requiredSkills,
                      double minCgpa, boolean paid, double stipend, int durationMonths) {
        super(id, companyId, companyName, role, requiredSkills, minCgpa);
        this.paid = paid;
        this.stipend = stipend;
        this.durationMonths = durationMonths;
    }

    public boolean isPaid() { return paid; }
    public double getStipend() { return stipend; }
    public int getDurationMonths() { return durationMonths; }

    @Override
    public String getType() { return "Internship"; }

    @Override
    public int getMaxBacklogs() { return 2; }

    @Override
    public void display() {
        String pay = paid ? "Paid Rs." + (int) stipend + "/month" : "Unpaid";
        System.out.printf("[%d] %s - %s | %s | %d months | Min CGPA %.1f | Skills: %s%n",
                id, companyName, role, pay, durationMonths, minCgpa, requiredSkills);
    }

    @Override
    public String toString() {
        return id + "," + companyName + "," + role + "," + (paid ? "Paid" : "Unpaid") + ","
                + stipend + "," + durationMonths;
    }
}
