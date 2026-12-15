package model;

public class Job extends Opportunity implements Comparable<Job> {

    private String location;
    private double lpa;
    private String jobType;
    private int probationMonths;

    public Job(int id, int companyId, String companyName, String role, String requiredSkills,
               double minCgpa, String location, double lpa, String jobType, int probationMonths) {
        super(id, companyId, companyName, role, requiredSkills, minCgpa);
        this.location = location;
        this.lpa = lpa;
        this.jobType = jobType;
        this.probationMonths = probationMonths;
    }

    public String getLocation() { return location; }
    public double getLpa() { return lpa; }
    public String getJobType() { return jobType; }
    public int getProbationMonths() { return probationMonths; }

    public void setLocation(String location) { this.location = location; }
    public void setLpa(double lpa) { this.lpa = lpa; }

    @Override
    public String getType() { return "Job"; }

    @Override
    public int getMaxBacklogs() { return 0; }

    @Override
    public void display() {
        System.out.printf("[%d] %s - %s | %s | %.1f LPA | Min CGPA %.1f | Skills: %s%n",
                id, companyName, role, location, lpa, minCgpa, requiredSkills);
    }

    @Override
    public int compareTo(Job other) {
        return Double.compare(other.lpa, this.lpa);
    }

    @Override
    public String toString() {
        return id + "," + companyName + "," + role + "," + location + "," + lpa + "," + minCgpa + ","
                + requiredSkills.replace(",", ";") + "," + jobType;
    }
}
