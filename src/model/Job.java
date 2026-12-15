package model;

public class Job extends Opportunity implements Comparable<Job> {
    private String location;
    private double lpa;
    private double minCgpa;
    private String requiredSkills;
    private String jobType;
    private int probationMonths;

    public Job() { }

    public Job(int id, int companyId, String role, String location, double lpa,
               double minCgpa, String requiredSkills, String jobType, int probationMonths) {
        super(id, companyId, role);
        setLocation(location);
        setLpa(lpa);
        setMinCgpa(minCgpa);
        setRequiredSkills(requiredSkills);
        setJobType(jobType);
        setProbationMonths(probationMonths);
    }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = required(location, "location"); }
    public double getLpa() { return lpa; }
    public void setLpa(double lpa) {
        if (!Double.isFinite(lpa) || lpa < 0) throw new IllegalArgumentException("lpa must be non-negative");
        this.lpa = lpa;
    }
    public double getMinCgpa() { return minCgpa; }
    public void setMinCgpa(double minCgpa) {
        if (!Double.isFinite(minCgpa) || minCgpa < 0 || minCgpa > 10) throw new IllegalArgumentException("minCgpa must be between 0 and 10");
        this.minCgpa = minCgpa;
    }
    public String getRequiredSkills() { return requiredSkills; }
    public void setRequiredSkills(String requiredSkills) { this.requiredSkills = requiredSkills == null ? "" : requiredSkills.trim(); }
    public String getJobType() { return jobType; }
    public void setJobType(String jobType) { this.jobType = required(jobType, "jobType"); }
    public int getProbationMonths() { return probationMonths; }
    public void setProbationMonths(int probationMonths) {
        if (probationMonths < 0) throw new IllegalArgumentException("probationMonths cannot be negative");
        this.probationMonths = probationMonths;
    }
    private static String required(String value, String field) {
        if (value == null || value.trim().isEmpty()) throw new IllegalArgumentException(field + " is required");
        return value.trim();
    }

    public Job(int id, int companyId, String companyName, String role, String requiredSkills,
               double minCgpa, String location, double lpa, String jobType, int probationMonths) {
        this(id, companyId, role, location, lpa, minCgpa, requiredSkills, jobType, probationMonths);
        setCompanyName(companyName);
    }

    @Override
    public String getType() { return "Job"; }

    @Override
    public int getMaxBacklogs() { return 0; }

    @Override
    public void display() {
        System.out.printf("[%d] %s - %s | %s | %.1f LPA | Min CGPA %.1f | Skills: %s%n", getId(),
                getCompanyName(), getRole(), getLocation(), getLpa(), getMinCgpa(), getRequiredSkills());
    }

    // Keep Phase 3 sorting behavior: higher LPA jobs come first.
    @Override
    public int compareTo(Job other) {
        return Double.compare(other.getLpa(), getLpa());
    }

    // Keep the CSV-style text format used by earlier project code.
    @Override
    public String toString() {
        String skills = getRequiredSkills() == null ? "" : getRequiredSkills().replace(",", ";");
        return getId() + "," + getCompanyName() + "," + getRole() + "," + getLocation() + ","
                + getLpa() + "," + getMinCgpa() + "," + skills + "," + getJobType();
    }
}
