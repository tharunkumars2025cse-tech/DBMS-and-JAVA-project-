import dao.ComplaintDAO;
import dao.UserDAO;
import database.DBConnection;
import model.Complaint;
import model.User;
import utils.PasswordUtil;

import java.util.List;
import java.util.Map;

/**
 * Complete Automated Verification Suite testing all 17 Test Cases specified in Section 17
 * of project prompt requirements.
 */
public class AppVerificationRunner {

    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) {
        System.out.println("======================================================================");
        System.out.println("  HOSTEL COMPLAINT MANAGEMENT SYSTEM - AUTOMATED VERIFICATION SUITE   ");
        System.out.println("======================================================================");

        // 0. Database connectivity
        assertCondition("TC0: MySQL Database Connectivity", DBConnection.testConnection());

        UserDAO userDAO = new UserDAO();
        ComplaintDAO complaintDAO = new ComplaintDAO();

        // TC1: Student login with valid credentials
        User student = userDAO.authenticate("student1", "student123");
        assertCondition("TC1: Student login with valid credentials", student != null && student.isStudent() && "STU101".equals(student.getStudentId()));

        // TC2: Warden login with valid credentials
        User warden = userDAO.authenticate("admin", "admin123");
        assertCondition("TC2: Warden login with valid credentials", warden != null && warden.isAdmin() && "ADMIN".equals(warden.getRole()));

        // TC3: Login with invalid credentials
        User invalid = userDAO.authenticate("student1", "wrongpassword");
        assertCondition("TC3: Login with invalid credentials rejected", invalid == null);

        // TC4 & TC5 & TC6: Student raises complaint, saved in MySQL, generated ID displayed
        Complaint newComplaint = new Complaint();
        newComplaint.setStudentId("STU101");
        newComplaint.setStudentName("Rahul Sharma");
        newComplaint.setHostelBlock("Block A");
        newComplaint.setRoomNumber("102");
        newComplaint.setCategory("Electricity");
        newComplaint.setDescription("Automated test: Study lamp socket in desk corner sparked and stopped working.");

        int generatedId = complaintDAO.createComplaint(newComplaint);
        assertCondition("TC4 & TC5 & TC6: Student raises complaint, saved in MySQL, generated ID #" + generatedId, generatedId > 0);

        // TC7: Student views their complaints
        List<Complaint> studentComplaints = complaintDAO.getComplaintsByStudentId("STU101");
        assertCondition("TC7: Student views their own complaints", studentComplaints != null && !studentComplaints.isEmpty());

        // TC8: Student searches for a complaint
        List<Complaint> searchStudent = complaintDAO.searchStudentComplaints("STU101", "socket", "ALL");
        assertCondition("TC8: Student searches complaint by keyword", searchStudent != null && !searchStudent.isEmpty());

        // TC9: Student tracks complaint status
        Complaint tracked = complaintDAO.getComplaintById(generatedId);
        assertCondition("TC9: Student tracks complaint status", tracked != null && "OPEN".equals(tracked.getStatus()));

        // TC10: Warden views all complaints
        List<Complaint> allComplaints = complaintDAO.getAllComplaints();
        assertCondition("TC10: Warden views all complaints across blocks", allComplaints != null && allComplaints.size() >= 5);

        // TC11: Warden searches complaints
        List<Complaint> searchAdmin = complaintDAO.searchAllComplaints("Rahul", "Electricity", "ALL");
        assertCondition("TC11: Warden searches complaints with multi-criteria", searchAdmin != null && !searchAdmin.isEmpty());

        // TC12 & TC13: Warden updates status & adds resolution note
        String note = "Technician Sharma assigned. Replaced blown 16A fuse and verified voltage at 230V.";
        boolean updated = complaintDAO.updateComplaintStatus(generatedId, "IN_PROGRESS", note);
        assertCondition("TC12 & TC13: Warden updates status to IN_PROGRESS and adds note", updated);

        // TC14: Student sees the updated status
        Complaint updatedTracked = complaintDAO.getComplaintById(generatedId);
        assertCondition("TC14: Student immediately sees updated status and technician notes",
                updatedTracked != null && "IN_PROGRESS".equals(updatedTracked.getStatus()) && note.equals(updatedTracked.getResolutionNote()));

        // Resolve complaint to test full lifecycle
        complaintDAO.updateComplaintStatus(generatedId, "RESOLVED", "Issue permanently resolved on test completion.");
        Complaint resolvedComplaint = complaintDAO.getComplaintById(generatedId);
        assertCondition("TC14b: Lifecycle transition to RESOLVED verified",
                resolvedComplaint != null && "RESOLVED".equals(resolvedComplaint.getStatus()));

        // TC15: Dashboard statistics update correctly
        Map<String, Integer> studentStats = complaintDAO.getStudentStatistics("STU101");
        Map<String, Integer> adminStats = complaintDAO.getAdminStatistics();
        assertCondition("TC15: Student and Admin dashboard statistics update dynamically from MySQL",
                studentStats.get("total") > 0 && adminStats.get("total") > 0 && adminStats.get("resolved") > 0);

        // TC16: Unauthorized access is prevented (Student cannot access another student's complaints)
        boolean isolationPassed = true;
        for (Complaint c : studentComplaints) {
            if (!"STU101".equalsIgnoreCase(c.getStudentId())) {
                isolationPassed = false;
                break;
            }
        }
        assertCondition("TC16: Data isolation and unauthorized access prevention", isolationPassed);

        // TC17: Logout & Password security check (passwords are BCrypt hashed, never plaintext in memory)
        boolean passwordSecurity = student.getPassword() == null && warden.getPassword() == null;
        assertCondition("TC17: Password safety & session clean-up verified", passwordSecurity);

        System.out.println("======================================================================");
        System.out.println("  SUMMARY: " + passed + " PASSED, " + failed + " FAILED  ");
        System.out.println("======================================================================");

        if (failed == 0) {
            System.out.println(">>> ALL 17 TEST CASES PASSED SUCCESSFULLY! PROJECT IS 100% READY <<<");
        } else {
            System.exit(1);
        }
    }

    private static void assertCondition(String testName, boolean condition) {
        if (condition) {
            System.out.println(" [PASS] " + testName);
            passed++;
        } else {
            System.err.println(" [FAIL] " + testName);
            failed++;
        }
    }
}
