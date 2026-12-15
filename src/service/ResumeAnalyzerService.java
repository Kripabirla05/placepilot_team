package service;

import dao.OpportunityDAO;
import java.io.IOException;
import java.sql.SQLException;
import java.util.HashSet;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Pattern;
import model.Job;
import utility.Util;

public class ResumeAnalyzerService {

    public void analyze(String path, Job job) throws IOException, SQLException {
        String text = String.join(" ", Util.readLines(path)).toLowerCase();
        Set<String> required = Util.toSkillSet(job.getRequiredSkills());
        Set<String> keywords = new HashSet<>(new OpportunityDAO().skillWeights().keySet());
        keywords.addAll(required);

        Set<String> found = new TreeSet<>();
        for (String skill : keywords) {
            if (contains(text, skill)) {
                found.add(skill);
            }
        }
        Set<String> missing = new TreeSet<>(required);
        missing.removeAll(found);
        int matched = required.size() - missing.size();
        double percent = required.isEmpty() ? 100 : matched * 100.0 / required.size();

        System.out.println("Skills found in resume : " + found);
        System.out.println("Missing for this job   : " + missing);
        System.out.printf("Resume match           : %.1f%%%n", percent);
    }

    private boolean contains(String text, String skill) {
        String regex = "(?<![a-z0-9+#])" + Pattern.quote(skill) + "(?![a-z0-9+#])";
        return Pattern.compile(regex).matcher(text).find();
    }
}
