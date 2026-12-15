package model;

public abstract class Opportunity implements Displayable {

    protected int id;
    protected int companyId;
    protected String companyName;
    protected String role;
    protected String requiredSkills;
    protected double minCgpa;
    protected boolean companyVerified;

    public Opportunity(int id, int companyId, String companyName, String role,
                       String requiredSkills, double minCgpa) {
        this.id = id;
        this.companyId = companyId;
        this.companyName = companyName;
        this.role = role;
        this.requiredSkills = requiredSkills;
        this.minCgpa = minCgpa;
    }

    public int getId() { return id; }
    public int getCompanyId() { return companyId; }
    public String getCompanyName() { return companyName; }
    public String getRole() { return role; }
    public String getRequiredSkills() { return requiredSkills; }
    public double getMinCgpa() { return minCgpa; }
    public boolean isCompanyVerified() { return companyVerified; }

    public void setCompanyVerified(boolean companyVerified) { this.companyVerified = companyVerified; }
    public void setRole(String role) { this.role = role; }
    public void setRequiredSkills(String requiredSkills) { this.requiredSkills = requiredSkills; }
    public void setMinCgpa(double minCgpa) { this.minCgpa = minCgpa; }

    public abstract String getType();
    public abstract int getMaxBacklogs();
}
