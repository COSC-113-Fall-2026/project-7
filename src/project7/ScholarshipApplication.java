package project7;

import java.time.LocalDate;

public abstract class ScholarshipApplication {
    private final String applicationId;
    private final String studentId;
    private String scholarshipId;
    private final LocalDate submissionDate;
    private String status;
    private String reviewerNotes;

    public ScholarshipApplication(String applicationId, String studentId,
                                  String scholarshipId, LocalDate submissionDate,
                                  String status, String reviewerNotes) {
        this.applicationId = applicationId;
        this.studentId = studentId;
        this.scholarshipId = scholarshipId;
        this.submissionDate = submissionDate;
        this.status = status;
        this.reviewerNotes = reviewerNotes;
    }

    public abstract void submitApplication(Scholarship scholarship);
    public abstract void updateApplicationStatus(String status);

    public String getApplicationId() { return applicationId; }
    public String getStudentId() { return studentId; }
    public String getScholarshipId() { return scholarshipId; }
    protected void setScholarshipId(String scholarshipId) { this.scholarshipId = scholarshipId; }
    public LocalDate getSubmissionDate() { return submissionDate; }
    public String getStatus() { return status; }
    protected void setStatusValue(String status) { this.status = status; }
    public String getReviewerNotes() { return reviewerNotes; }
    public void setReviewerNotes(String reviewerNotes) { this.reviewerNotes = reviewerNotes; }

    @Override
    public String toString() {
        return String.format("App[%s] | Student: %s | Scholarship: %s | Date: %s | Status: %s | Notes: %s",
                applicationId, studentId, scholarshipId, submissionDate, status, reviewerNotes);
    }
}

class ApplicationRecord extends ScholarshipApplication {
    public ApplicationRecord(String applicationId, String studentId,
                             String scholarshipId, LocalDate submissionDate,
                             String status, String reviewerNotes) {
        super(applicationId, studentId, scholarshipId, submissionDate, status, reviewerNotes);
    }

    @Override
    public void submitApplication(Scholarship scholarship) {
        if (scholarship == null) {
            throw new IllegalArgumentException("Scholarship cannot be null.");
        }
        setScholarshipId(scholarship.getScholarshipId());
        setStatusValue("PENDING");
        setReviewerNotes("Submitted for coordinator review.");
    }

    @Override
    public void updateApplicationStatus(String status) {
        if (status == null || status.isBlank()) {
            throw new IllegalArgumentException("Status cannot be empty.");
        }
        setStatusValue(status.toUpperCase());
    }
}

class ScholarshipAward {
    private final String awardId;
    private final String applicationId;
    private final String studentId;
    private final String scholarshipId;
    private final double amountAwarded;
    private final LocalDate awardDate;

    public ScholarshipAward(String awardId, String applicationId, String studentId,
                            String scholarshipId, double amountAwarded, LocalDate awardDate) {
        this.awardId = awardId;
        this.applicationId = applicationId;
        this.studentId = studentId;
        this.scholarshipId = scholarshipId;
        this.amountAwarded = amountAwarded;
        this.awardDate = awardDate;
    }

    public String getAwardId() { return awardId; }
    public String getApplicationId() { return applicationId; }
    public String getStudentId() { return studentId; }
    public String getScholarshipId() { return scholarshipId; }
    public double getAmountAwarded() { return amountAwarded; }
    public LocalDate getAwardDate() { return awardDate; }

    @Override
    public String toString() {
        return String.format("Award[%s] | App: %s | Student: %s | Scholarship: %s | Amount: $%.2f | Date: %s",
                awardId, applicationId, studentId, scholarshipId, amountAwarded, awardDate);
    }
}