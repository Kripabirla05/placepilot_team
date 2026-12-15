package model;

import java.util.Set;

/** A student's application to exactly one job or internship. */
public class Application implements Displayable {

    public static final String STATUS_APPLIED = "Applied";
    public static final String STATUS_SHORTLISTED = "Shortlisted";
    public static final String STATUS_SELECTED = "Selected";
    public static final String STATUS_REJECTED = "Rejected";
    private static final Set<String> VALID_STATUSES = Set.of(
            STATUS_APPLIED, STATUS_SHORTLISTED, STATUS_SELECTED, STATUS_REJECTED);

    private int id;
    private int studentId;
    private int jobId;
    private int internshipId;
    private String status;
    private String appliedDate;
    private String studentName;
    private String role;
    private String companyName;

    public Application(int id, int studentId, int jobId, int internshipId, String status, String appliedDate) {
        setId(id);
        setStudentId(studentId);
        setOpportunityIds(jobId, internshipId);
        setStatus(status);
        setAppliedDate(appliedDate);
    }

    public static String normalizeStatus(String value) {
        if (value == null) {
            throw new IllegalArgumentException("Application status is required.");
        }
        String candidate = value.trim();
        for (String valid : VALID_STATUSES) {
            if (valid.equalsIgnoreCase(candidate)) {
                return valid;
            }
        }
        throw new IllegalArgumentException("Status must be Applied, Shortlisted, Selected, or Rejected.");
    }

    public boolean canTransitionTo(String nextStatus) {
        String next = normalizeStatus(nextStatus);
        if (STATUS_APPLIED.equals(status)) {
            return STATUS_SHORTLISTED.equals(next) || STATUS_SELECTED.equals(next) || STATUS_REJECTED.equals(next);
        }
        return STATUS_SHORTLISTED.equals(status)
                && (STATUS_SELECTED.equals(next) || STATUS_REJECTED.equals(next));
    }

    public int getId() { return id; }
    public void setId(int id) {
        if (id < 0) throw new IllegalArgumentException("Application ID cannot be negative.");
        this.id = id;
    }

    public int getStudentId() { return studentId; }
    public void setStudentId(int studentId) {
        if (studentId <= 0) throw new IllegalArgumentException("Student ID must be positive.");
        this.studentId = studentId;
    }

    public int getJobId() { return jobId; }
    public int getInternshipId() { return internshipId; }

    public void setOpportunityIds(int jobId, int internshipId) {
        if ((jobId > 0) == (internshipId > 0)) {
            throw new IllegalArgumentException("An application must reference exactly one job or internship.");
        }
        this.jobId = jobId;
        this.internshipId = internshipId;
    }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = normalizeStatus(status); }

    public String getAppliedDate() { return appliedDate; }
    public void setAppliedDate(String appliedDate) {
        if (appliedDate == null || appliedDate.trim().isEmpty()) {
            throw new IllegalArgumentException("Application date is required.");
        }
        this.appliedDate = appliedDate.trim();
    }

    public String getStudentName() { return studentName; }
    public String getRole() { return role; }
    public String getCompanyName() { return companyName; }
    public void setStudentName(String studentName) { this.studentName = studentName; }
    public void setRole(String role) { this.role = role; }
    public void setCompanyName(String companyName) { this.companyName = companyName; }

    public boolean isForJob() { return jobId > 0; }
    public boolean isSelected() { return STATUS_SELECTED.equals(status); }
    public int jobIdOrZero() { return jobId; }
    public int internshipIdOrZero() { return internshipId; }

    @Override
    public void display() {
        String type = isForJob() ? "Job" : "Internship";
        System.out.printf("App #%d | %-10s | %-15s | %-22s | %-11s | %s%n",
                id, type, companyName, role, status, appliedDate);
    }
}
