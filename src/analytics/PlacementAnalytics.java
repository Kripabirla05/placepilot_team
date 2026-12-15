package analytics;

import java.util.stream.Collectors;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import dao.TestResultDAO;
import model.Job;
import model.Opportunity;
import model.Student;
import model.TestResult;
import utility.Util;

import database.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class PlacementAnalytics {

    public Statistics getStatistics() throws SQLException {
        String sql = "SELECT "
                + "(SELECT COUNT(*) FROM student) AS students, "
                + "(SELECT COUNT(*) FROM company) AS companies, "
                + "(SELECT COUNT(*) FROM job) AS jobs, "
                + "(SELECT COUNT(*) FROM internship) AS internships, "
                + "(SELECT COUNT(*) FROM application) AS applications, "
                + "(SELECT COUNT(DISTINCT student_id) FROM application WHERE LOWER(status) = 'selected') AS selected_students, "
                + "(SELECT COALESCE(AVG(package_lpa), 0) FROM placement WHERE package_lpa > 0) AS average_package, "
                + "(SELECT COALESCE(MAX(package_lpa), 0) FROM placement) AS highest_package";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {
            if (!result.next()) throw new SQLException("Statistics query returned no result");
            long students = result.getLong("students");
            long selected = result.getLong("selected_students");
            double percentage = students == 0 ? 0.0 : selected * 100.0 / students;
            return new Statistics(students, result.getLong("companies"), result.getLong("jobs"),
                    result.getLong("internships"), result.getLong("applications"), selected,
                    percentage, result.getDouble("average_package"), result.getDouble("highest_package"));
        }
    }

    public void printStatistics() throws SQLException {
        System.out.println(getStatistics());
    }

    public static final class Statistics {
        private final long totalStudents;
        private final long totalCompanies;
        private final long totalJobs;
        private final long totalInternships;
        private final long totalApplications;
        private final long selectedStudents;
        private final double placementPercentage;
        private final double averagePackageLpa;
        private final double highestPackageLpa;

        public Statistics(long totalStudents, long totalCompanies, long totalJobs, long totalInternships,
                          long totalApplications, long selectedStudents, double placementPercentage,
                          double averagePackageLpa, double highestPackageLpa) {
            this.totalStudents = totalStudents;
            this.totalCompanies = totalCompanies;
            this.totalJobs = totalJobs;
            this.totalInternships = totalInternships;
            this.totalApplications = totalApplications;
            this.selectedStudents = selectedStudents;
            this.placementPercentage = placementPercentage;
            this.averagePackageLpa = averagePackageLpa;
            this.highestPackageLpa = highestPackageLpa;
        }

        public long getTotalStudents() { return totalStudents; }
        public long getTotalCompanies() { return totalCompanies; }
        public long getTotalJobs() { return totalJobs; }
        public long getTotalInternships() { return totalInternships; }
        public long getTotalApplications() { return totalApplications; }
        public long getSelectedStudents() { return selectedStudents; }
        public double getPlacementPercentage() { return placementPercentage; }
        public double getAveragePackageLpa() { return averagePackageLpa; }
        public double getHighestPackageLpa() { return highestPackageLpa; }

        @Override
        public String toString() {
            return String.format("%nPlacement Statistics%n"
                            + "Registered students: %d%nCompanies: %d%nJobs: %d%nInternships: %d%n"
                            + "Applications: %d%nSelected students: %d%nPlacement percentage: %.2f%%%n"
                            + "Average package: %.2f LPA%nHighest package: %.2f LPA%n",
                    totalStudents, totalCompanies, totalJobs, totalInternships, totalApplications,
                    selectedStudents, placementPercentage, averagePackageLpa, highestPackageLpa);
        }
    }

    private final TestResultDAO testResultDAO = new TestResultDAO();

    public void showReadiness(Student s) throws SQLException {
        double cgpaMarks = s.getCgpa() / 10.0 * 40;
        double backlogMarks = Math.max(0, 10 - 5 * s.getBacklogs());
        double skillMarks = Math.min(Util.toSkillSet(s.getSkills()).size(), 5) * 4;

        List<TestResult> results = testResultDAO.findByStudent(s.getId());
        double avg = results.stream().mapToDouble(TestResult::getPercentage).average().orElse(0);
        double testMarks = avg * 0.30;

        double total = cgpaMarks + backlogMarks + skillMarks + testMarks;

        System.out.printf("CGPA marks     : %.1f / 40%n", cgpaMarks);
        System.out.printf("Backlog marks  : %.1f / 10%n", backlogMarks);
        System.out.printf("Skill marks    : %.1f / 20%n", skillMarks);
        System.out.printf("Test marks     : %.1f / 30  (average test score %.0f%%, %d tests)%n",
                testMarks, avg, results.size());
        System.out.println("-----------------------------------");
        System.out.printf("READINESS SCORE: %.0f / 100  -> %s%n", total, grade(total));
        if (results.isEmpty()) {
            System.out.println("Tip: take an MCQ test or mock interview to improve your score.");
        }
    }

    private String grade(double score) {
        if (score >= 80) return "Excellent - placement ready";
        if (score >= 60) return "Good - keep practising";
        if (score >= 40) return "Average - improve skills and tests";
        return "Needs more preparation";
    }

    public Map<String, Integer> countDemand(List<? extends Opportunity> list) {
        Map<String, Integer> demand = new HashMap<>();
        for (Opportunity o : list) {
            for (String skill : Util.toSkillSet(o.getRequiredSkills())) {
                demand.put(skill, demand.getOrDefault(skill, 0) + 1);
            }
        }
        return demand;
    }

    public void showTopSkills(List<? extends Opportunity> list, int top) {
        Map<String, Integer> demand = countDemand(list);
        if (demand.isEmpty()) {
            System.out.println("No skill data available.");
            return;
        }
        System.out.println("Most demanded skills (out of " + list.size() + " openings):");

        demand.entrySet().stream()
                .sorted((a, b) -> b.getValue() - a.getValue())
                .limit(top)
                .forEach(e -> System.out.printf("  %-12s %s (%d)%n", e.getKey(), bar(e.getValue()), e.getValue()));
    }

    public void showSkillsAlphabetical(List<? extends Opportunity> list) {
        Map<String, Integer> sorted = new TreeMap<>(countDemand(list));
        System.out.println("All skills (A-Z):");
        for (Map.Entry<String, Integer> e : sorted.entrySet()) {
            System.out.println("  " + e.getKey() + " -> " + e.getValue());
        }
    }

    private String bar(int n) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < n; i++) {
            sb.append('#');
        }
        return sb.toString();
    }

    public Set<String> findMissing(Student s, Opportunity o) {
        Set<String> missing = new TreeSet<>(Util.toSkillSet(o.getRequiredSkills()));
        missing.removeAll(Util.toSkillSet(s.getSkills()));
        return missing;
    }

    public Set<String> findMatching(Student s, Opportunity o) {
        Set<String> match = new TreeSet<>(Util.toSkillSet(o.getRequiredSkills()));
        match.retainAll(Util.toSkillSet(s.getSkills()));
        return match;
    }

    public void compareJobs(Job a, Job b) {
        String[] headers = {"Feature", a.getCompanyName() + " - " + a.getRole(), b.getCompanyName() + " - " + b.getRole()};
        List<String[]> rows = new ArrayList<>();
        rows.add(new String[]{"LPA", String.valueOf(a.getLpa()), String.valueOf(b.getLpa())});
        rows.add(new String[]{"Min CGPA", String.valueOf(a.getMinCgpa()), String.valueOf(b.getMinCgpa())});
        rows.add(new String[]{"Location", a.getLocation(), b.getLocation()});
        rows.add(new String[]{"Job type", a.getJobType(), b.getJobType()});
        rows.add(new String[]{"Probation (months)", String.valueOf(a.getProbationMonths()), String.valueOf(b.getProbationMonths())});
        rows.add(new String[]{"Required skills", a.getRequiredSkills(), b.getRequiredSkills()});
        Util.print(headers, rows);

        if (a.getLpa() > b.getLpa()) {
            System.out.println("Higher package: " + a.getCompanyName());
        } else if (b.getLpa() > a.getLpa()) {
            System.out.println("Higher package: " + b.getCompanyName());
        } else {
            System.out.println("Both pay the same package.");
        }
        if (a.getMinCgpa() < b.getMinCgpa()) {
            System.out.println("Easier CGPA cutoff: " + a.getCompanyName());
        } else if (b.getMinCgpa() < a.getMinCgpa()) {
            System.out.println("Easier CGPA cutoff: " + b.getCompanyName());
        }
    }

    public void showBestLpaByCompany(List<Job> jobs) {
        Map<String, Double> best = new TreeMap<>();
        for (Job j : jobs) {
            Double old = best.get(j.getCompanyName());
            if (old == null || j.getLpa() > old) {
                best.put(j.getCompanyName(), j.getLpa());
            }
        }
        System.out.println("Highest LPA offered by each company:");
        best.forEach((company, lpa) -> System.out.printf("  %-12s %.1f LPA%n", company, lpa));
    }

    public void printGroupReport() throws SQLException {
        String sql = "SELECT s.branch, COALESCE(cj.name, ci.name, 'Unknown'), p.package_lpa, s.id "
                + "FROM placement p JOIN student s ON s.id = p.student_id "
                + "LEFT JOIN job j ON j.id = p.job_id LEFT JOIN company cj ON cj.id = j.company_id "
                + "LEFT JOIN internship i ON i.id = p.internship_id LEFT JOIN company ci ON ci.id = i.company_id";
        List<String[]> rows = new ArrayList<>();
        try (java.sql.Connection con = database.DBConnection.getConnection();
             java.sql.PreparedStatement ps = con.prepareStatement(sql);
             java.sql.ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                rows.add(new String[]{rs.getString(1), rs.getString(2), rs.getString(3), rs.getString(4)});
            }
        }
        System.out.println("Branch-wise placed students:");
        rows.stream()
                .collect(Collectors.groupingBy(r -> r[0], TreeMap::new,
                        Collectors.mapping(r -> r[3], Collectors.toSet())))
                .forEach((branch, ids) -> System.out.println("  " + branch + " : " + ids.size()));
        System.out.println("Branch-wise average package (LPA):");
        rows.stream()
                .filter(r -> Double.parseDouble(r[2]) > 0)
                .collect(Collectors.groupingBy(r -> r[0], TreeMap::new,
                        Collectors.averagingDouble(r -> Double.parseDouble(r[2]))))
                .forEach((branch, avg) -> System.out.printf("  %s : %.2f%n", branch, avg));
        System.out.println("Company-wise selections:");
        rows.stream()
                .collect(Collectors.groupingBy(r -> r[1], TreeMap::new, Collectors.counting()))
                .forEach((company, count) -> System.out.println("  " + company + " : " + count));
    }
}
