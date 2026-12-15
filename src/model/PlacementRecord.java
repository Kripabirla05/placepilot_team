package model;

public class PlacementRecord implements Displayable {

    private int id;
    private int studentId;
    private int jobId;
    private int internshipId;
    private double packageLpa;
    private String ppoStatus;
    private String studentName;
    private String role;
    private String companyName;

    public PlacementRecord(int id, int studentId, int jobId, int internshipId,
                           double packageLpa, String ppoStatus) {
        this.id = id;
        this.studentId = studentId;
        this.jobId = jobId;
        this.internshipId = internshipId;
        this.packageLpa = packageLpa;
        this.ppoStatus = ppoStatus;
    }

    public int getId() { return id; }
    public int getStudentId() { return studentId; }
    public int getJobId() { return jobId; }
    public int getInternshipId() { return internshipId; }
    public double getPackageLpa() { return packageLpa; }
    public String getPpoStatus() { return ppoStatus; }
    public String getStudentName() { return studentName; }
    public String getRole() { return role; }
    public String getCompanyName() { return companyName; }

    public void setStudentName(String studentName) { this.studentName = studentName; }
    public void setRole(String role) { this.role = role; }
    public void setCompanyName(String companyName) { this.companyName = companyName; }

    public boolean isInternship() { return internshipId > 0; }

    @Override
    public void display() {
        String type = isInternship() ? "Internship" : "Job";
        System.out.printf("Record #%d | %-12s | %-12s | %-20s | %s | PPO: %s%n",
                id, studentName, companyName, role, type, ppoStatus);
    }
}
