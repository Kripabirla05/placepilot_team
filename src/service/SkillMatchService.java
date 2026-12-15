package service;

import dao.OpportunityDAO;
import dao.UserDAO;
import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import model.Job;
import model.Opportunity;
import model.Student;
import utility.Util;

/** Weighted skill matching, skill-gap guidance, and eligible candidate ranking. */
public class SkillMatchService {

    private final OpportunityDAO opportunityDAO;
    private final UserDAO userDAO;
    private final JobService jobService;

    public SkillMatchService() {
        this(new OpportunityDAO(), new UserDAO(), new JobService());
    }

    SkillMatchService(OpportunityDAO opportunityDAO, UserDAO userDAO, JobService jobService) {
        this.opportunityDAO = opportunityDAO;
        this.userDAO = userDAO;
        this.jobService = jobService;
    }

    /** Computes matched required-skill weight divided by total required-skill weight. */
    public double percentage(Student student, Opportunity opportunity) throws SQLException {
        return percentage(student, opportunity, opportunityDAO.skillWeights());
    }

    private double percentage(Student student, Opportunity opportunity, Map<String, Integer> weights) {
        Set<String> studentSkills = Util.toSkillSet(student.getSkills());
        Set<String> requiredSkills = Util.toSkillSet(opportunity.getRequiredSkills());
        int totalWeight = 0;
        int matchedWeight = 0;
        for (String skill : requiredSkills) {
            int weight = positiveWeight(weights.get(skill));
            totalWeight += weight;
            if (studentSkills.contains(skill)) {
                matchedWeight += weight;
            }
        }
        // An opportunity with no skill requirements is a complete match.
        return totalWeight == 0 ? 100.0 : matchedWeight * 100.0 / totalWeight;
    }

    public void showGap(Student student, Opportunity opportunity) throws SQLException {
        Set<String> studentSkills = Util.toSkillSet(student.getSkills());
        Set<String> requiredSkills = Util.toSkillSet(opportunity.getRequiredSkills());
        Map<String, Integer> weights = opportunityDAO.skillWeights();
        List<String> matched = requiredSkills.stream().filter(studentSkills::contains).collect(Collectors.toList());
        List<String> missing = requiredSkills.stream().filter(skill -> !studentSkills.contains(skill))
                .sorted(Comparator.comparingInt((String skill) -> positiveWeight(weights.get(skill))).reversed())
                .collect(Collectors.toList());

        System.out.println("Matched skills : " + matched);
        System.out.println("Missing skills : " + missing);
        System.out.printf("Weighted match : %.1f%%%n", percentage(student, opportunity, weights));
        if (missing.isEmpty()) {
            System.out.println("You have every required skill.");
        } else {
            for (String skill : missing) {
                System.out.println("Suggestion: learn " + skill + " (weight "
                        + positiveWeight(weights.get(skill)) + ")");
            }
        }
    }

    /** Lists and writes eligible students ranked by weighted match, then CGPA. */
    public void rankEligible(Job job) throws SQLException, IOException {
        if (job == null) {
            throw new IllegalArgumentException("A job is required to rank candidates.");
        }
        Map<String, Integer> weights = opportunityDAO.skillWeights();
        List<String[]> rows = new ArrayList<>();
        for (Student student : userDAO.findAll()) {
            if (jobService.isEligible(student, job)) {
                rows.add(new String[]{student.getName(), student.getBranch(),
                        String.valueOf(student.getCgpa()),
                        String.format(java.util.Locale.ROOT, "%.1f", percentage(student, job, weights))});
            }
        }

        rows.sort(Comparator.<String[]>comparingDouble(row -> Double.parseDouble(row[3])).reversed()
                .thenComparing(Comparator.comparingDouble((String[] row) -> Double.parseDouble(row[2])).reversed())
                .thenComparing(row -> row[0], String.CASE_INSENSITIVE_ORDER));

        if (rows.isEmpty()) {
            System.out.println("No eligible students.");
            return;
        }
        Util.print(new String[]{"Name", "Branch", "CGPA", "Weighted Match %"}, rows);
        List<String> lines = rows.stream().map(row -> String.join(",", row)).collect(Collectors.toList());
        lines.add(0, "name,branch,cgpa,weighted_match_percent");
        Util.writeLines("reports/ranked_job_" + job.getId() + ".csv", lines);
        System.out.println("Candidate ranking saved to reports/ranked_job_" + job.getId() + ".csv");
    }

    private int positiveWeight(Integer weight) {
        return weight == null || weight <= 0 ? 1 : weight;
    }
}
