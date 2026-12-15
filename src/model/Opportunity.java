package model;

public abstract class Opportunity implements Displayable {

    private int id;
    private int companyId;
    private String companyName = "";
    private String role;
    private String requiredSkills = "";
    private double minCgpa;
    private boolean companyVerified;
    private String eligibleBranches = "All";

    protected Opportunity() { }

    protected Opportunity(int id, int companyId, String role) {
        setId(id);
        setCompanyId(companyId);
        setRole(role);
    }

    public Opportunity(int id, int companyId, String companyName, String role,
                       String requiredSkills, double minCgpa) {
        this(id, companyId, role);
        setCompanyName(companyName);
        setRequiredSkills(requiredSkills);
        setMinCgpa(minCgpa);
    }

    public int getId() { return id; }
    public void setId(int id) {
        if (id < 0) throw new IllegalArgumentException("id cannot be negative");
        this.id = id;
    }

    public int getCompanyId() { return companyId; }
    public void setCompanyId(int companyId) {
        if (companyId < 0) throw new IllegalArgumentException("companyId cannot be negative");
        this.companyId = companyId;
    }

    public String getCompanyName() { return companyName; }
    public void setCompanyName(String companyName) {
        this.companyName = companyName == null ? "" : companyName.trim();
    }

    public String getRole() { return role; }
    public void setRole(String role) {
        if (role == null || role.trim().isEmpty()) throw new IllegalArgumentException("role is required");
        this.role = role.trim();
    }

    public String getRequiredSkills() { return requiredSkills; }
    public void setRequiredSkills(String requiredSkills) {
        this.requiredSkills = requiredSkills == null ? "" : requiredSkills.trim();
    }

    public double getMinCgpa() { return minCgpa; }
    public void setMinCgpa(double minCgpa) {
        if (!Double.isFinite(minCgpa) || minCgpa < 0 || minCgpa > 10) {
            throw new IllegalArgumentException("minCgpa must be between 0 and 10");
        }
        this.minCgpa = minCgpa;
    }

    public boolean isCompanyVerified() { return companyVerified; }
    public void setCompanyVerified(boolean companyVerified) { this.companyVerified = companyVerified; }

    public String getEligibleBranches() { return eligibleBranches; }
    public void setEligibleBranches(String eligibleBranches) {
        this.eligibleBranches = eligibleBranches == null || eligibleBranches.trim().isEmpty()
                ? "All" : eligibleBranches.trim();
    }

    public boolean allowsBranch(String branch) {
        if (branch == null || branch.trim().isEmpty()) return false;
        for (String allowed : eligibleBranches.split(",")) {
            if (allowed.trim().equalsIgnoreCase("All") || allowed.trim().equalsIgnoreCase(branch.trim())) {
                return true;
            }
        }
        return false;
    }

    public abstract String getType();
    public abstract int getMaxBacklogs();
}
