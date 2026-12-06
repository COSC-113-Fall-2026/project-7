package project7;

public abstract class StudentFinancialProfile {
    private final String studentId;
    private String fullName;
    private String email;
    private String major;
    private double gpa;
    private int completedCreditHours;
    private String classification; // Freshman, Sophomore, Junior, Senior
    private double financialNeedAmount;
    private String financialNeedNotes;

    public StudentFinancialProfile(String studentId, String fullName, String email,
                                   String major, double gpa, int completedCreditHours,
                                   String classification, double financialNeedAmount,
                                   String financialNeedNotes) {
        this.studentId = studentId;
        this.fullName = fullName;
        this.email = email;
        this.major = major;
        this.gpa = gpa;
        this.completedCreditHours = completedCreditHours;
        this.classification = classification;
        this.financialNeedAmount = financialNeedAmount;
        this.financialNeedNotes = financialNeedNotes;
    }

    public void updateProfile(String major, double gpa, int completedCreditHours,
                              String classification, double financialNeedAmount,
                              String financialNeedNotes) {
        this.major = major;
        this.gpa = gpa;
        this.completedCreditHours = completedCreditHours;
        this.classification = classification;
        this.financialNeedAmount = financialNeedAmount;
        this.financialNeedNotes = financialNeedNotes;
    }

    public String getStudentId() { return studentId; }
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getMajor() { return major; }
    public double getGpa() { return gpa; }
    public int getCompletedCreditHours() { return completedCreditHours; }
    public String getClassification() { return classification; }

    public double getFinancialNeedAmount(String requesterId, String requesterRole) {
        validateAccess(requesterId, requesterRole);
        return financialNeedAmount;
    }

    public String getFinancialNeedNotes(String requesterId, String requesterRole) {
        validateAccess(requesterId, requesterRole);
        return financialNeedNotes;
    }

    double getRawFinancialNeedAmount() { return financialNeedAmount; }
    String getRawFinancialNeedNotes() { return financialNeedNotes; }

    private void validateAccess(String requesterId, String requesterRole) {
        boolean isOwner = requesterId != null && requesterId.equals(this.studentId);
        boolean isStaff = "COORDINATOR".equalsIgnoreCase(requesterRole)
                || "ADMIN".equalsIgnoreCase(requesterRole)
                || "FACULTY".equalsIgnoreCase(requesterRole);

        if (!isOwner && !isStaff) {
            throw new SecurityException("Access Denied: Unauthorized access to financial data for " + studentId);
        }
    }

    @Override
    public String toString() {
        return String.format("%s (%s) | Major: %s | GPA: %.2f | Credits: %d | Class: %s",
                fullName, studentId, major, gpa, completedCreditHours, classification);
    }
}

class Student extends StudentFinancialProfile {
    public Student(String studentId, String fullName, String email,
                   String major, double gpa, int completedCreditHours,
                   String classification, double financialNeedAmount,
                   String financialNeedNotes) {
        super(studentId, fullName, email, major, gpa, completedCreditHours,
                classification, financialNeedAmount, financialNeedNotes);
    }
}

class FacultyMember {
    private final String staffId;
    private final String fullName;
    private final String email;
    private final String role;

    public FacultyMember(String staffId, String fullName, String email, String role) {
        this.staffId = staffId;
        this.fullName = fullName;
        this.email = email;
        this.role = role;
    }

    public String getStaffId() { return staffId; }
    public String getFullName() { return fullName; }
    public String getEmail() { return email; }
    public String getRole() { return role; }
}

class ScholarshipCoordinator extends FacultyMember {
    public ScholarshipCoordinator(String staffId, String fullName, String email) {
        super(staffId, fullName, email, "COORDINATOR");
    }
}

class SystemAdministrator extends FacultyMember {
    public SystemAdministrator(String staffId, String fullName, String email) {
        super(staffId, fullName, email, "ADMIN");
    }
}
