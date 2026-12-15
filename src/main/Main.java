package main;

import concurrency.NotificationProcessor;
import database.DBConnection;
import notification.NotificationService;
import utility.Util;

public class Main {

    public static void main(String[] args) {
        System.out.println("==============================================");
        System.out.println("   PLACEPILOT - Campus Placement System");
        System.out.println("==============================================");

        if (!DBConnection.testConnection()) {
            System.out.println("\nCould not connect to MySQL. Check:");
            System.out.println(" 1) MySQL is running   2) schema.sql was executed");
            System.out.println(" 3) PLACEPILOT_DB_USER / PLACEPILOT_DB_PASSWORD in your local .env file");
            System.out.println(" 4) MySQL Connector/J jar is in lib/ and included in the classpath");
            return;
        }
        System.out.println("Database connected successfully.");

        Thread notificationThread = new Thread(new NotificationProcessor(), "NotificationThread");
        notificationThread.setDaemon(true);
        notificationThread.start();

        boolean running = true;
        while (running) {
            System.out.println("\n---------- MAIN MENU ----------");
            System.out.println("1. Student");
            System.out.println("2. Company / Recruiter");
            System.out.println("3. Admin");
            System.out.println("0. Exit");
            int choice = Util.readIntInRange("Choose: ", 0, 3);

            switch (choice) {
                case 1:
                    new StudentMenu().start();
                    break;
                case 2:
                    new CompanyMenu().start();
                    break;
                case 3:
                    new AdminMenu().start();
                    break;
                case 0:
                    running = false;
                    break;
            }
        }

        NotificationService.getInstance().stop();
        try {
            notificationThread.join(3000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        System.out.println("Thank you for using PlacePilot. Bye!");
    }
}
