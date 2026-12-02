package project7;

import java.time.LocalDate;

public abstract class Scholarship {
    private final String scholarshipId;
    private String name;
    private String description;
    private double minGpa;
    private int minCreditHours;
    private String requiredMajor;
    private String requiredClassification;
    private boolean requiresFinancialNeed;
    private LocalDate deadline;
    private double totalAvailableFunding;
    private double awardAmountPerStudent;

    public Scholarship(String scholarshipId, String name, String description,
                       double minGpa, int minCreditHours, String requiredMajor,
                       String requiredClassification, boolean requiresFinancialNeed,
                       LocalDate deadline, double totalAvailableFunding,
                       double awardAmountPerStudent) {
        this.scholarshipId = scholarshipId;
        this.name = name;
        this.description = description;
        this.minGpa = minGpa;
        this.minCreditHours = minCreditHours;
        this.requiredMajor = requiredMajor;
        this.requiredClassification = requiredClassification;
        this.requiresFinancialNeed = requiresFinancialNeed;
        this.deadline = deadline;
        this.totalAvailableFunding = totalAvailableFunding;
        this.awardAmountPerStudent = awardAmountPerStudent;
    }

    public abstract boolean meetEligibility(StudentFinancialProfile student);

    protected boolean checkStandardCriteria(StudentFinancialProfile student) {
        if (student == null) return false;
        boolean gpaOk = student.getGpa() >= minGpa;
        boolean creditsOk = student.getCompletedCreditHours() >= minCreditHours;
        boolean majorOk = "ANY".equalsIgnoreCase(requiredMajor)
                || requiredMajor.equalsIgnoreCase(student.getMajor());
        boolean classOk = "ANY".equalsIgnoreCase(requiredClassification)
                || requiredClassification.equalsIgnoreCase(student.getClassification());
        boolean needOk = !requiresFinancialNeed
                || student.getRawFinancialNeedAmount() > 0;
        return gpaOk && creditsOk && majorOk && classOk && needOk;
    }

    public boolean hasSufficientFunds(double amount) {
        return totalAvailableFunding >= amount;
    }

    public void deductFunding(double amount) {
        if (amount > totalAvailableFunding) {
            throw new IllegalStateException("Award amount exceeds available scholarship funding.");
        }
        totalAvailableFunding -= amount;
    }

    public String getScholarshipId() { return scholarshipId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public double getMinGpa() { return minGpa; }
    public void setMinGpa(double minGpa) { this.minGpa = minGpa; }
    public int getMinCreditHours() { return minCreditHours; }
    public void setMinCreditHours(int minCreditHours) { this.minCreditHours = minCreditHours; }
    public String getRequiredMajor() { return requiredMajor; }
    public void setRequiredMajor(String requiredMajor) { this.requiredMajor = requiredMajor; }
    public String getRequiredClassification() { return requiredClassification; }
    public void setRequiredClassification(String requiredClassification) { this.requiredClassification = requiredClassification; }
    public boolean isRequiresFinancialNeed() { return requiresFinancialNeed; }
    public void setRequiresFinancialNeed(boolean requiresFinancialNeed) { this.requiresFinancialNeed = requiresFinancialNeed; }
    public LocalDate getDeadline() { return deadline; }
    public void setDeadline(LocalDate deadline) { this.deadline = deadline; }
    public double getTotalAvailableFunding() { return totalAvailableFunding; }
    public void setTotalAvailableFunding(double totalAvailableFunding) { this.totalAvailableFunding = totalAvailableFunding; }
    public double getAwardAmountPerStudent() { return awardAmountPerStudent; }
    public void setAwardAmountPerStudent(double awardAmountPerStudent) { this.awardAmountPerStudent = awardAmountPerStudent; }

    @Override
    public String toString() {
        return String.format("[%s] %s - Award: $%.2f | Remaining: $%.2f | Deadline: %s\n   Desc: %s\n   Reqs: GPA >= %.2f, Credits >= %d, Major: %s, Class: %s, Need Req: %s",
                scholarshipId, name, awardAmountPerStudent, totalAvailableFunding, deadline,
                description, minGpa, minCreditHours, requiredMajor, requiredClassification,
                requiresFinancialNeed ? "Yes" : "No");
    }
}

class StandardScholarship extends Scholarship {
    public StandardScholarship(String scholarshipId, String name, String description,
                               double minGpa, int minCreditHours, String requiredMajor,
                               String requiredClassification, boolean requiresFinancialNeed,
                               LocalDate deadline, double totalAvailableFunding,
                               double awardAmountPerStudent) {
        super(scholarshipId, name, description, minGpa, minCreditHours, requiredMajor,
                requiredClassification, requiresFinancialNeed, deadline,
                totalAvailableFunding, awardAmountPerStudent);
    }

    @Override
    public boolean meetEligibility(StudentFinancialProfile student) {
        return checkStandardCriteria(student);
    }
}