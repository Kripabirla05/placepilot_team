package main;

import analytics.PlacementAnalytics;
import concurrency.ReportGeneratorThread;
import concurrency.ThreadStateDemo;
import dao.UserDAO;
import exception.InvalidInputException;
import exception.AppException;
import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import model.Company;
import model.Student;
import notification.NotificationService;
import service.UserService;
import utility.Util;

public class AdminMenu {

    private final UserService userService = new UserService();
    private final PlacementAnalytics analytics = new PlacementAnalytics();

    public void start() {
        try {
            String user = Util.readString("Admin username: ");
            String pass = Util.readString("Admin password: ");
            userService.loginAdmin(user, pass);
        } catch (AppException e) {
            System.out.println("Error: " + e.getMessage());
            return;
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
            return;
        }

        boolean logout = false;
        while (!logout) {
            System.out.println("\n===== ADMIN DASHBOARD =====");
            System.out.println("1. Verify companies");
            System.out.println("2. View all companies");
            System.out.println("3. Placement analytics");
            System.out.println("4. Generate placement report (background thread)");
            System.out.println("5. Thread concepts demo");
            System.out.println("6. Export students to CSV file");
            System.out.println("7. Backup questions file");
            System.out.println("8. Send announcement to all students");
            System.out.println("0. Logout");
            int choice = Util.readIntInRange("Choose: ", 0, 8);

            try {
                switch (choice) {
                    case 1: verifyCompanies(); break;
                    case 2: viewCompanies(); break;
                    case 3: analytics.show(); break;
                    case 4: generateReport(); break;
                    case 5: new ThreadStateDemo().run(); break;
                    case 6: exportStudents(); break;
                    case 7: backupQuestions(); break;
                    case 8: announce(); break;
                    case 0: logout = true; break;
                }
            } catch (SQLException e) {
                System.out.println("Database error: " + e.getMessage());
            } catch (IOException e) {
                System.out.println("File error: " + e.getMessage());
            } catch (InvalidInputException e) {
                System.out.println("Invalid input: " + e.getMessage());
            } catch (InterruptedException e) {
                System.out.println("Interrupted.");
                Thread.currentThread().interrupt();
            }
        }
    }

    private void viewCompanies() throws SQLException {
        Util.title("Companies");
        for (Company c : userService.getAllCompanies()) {
            c.display();
        }
    }

    private void verifyCompanies() throws SQLException {
        List<Company> pending = userService.getUnverifiedCompanies();
        if (pending.isEmpty()) {
            System.out.println("No companies are waiting for verification.");
            return;
        }
        Util.title("Waiting for verification");
        for (Company c : pending) {
            c.display();
        }
        int id = Util.readInt("Company ID to verify (0 to cancel): ");
        if (id != 0) {
            System.out.println(userService.verifyCompany(id) ? "Company verified!" : "Company ID not found.");
        }
    }

    private void generateReport() throws InterruptedException {
        ReportGeneratorThread thread = new ReportGeneratorThread("reports/placement_report.txt");
        thread.start();
        System.out.println("Report is being generated in the background...");
        for (int i = 1; i <= 3; i++) {
            System.out.println("Main thread is free and doing other work... " + i);
            Thread.sleep(700);
        }
        thread.join();
        System.out.println(thread.isSuccess() ? "Done! Open reports/placement_report.txt"
                : "Report failed. See message above.");
    }

    private void exportStudents() throws SQLException, IOException {
        List<Student> students = new UserDAO().findAll();
        Collections.sort(students);
        Util.exportList("reports/students.csv", "id,name,email,branch,cgpa,backlogs,skills", students);
        System.out.println(students.size() + " students saved in reports/students.csv (sorted by CGPA).");
    }

    private void backupQuestions() throws IOException {
        Util.copyFile("data/questions.csv", "reports/questions_backup.csv");
        System.out.println("Backup created: reports/questions_backup.csv");
    }

    private void announce() {
        String msg = Util.readString("Announcement message: ");
        if (msg.isEmpty()) {
            throw new InvalidInputException("Message can not be empty.");
        }
        NotificationService.getInstance().sendToAll("ANNOUNCEMENT: " + msg, 1);
        System.out.println("Sent to the notification queue. Background thread will deliver it.");
    }
}
