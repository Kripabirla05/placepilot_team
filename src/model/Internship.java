package model;

public class Internship extends Opportunity {

    private boolean paid;
    private double stipend;
    private int durationMonths;

    public Internship() { }

    public Internship(int id, int companyId, String role, double minCgpa,
                      String requiredSkills, boolean paid, double stipend, int durationMonths) {
        super(id, companyId, role);
        setMinCgpa(minCgpa);
        setRequiredSkills(requiredSkills);
        setPaid(paid);
        setStipend(stipend);
        setDurationMonths(durationMonths);
    }

    public Internship(int id, int companyId, String companyName, String role, String requiredSkills,
                      double minCgpa, boolean paid, double stipend, int durationMonths) {
        this(id, companyId, role, minCgpa, requiredSkills, paid, stipend, durationMonths);
        setCompanyName(companyName);
    }

    public boolean isPaid() { return paid; }
    public void setPaid(boolean paid) { this.paid = paid; }

    public double getStipend() { return stipend; }
    public void setStipend(double stipend) {
        if (!Double.isFinite(stipend) || stipend < 0) throw new IllegalArgumentException("stipend must be non-negative");
        this.stipend = stipend;
    }

    public int getDurationMonths() { return durationMonths; }
    public void setDurationMonths(int durationMonths) {
        if (durationMonths <= 0) throw new IllegalArgumentException("durationMonths must be positive");
        this.durationMonths = durationMonths;
    }

    @Override
    public String getType() { return "Internship"; }

    @Override
    public int getMaxBacklogs() { return 2; }

    @Override
    public void display() {
        String pay = isPaid() ? "Paid Rs." + (int) getStipend() + "/month" : "Unpaid";
        System.out.printf("[%d] %s - %s | %s | %d months | Min CGPA %.1f | Skills: %s%n",
                getId(), getCompanyName(), getRole(), pay, getDurationMonths(), getMinCgpa(), getRequiredSkills());
    }

    @Override
    public String toString() {
        return getId() + "," + getCompanyName() + "," + getRole() + ","
                + (isPaid() ? "Paid" : "Unpaid") + "," + getStipend() + "," + getDurationMonths();
    }
}
