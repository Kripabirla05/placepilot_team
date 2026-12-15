package analytics;

import dao.PlacementDAO;
import dao.UserDAO;
import dao.TestResultDAO;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import model.Job;
import model.Opportunity;
import model.PlacementRecord;
import model.Student;
import model.TestResult;
import utility.Util;

public class PlacementAnalytics {

    private final UserDAO userDAO = new UserDAO();
    private final PlacementDAO placementDAO = new PlacementDAO();
    private final TestResultDAO testResultDAO = new TestResultDAO();

    public List<String> buildReportLines() throws SQLException {
        List<Student> students = userDAO.findAll();
        List<PlacementRecord> records = placementDAO.findAll();
        List<String> lines = new ArrayList<>();

        Set<Integer> placedIds = new HashSet<>();
        for (PlacementRecord r : records) {
            if (!r.isInternship()) {
                placedIds.add(r.getStudentId());
            }
        }

        int total = students.size();
        int placed = placedIds.size();
        lines.add("======== PLACEPILOT PLACEMENT REPORT ========");
        lines.add("Total students   : " + total);
        lines.add("Placed students  : " + placed);
        lines.add(String.format("Placement %%      : %.1f%%", total == 0 ? 0 : placed * 100.0 / total));

        double highest = records.stream().filter(r -> !r.isInternship())
                .mapToDouble(PlacementRecord::getPackageLpa).max().orElse(0);
        double average = records.stream().filter(r -> !r.isInternship())
                .mapToDouble(PlacementRecord::getPackageLpa).average().orElse(0);
        lines.add(String.format("Highest package  : %.1f LPA", highest));
        lines.add(String.format("Average package  : %.1f LPA", average));

        Set<String> branchSet = new TreeSet<>();
        for (Student s : students) {
            branchSet.add(s.getBranch());
        }
        String[] branches = branchSet.toArray(new String[0]);
        int[][] counts = new int[branches.length][2];
        for (Student s : students) {
            for (int i = 0; i < branches.length; i++) {
                if (branches[i].equals(s.getBranch())) {
                    counts[i][0]++;
                    if (placedIds.contains(s.getId())) {
                        counts[i][1]++;
                    }
                }
            }
        }
        lines.add("");
        lines.add("Branch-wise placement:");
        lines.add(String.format("%-10s %-8s %-8s %-8s", "Branch", "Total", "Placed", "Percent"));
        for (int i = 0; i < branches.length; i++) {
            double pct = counts[i][0] == 0 ? 0 : counts[i][1] * 100.0 / counts[i][0];
            lines.add(String.format("%-10s %-8d %-8d %.0f%%", branches[i], counts[i][0], counts[i][1], pct));
        }

        long internships = records.stream().filter(PlacementRecord::isInternship).count();
        long ppo = records.stream().filter(r -> r.getPpoStatus().equals("PPO Offered")).count();
        lines.add("");
        lines.add("Selected interns : " + internships);
        lines.add("PPO offered      : " + ppo);
        return lines;
    }

    public void show() throws SQLException {
        for (String line : buildReportLines()) {
            System.out.println(line);
        }
    }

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

    public void showSkillGap(Student s, Opportunity o) {
        Set<String> have = findMatching(s, o);
        Set<String> missing = findMissing(s, o);
        System.out.println("Job / Internship : " + o.getRole() + " at " + o.getCompanyName());
        System.out.println("Required skills  : " + o.getRequiredSkills());
        System.out.println("You already have : " + (have.isEmpty() ? "(none)" : have));
        if (missing.isEmpty()) {
            System.out.println("Missing skills   : None. You are ready for the skills part!");
        } else {
            System.out.println("Missing skills   : " + missing);
            System.out.println("Tip: learn these skills and add them in your profile.");
        }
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
}
