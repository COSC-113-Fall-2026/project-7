package project7;

import java.io.*;
import java.nio.file.*;
import java.time.LocalDate;
import java.util.*;

public class Main {
    private static final String STUDENTS_FILE = "students.csv";
    private static final String SCHOLARSHIPS_FILE = "scholarships.csv";
    private static final String APPLICATIONS_FILE = "applications.csv";
    private static final String AWARDS_FILE = "awards.csv";

    private final Map<String, Student> students = new LinkedHashMap<>();
    private final Map<String, FacultyMember> staff = new LinkedHashMap<>();
    private final Map<String, Scholarship> scholarships = new LinkedHashMap<>();
    private final List<ScholarshipApplication> applications = new ArrayList<>();
    private final List<ScholarshipAward> awards = new ArrayList<>();

    public Main() {
        loadAll();
        seedInitialData();
    }

    public static void main(String[] args) {
        System.out.println("Student Scholarship and Financial Assistance Management System starting...");
        System.out.println("Implement the project workflow here.");

        Main app = new Main();
        Scanner scanner = new Scanner(System.in);
        boolean running = true;

        while (running) {
            System.out.println("\n=== HBCU Scholarship & Financial Assistance System (project7) ===");
            System.out.println("1. Student Portal - Stephan Grant (STU101)");
            System.out.println("2. Student Portal - Brayden Pullins (STU102)");
            System.out.println("3. Scholarship Coordinator - Dr. Evelyn Brooks (COORD01)");
            System.out.println("4. System Administrator - Andre Davis (ADMIN01)");
            System.out.println("5. Run Rule & Security Verification Demo");
            System.out.println("0. Exit");
            System.out.print("Choice: ");

            switch (scanner.nextLine().trim()) {
                case "1" -> app.studentMenu(scanner, app.students.get("STU101"));
                case "2" -> app.studentMenu(scanner, app.students.get("STU102"));
                case "3" -> app.staffMenu(scanner, app.staff.get("COORD01"));
                case "4" -> app.staffMenu(scanner, app.staff.get("ADMIN01"));
                case "5" -> app.runRuleVerificationDemo();
                case "0" -> running = false;
                default -> System.out.println("Invalid choice.");
            }
        }
        scanner.close();
    }

    private void studentMenu(Scanner scanner, Student student) {
        boolean back = false;
        while (!back) {
            System.out.println("\n--- Student: " + student.getFullName() + " ---");
            System.out.println("1. View Profile & Financial Need");
            System.out.println("2. Update Profile");
            System.out.println("3. View Scholarships & Eligibility");
            System.out.println("4. Submit Scholarship Application");
            System.out.println("5. Track My Applications");
            System.out.println("0. Back");
            System.out.print("Choice: ");

            switch (scanner.nextLine().trim()) {
                case "1" -> {
                    System.out.println(student);
                    System.out.printf("Confidential Financial Need: $%.2f (%s)%n",
                            student.getFinancialNeedAmount(student.getStudentId(), "STUDENT"),
                            student.getFinancialNeedNotes(student.getStudentId(), "STUDENT"));
                }
                case "2" -> {
                    try {
                        System.out.print("Major: ");
                        String major = scanner.nextLine().trim();
                        System.out.print("GPA: ");
                        double gpa = Double.parseDouble(scanner.nextLine().trim());
                        System.out.print("Completed Credits: ");
                        int credits = Integer.parseInt(scanner.nextLine().trim());
                        System.out.print("Classification (Freshman/Sophomore/Junior/Senior): ");
                        String classification = scanner.nextLine().trim();
                        System.out.print("Financial Need ($): ");
                        double need = Double.parseDouble(scanner.nextLine().trim());
                        System.out.print("Financial Need Notes: ");
                        String notes = scanner.nextLine().trim();

                        student.updateProfile(major, gpa, credits, classification, need, notes);
                        saveStudents();
                        System.out.println("Profile updated.");
                    } catch (Exception e) {
                        System.out.println("Update failed: " + e.getMessage());
                    }
                }
                case "3" -> {
                    for (Scholarship sc : scholarships.values()) {
                        System.out.println(sc);
                        System.out.println("   Eligible: " + (sc.meetEligibility(student) ? "YES" : "NO"));
                    }
                }
                case "4" -> {
                    System.out.print("Scholarship ID (e.g., SCH-01): ");
                    String schId = scanner.nextLine().trim().toUpperCase();
                    try {
                        ScholarshipApplication created = submitApplication(student, schId);
                        System.out.println("Submitted: " + created);
                    } catch (Exception e) {
                        System.out.println("Error: " + e.getMessage());
                    }
                }
                case "5" -> {
                    for (ScholarshipApplication app : applications) {
                        if (app.getStudentId().equals(student.getStudentId())) {
                            System.out.println(app);
                        }
                    }
                }
                case "0" -> back = true;
                default -> System.out.println("Invalid choice.");
            }
        }
    }

    private void staffMenu(Scanner scanner, FacultyMember member) {
        boolean back = false;
        while (!back) {
            System.out.println("\n--- Staff Portal: " + member.getFullName() + " (" + member.getRole() + ") ---");
            System.out.println("1. Add Scholarship");
            System.out.println("2. View All Applications");
            System.out.println("3. Review Application (Approve/Reject)");
            System.out.println("4. Inspect Student Confidential Financial Info");
            System.out.println("5. Generate Summary Report");
            System.out.println("0. Back");
            System.out.print("Choice: ");

            switch (scanner.nextLine().trim()) {
                case "1" -> addScholarshipPrompt(scanner);
                case "2" -> applications.forEach(System.out::println);
                case "3" -> {
                    System.out.print("Application ID (e.g., APP-1001): ");
                    String appId = scanner.nextLine().trim().toUpperCase();
                    System.out.print("Approve? (yes/no): ");
                    boolean approve = scanner.nextLine().trim().equalsIgnoreCase("yes");
                    System.out.print("Notes: ");
                    String notes = scanner.nextLine().trim();
                    try {
                        reviewApplication(member, appId, approve, notes);
                        System.out.println("Application processed.");
                    } catch (Exception e) {
                        System.out.println("Review error: " + e.getMessage());
                    }
                }
                case "4" -> {
                    System.out.print("Student ID (e.g., STU101): ");
                    Student s = students.get(scanner.nextLine().trim().toUpperCase());
                    if (s != null) {
                        System.out.printf("%s | Need: $%.2f | Notes: %s%n",
                                s.getFullName(),
                                s.getFinancialNeedAmount(member.getStaffId(), member.getRole()),
                                s.getFinancialNeedNotes(member.getStaffId(), member.getRole()));
                    } else {
                        System.out.println("Student not found.");
                    }
                }
                case "5" -> generateSummaryReport();
                case "0" -> back = true;
                default -> System.out.println("Invalid choice.");
            }
        }
    }

    private void addScholarshipPrompt(Scanner scanner) {
        try {
            System.out.print("ID (e.g., SCH-04): ");
            String id = scanner.nextLine().trim().toUpperCase();
            System.out.print("Name: ");
            String name = scanner.nextLine().trim();
            System.out.print("Description: ");
            String desc = scanner.nextLine().trim();
            System.out.print("Min GPA: ");
            double gpa = Double.parseDouble(scanner.nextLine().trim());
            System.out.print("Min Credits: ");
            int credits = Integer.parseInt(scanner.nextLine().trim());
            System.out.print("Required Major (or ANY): ");
            String major = scanner.nextLine().trim();
            System.out.print("Required Classification (or ANY): ");
            String classification = scanner.nextLine().trim();
            System.out.print("Requires Financial Need? (true/false): ");
            boolean needReq = Boolean.parseBoolean(scanner.nextLine().trim());
            System.out.print("Deadline (YYYY-MM-DD): ");
            LocalDate deadline = LocalDate.parse(scanner.nextLine().trim());
            System.out.print("Total Funding ($): ");
            double total = Double.parseDouble(scanner.nextLine().trim());
            System.out.print("Award Amount ($): ");
            double award = Double.parseDouble(scanner.nextLine().trim());

            scholarships.put(id, new StandardScholarship(id, name, desc, gpa, credits,
                    major, classification, needReq, deadline, total, award));
            saveScholarships();
            System.out.println("Scholarship saved.");
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    public ScholarshipApplication submitApplication(Student student, String scholarshipId) {
        Scholarship sc = scholarships.get(scholarshipId);
        if (sc == null) {
            throw new IllegalArgumentException("Scholarship not found: " + scholarshipId);
        }
        for (ScholarshipApplication existing : applications) {
            if (existing.getStudentId().equals(student.getStudentId())
                    && existing.getScholarshipId().equals(scholarshipId)) {
                throw new IllegalStateException("Duplicate application blocked for " + scholarshipId);
            }
        }
        if (LocalDate.now().isAfter(sc.getDeadline())) {
            throw new IllegalStateException("Deadline passed for " + sc.getName());
        }

        String appId = "APP-" + (1001 + applications.size());
        ApplicationRecord app = new ApplicationRecord(
                appId, student.getStudentId(), scholarshipId, LocalDate.now(), "PENDING", "");
        app.submitApplication(sc);
        applications.add(app);
        saveApplications();
        return app;
    }

    public void reviewApplication(FacultyMember reviewer, String appId, boolean approve, String notes) {
        if (reviewer == null || (!"COORDINATOR".equalsIgnoreCase(reviewer.getRole())
                && !"ADMIN".equalsIgnoreCase(reviewer.getRole()))) {
            throw new SecurityException("Only authorized staff can review applications.");
        }

        ScholarshipApplication target = null;
        for (ScholarshipApplication app : applications) {
            if (app.getApplicationId().equals(appId)) {
                target = app;
                break;
            }
        }
        if (target == null) {
            throw new IllegalArgumentException("Application not found: " + appId);
        }
        if (!"PENDING".equalsIgnoreCase(target.getStatus())) {
            throw new IllegalStateException("Application already processed.");
        }

        Student student = students.get(target.getStudentId());
        Scholarship sc = scholarships.get(target.getScholarshipId());

        if (!approve) {
            target.updateApplicationStatus("REJECTED");
            target.setReviewerNotes(notes);
            saveApplications();
            return;
        }

        if (!sc.meetEligibility(student)) {
            target.updateApplicationStatus("REJECTED");
            target.setReviewerNotes("Ineligible: " + notes);
            saveApplications();
            throw new IllegalStateException("Student does not meet eligibility criteria.");
        }

        double awardAmount = sc.getAwardAmountPerStudent();
        if (!sc.hasSufficientFunds(awardAmount)) {
            throw new IllegalStateException("Insufficient funding remaining for " + sc.getName());
        }

        sc.deductFunding(awardAmount);
        target.updateApplicationStatus("APPROVED");
        target.setReviewerNotes(notes);

        String awardId = "AWD-" + (5001 + awards.size());
        awards.add(new ScholarshipAward(
                awardId, target.getApplicationId(), student.getStudentId(),
                sc.getScholarshipId(), awardAmount, LocalDate.now()));

        saveScholarships();
        saveApplications();
        saveAwards();
    }

    public void generateSummaryReport() {
        System.out.println("\n=== HBCU SCHOLARSHIP SUMMARY REPORT ===");
        double remainingTotal = 0;
        for (Scholarship sc : scholarships.values()) {
            remainingTotal += sc.getTotalAvailableFunding();
            System.out.printf("Scholarship %-8s | Award: $%.2f | Remaining: $%.2f%n",
                    sc.getScholarshipId(), sc.getAwardAmountPerStudent(), sc.getTotalAvailableFunding());
        }
        System.out.printf("Total Remaining Funding: $%.2f%n", remainingTotal);
        System.out.println("Total Applications: " + applications.size());

        double disbursedTotal = 0;
        for (ScholarshipAward aw : awards) {
            disbursedTotal += aw.getAmountAwarded();
            System.out.println(" - " + aw);
        }
        System.out.printf("Total Awarded Funds: $%.2f%n", disbursedTotal);
    }

    private void runRuleVerificationDemo() {
        Student s1 = students.get("STU101");
        Student s2 = students.get("STU102");
        FacultyMember coord = staff.get("COORD01");

        try {
            s2.getFinancialNeedAmount(s1.getStudentId(), "STUDENT");
        } catch (SecurityException ex) {
            System.out.println("[PASS] Confidentiality: " + ex.getMessage());
        }

        try {
            submitApplication(s1, "SCH-01");
            submitApplication(s1, "SCH-01");
        } catch (IllegalStateException ex) {
            System.out.println("[PASS] Duplicate Prevention: " + ex.getMessage());
        }

        try {
            ScholarshipApplication a1 = submitApplication(s1, "SCH-03");
            reviewApplication(coord, a1.getApplicationId(), true, "Approved");
            ScholarshipApplication a2 = submitApplication(s2, "SCH-03");
            reviewApplication(coord, a2.getApplicationId(), true, "Over cap test");
        } catch (IllegalStateException ex) {
            System.out.println("[PASS] Funding Cap: " + ex.getMessage());
        }
    }

    private void seedInitialData() {
        staff.putIfAbsent("ADMIN01", new SystemAdministrator("ADMIN01", "Andre Davis", "adavis@hbcu.edu"));
        staff.putIfAbsent("COORD01", new ScholarshipCoordinator("COORD01", "Dr. Evelyn Brooks", "ebrooks@hbcu.edu"));

        if (!students.containsKey("STU101")) {
            students.put("STU101", new Student("STU101", "Stephan Grant", "sgrant@hbcu.edu",
                    "Computer Science", 3.85, 72, "Junior", 8500.00, "Pell-eligible"));
        }
        if (!students.containsKey("STU102")) {
            students.put("STU102", new Student("STU102", "Brayden Pullins", "bpullins@hbcu.edu",
                    "Computer Science", 3.40, 45, "Sophomore", 5200.00, "Work-study"));
        }
        saveStudents();

        if (scholarships.isEmpty()) {
            scholarships.put("SCH-01", new StandardScholarship(
                    "SCH-01", "Founders Legacy Presidential Award",
                    "Merit and need-based support for Juniors.",
                    3.50, 60, "ANY", "Junior", true,
                    LocalDate.now().plusMonths(2), 25000.00, 5000.00));
            scholarships.put("SCH-02", new StandardScholarship(
                    "SCH-02", "HBCU Future Innovators STEM Grant",
                    "Supports CS majors with financial need.",
                    3.00, 30, "Computer Science", "ANY", true,
                    LocalDate.now().plusMonths(3), 15000.00, 2500.00));
            scholarships.put("SCH-03", new StandardScholarship(
                    "SCH-03", "Thurgood Marshall Leadership Fellowship",
                    "Single-award leadership grant.",
                    3.20, 30, "ANY", "ANY", false,
                    LocalDate.now().plusMonths(1), 3000.00, 3000.00));
            saveScholarships();
        }
    }

    private void saveStudents() {
        try (PrintWriter out = new PrintWriter(new FileWriter(STUDENTS_FILE))) {
            out.println("id,name,email,major,gpa,credits,classification,need,notes");
            for (Student s : students.values()) {
                out.printf("%s,%s,%s,%s,%.2f,%d,%s,%.2f,%s%n",
                        clean(s.getStudentId()), clean(s.getFullName()), clean(s.getEmail()),
                        clean(s.getMajor()), s.getGpa(), s.getCompletedCreditHours(),
                        clean(s.getClassification()), s.getRawFinancialNeedAmount(),
                        clean(s.getRawFinancialNeedNotes()));
            }
        } catch (IOException e) {
            System.err.println("Error saving students: " + e.getMessage());
        }
    }

    private void saveScholarships() {
        try (PrintWriter out = new PrintWriter(new FileWriter(SCHOLARSHIPS_FILE))) {
            out.println("id,name,desc,minGpa,minCredits,major,classification,needReq,deadline,funding,award");
            for (Scholarship sc : scholarships.values()) {
                out.printf("%s,%s,%s,%.2f,%d,%s,%s,%b,%s,%.2f,%.2f%n",
                        clean(sc.getScholarshipId()), clean(sc.getName()), clean(sc.getDescription()),
                        sc.getMinGpa(), sc.getMinCreditHours(), clean(sc.getRequiredMajor()),
                        clean(sc.getRequiredClassification()), sc.isRequiresFinancialNeed(),
                        sc.getDeadline(), sc.getTotalAvailableFunding(), sc.getAwardAmountPerStudent());
            }
        } catch (IOException e) {
            System.err.println("Error saving scholarships: " + e.getMessage());
        }
    }

    private void saveApplications() {
        try (PrintWriter out = new PrintWriter(new FileWriter(APPLICATIONS_FILE))) {
            out.println("appId,studentId,scholarshipId,date,status,notes");
            for (ScholarshipApplication app : applications) {
                out.printf("%s,%s,%s,%s,%s,%s%n",
                        clean(app.getApplicationId()), clean(app.getStudentId()),
                        clean(app.getScholarshipId()), app.getSubmissionDate(),
                        clean(app.getStatus()), clean(app.getReviewerNotes()));
            }
        } catch (IOException e) {
            System.err.println("Error saving applications: " + e.getMessage());
        }
    }

    private void saveAwards() {
        try (PrintWriter out = new PrintWriter(new FileWriter(AWARDS_FILE))) {
            out.println("awardId,appId,studentId,scholarshipId,amount,date");
            for (ScholarshipAward aw : awards) {
                out.printf("%s,%s,%s,%s,%.2f,%s%n",
                        clean(aw.getAwardId()), clean(aw.getApplicationId()),
                        clean(aw.getStudentId()), clean(aw.getScholarshipId()),
                        aw.getAmountAwarded(), aw.getAwardDate());
            }
        } catch (IOException e) {
            System.err.println("Error saving awards: " + e.getMessage());
        }
    }

    private void loadAll() {
        if (Files.exists(Paths.get(STUDENTS_FILE))) {
            try (BufferedReader br = new BufferedReader(new FileReader(STUDENTS_FILE))) {
                br.readLine();
                String line;
                while ((line = br.readLine()) != null) {
                    String[] p = line.split(",", -1);
                    if (p.length >= 9) {
                        students.put(p[0], new Student(p[0], p[1], p[2], p[3],
                                Double.parseDouble(p[4]), Integer.parseInt(p[5]),
                                p[6], Double.parseDouble(p[7]), p[8]));
                    }
                }
            } catch (IOException e) {
                System.err.println("Error loading students: " + e.getMessage());
            }
        }

        if (Files.exists(Paths.get(SCHOLARSHIPS_FILE))) {
            try (BufferedReader br = new BufferedReader(new FileReader(SCHOLARSHIPS_FILE))) {
                br.readLine();
                String line;
                while ((line = br.readLine()) != null) {
                    String[] p = line.split(",", -1);
                    if (p.length >= 11) {
                        scholarships.put(p[0], new StandardScholarship(p[0], p[1], p[2],
                                Double.parseDouble(p[3]), Integer.parseInt(p[4]), p[5], p[6],
                                Boolean.parseBoolean(p[7]), LocalDate.parse(p[8]),
                                Double.parseDouble(p[9]), Double.parseDouble(p[10])));
                    }
                }
            } catch (IOException e) {
                System.err.println("Error loading scholarships: " + e.getMessage());
            }
        }

        if (Files.exists(Paths.get(APPLICATIONS_FILE))) {
            try (BufferedReader br = new BufferedReader(new FileReader(APPLICATIONS_FILE))) {
                br.readLine();
                String line;
                while ((line = br.readLine()) != null) {
                    String[] p = line.split(",", -1);
                    if (p.length >= 6) {
                        applications.add(new ApplicationRecord(p[0], p[1], p[2],
                                LocalDate.parse(p[3]), p[4], p[5]));
                    }
                }
            } catch (IOException e) {
                System.err.println("Error loading applications: " + e.getMessage());
            }
        }

        if (Files.exists(Paths.get(AWARDS_FILE))) {
            try (BufferedReader br = new BufferedReader(new FileReader(AWARDS_FILE))) {
                br.readLine();
                String line;
                while ((line = br.readLine()) != null) {
                    String[] p = line.split(",", -1);
                    if (p.length >= 6) {
                        awards.add(new ScholarshipAward(p[0], p[1], p[2], p[3],
                                Double.parseDouble(p[4]), LocalDate.parse(p[5])));
                    }
                }
            } catch (IOException e) {
                System.err.println("Error loading awards: " + e.getMessage());
            }
        }
    }

    private String clean(String s) {
        return s == null ? "" : s.replace(",", ";");
    }
}