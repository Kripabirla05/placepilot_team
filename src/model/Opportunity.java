package model;

public abstract class Opportunity implements Displayable {
    private int id;
    private int companyId;
    private String role;

    protected Opportunity() { }

    protected Opportunity(int id, int companyId, String role) {
        setId(id);
        setCompanyId(companyId);
        setRole(role);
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
    public String getRole() { return role; }
    public void setRole(String role) {
        if (role == null || role.trim().isEmpty()) throw new IllegalArgumentException("role is required");
        this.role = role.trim();
    }

    private String companyName = "";
    private boolean companyVerified;

    public String getCompanyName() { return companyName; }
    public void setCompanyName(String companyName) { this.companyName = companyName; }
    public boolean isCompanyVerified() { return companyVerified; }
    public void setCompanyVerified(boolean companyVerified) { this.companyVerified = companyVerified; }

    public abstract double getMinCgpa();
    public abstract String getRequiredSkills();
    public abstract String getType();
    public abstract int getMaxBacklogs();

    private String eligibleBranches = "All";

    public String getEligibleBranches() { return eligibleBranches; }
    public void setEligibleBranches(String eligibleBranches) {
        if (eligibleBranches == null || eligibleBranches.trim().isEmpty()) {
            this.eligibleBranches = "All";
        } else {
            this.eligibleBranches = eligibleBranches.trim();
        }
    }

    public boolean allowsBranch(String branch) {
        if (branch == null || branch.trim().isEmpty()) {
            return false;
        }
        for (String b : eligibleBranches.split(",")) {
            if (b.trim().equalsIgnoreCase("All") || b.trim().equalsIgnoreCase(branch.trim())) {
                return true;
            }
        }
        return false;
    }
}
