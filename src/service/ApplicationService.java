package service;

import dao.ApplicationDAO;
import dao.PlacementDAO;
import exception.AppException;
import exception.InvalidInputException;
import java.sql.SQLException;
import java.util.List;
import model.Application;
import model.Internship;
import model.Job;
import model.PlacementRecord;
import model.Student;
import notification.NotificationService;

public class ApplicationService {

    private final ApplicationDAO applicationDAO = new ApplicationDAO();
    private final PlacementDAO placementDAO = new PlacementDAO();
    private final JobService jobService = new JobService();
    private final NotificationService notifier = NotificationService.getInstance();

    public void applyForJob(Student student, int jobId)
            throws AppException, SQLException {
        Job job = jobService.getJob(jobId);
        if (job == null || !job.isCompanyVerified()) {
            throw new InvalidInputException("Job not found.");
        }
        jobService.checkOrThrow(student, job);
        if (applicationDAO.alreadyApplied(student.getId(), jobId, 0)) {
            throw new AppException("You already applied for this job.");
        }
        applicationDAO.insert(student.getId(), jobId, 0);
        notifier.send(student.getId(), "You applied for " + job.getRole() + " at " + job.getCompanyName(), 3);
    }

    public void applyForInternship(Student student, int internshipId)
            throws AppException, SQLException {
        Internship in = jobService.getInternship(internshipId);
        if (in == null || !in.isCompanyVerified()) {
            throw new InvalidInputException("Internship not found.");
        }
        jobService.checkOrThrow(student, in);
        if (applicationDAO.alreadyApplied(student.getId(), 0, internshipId)) {
            throw new AppException("You already applied for this internship.");
        }
        applicationDAO.insert(student.getId(), 0, internshipId);
        notifier.send(student.getId(), "You applied for internship " + in.getRole() + " at " + in.getCompanyName(), 3);
    }

    public List<Application> getMyApplications(int studentId) throws SQLException {
        return applicationDAO.findByStudent(studentId);
    }

    public List<Application> getCompanyApplications(int companyId) throws SQLException {
        return applicationDAO.findByCompany(companyId);
    }

    public void changeStatus(int companyId, int applicationId, String status) throws SQLException {
        if (companyId <= 0 || applicationId <= 0) {
            throw new InvalidInputException("Company ID and application ID must be positive.");
        }
        final String nextStatus;
        try {
            nextStatus = Application.normalizeStatus(status);
        } catch (IllegalArgumentException e) {
            throw new InvalidInputException(e.getMessage());
        }

        Application app = null;
        for (Application a : applicationDAO.findByCompany(companyId)) {
            if (a.getId() == applicationId) {
                app = a;
                break;
            }
        }
        if (app == null) {
            throw new InvalidInputException("Application not found for your company.");
        }
        if (!app.canTransitionTo(nextStatus)) {
            throw new InvalidInputException("Cannot change status from " + app.getStatus() + " to " + nextStatus + ".");
        }
        Job selectedJob = null;
        if (Application.STATUS_SELECTED.equals(nextStatus) && app.isForJob()) {
            selectedJob = jobService.getJob(app.getJobId());
            if (selectedJob == null) {
                throw new InvalidInputException("The selected job no longer exists.");
            }
        }
        applicationDAO.updateStatus(applicationId, nextStatus);

        int priority = Application.STATUS_REJECTED.equals(nextStatus) ? 2 : 1;
        notifier.send(app.getStudentId(), "Your application for " + app.getRole() + " at "
                + app.getCompanyName() + " is now: " + nextStatus, priority);

        if (Application.STATUS_SELECTED.equals(nextStatus)
                && !placementDAO.exists(app.getStudentId(), app.jobIdOrZero(), app.internshipIdOrZero())) {
            if (app.isForJob()) {
                placementDAO.insert(app.getStudentId(), app.getJobId(), 0, selectedJob.getLpa(), "N/A");
            } else {
                placementDAO.insert(app.getStudentId(), 0, app.getInternshipId(), 0, "Pending");
            }
        }
    }

    public List<PlacementRecord> getInternshipRecordsForCompany(int companyId) throws SQLException {
        return placementDAO.findInternshipsByCompany(companyId);
    }

    public List<PlacementRecord> getMyPlacements(int studentId) throws SQLException {
        return placementDAO.findByStudent(studentId);
    }

    public void updatePpo(int companyId, int placementId, String ppoStatus) throws SQLException {
        PlacementRecord found = null;
        for (PlacementRecord r : placementDAO.findInternshipsByCompany(companyId)) {
            if (r.getId() == placementId) {
                found = r;
                break;
            }
        }
        if (found == null) {
            throw new InvalidInputException("Internship record not found for your company.");
        }
        placementDAO.updatePpo(placementId, ppoStatus);
        notifier.send(found.getStudentId(), "PPO update from " + found.getCompanyName() + ": " + ppoStatus, 1);
    }
}
