package concurrency;

import analytics.PlacementAnalytics;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import utility.Util;

public class ReportGeneratorThread extends Thread {

    private final String fileName;
    private boolean success = false;

    public ReportGeneratorThread(String fileName) {
        super("ReportThread");
        this.fileName = fileName;
    }

    @Override
    public void run() {
        try {
            System.out.println("[Report thread] Collecting data...");
            Thread.sleep(2000);
            List<String> lines = new PlacementAnalytics().buildReportLines();
            System.out.println("[Report thread] Writing file...");
            Thread.sleep(1000);
            Util.writeLines(fileName, lines);
            success = true;
            System.out.println("[Report thread] Report saved: " + fileName);
        } catch (InterruptedException e) {
            System.out.println("[Report thread] Interrupted.");
        } catch (SQLException | IOException e) {
            System.out.println("[Report thread] Failed: " + e.getMessage());
        }
    }

    public boolean isSuccess() {
        return success;
    }
}
