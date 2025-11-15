
package Main;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import javax.swing.table.DefaultTableModel;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.text.DecimalFormat;
import java.util.ArrayList;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;


public class Home extends javax.swing.JFrame {
 Connection conn = new Database.db_conn().conn();
    DefaultTableModel coursetable;
    DefaultTableModel studenttable;
    String sTable;
    String Course;
    String Year;
    String description;
    
    
    private java.util.Stack<String> enrollmentStack = new java.util.Stack<>();
    public static Home homeInstance;


public void setLoggedInUsername(String username, String role) {
    if (username_label != null) {
        username_label.setText("Welcome, " + username);
    }
    
    
    if (manageStaffBTN != null) {
        if ("Admin".equals(role)) {
            manageStaffBTN.setVisible(true);
        } else {
            manageStaffBTN.setVisible(false);
        }
    }
}
  
private void logout() {
    int confirm = JOptionPane.showConfirmDialog(this,
        "Are you sure you want to logout?",
        "Confirm Logout",
        JOptionPane.YES_NO_OPTION,
        JOptionPane.QUESTION_MESSAGE);
    
    if (confirm == JOptionPane.YES_OPTION) {
       
        this.dispose();
        
        
        Login login = new Login();
        login.setVisible(true);
    }
}


private void openStaffManagement() {
    staff_management staffDialog = new staff_management(this, true);
    staffDialog.setVisible(true);
}


 public void loadCourses() {
    try {
        String sql = "SELECT course_code, course_name, instructor, capacity, schedule, date_created FROM courses";
        PreparedStatement pst = conn.prepareStatement(sql);
        ResultSet rs = pst.executeQuery();

        DefaultTableModel model = (DefaultTableModel) courseTABLE.getModel();
        model.setRowCount(0);

        while (rs.next()) {
            model.addRow(new Object[]{
                rs.getString("course_code"),
                rs.getString("course_name"),
                rs.getString("instructor"),
                rs.getInt("capacity"),
                rs.getString("schedule"),
                rs.getString("date_created")
            });
        }

        rs.close();
        pst.close();

    } catch (Exception e) {
        JOptionPane.showMessageDialog(this, "Error loading courses: " + e.getMessage());
    }
}
 
 ///////////////////////////////////////////////////////////////////////////////////////////////
 public void loadCourseCatalog() {
    try {
        String sql = "SELECT course_code, course_name FROM courses";
        PreparedStatement pst = conn.prepareStatement(sql);
        ResultSet rs = pst.executeQuery();

        DefaultTableModel model = (DefaultTableModel) DispalyAllCourseTable.getModel();
        model.setRowCount(0);

        while (rs.next()) {
            model.addRow(new Object[]{
                rs.getString("course_code"),
                rs.getString("course_name")
            });
        }

        rs.close();
        pst.close();

    } catch (Exception e) {
        JOptionPane.showMessageDialog(this, "Error loading course catalog: " + e.getMessage());
    }
}
 
 /////////////////////////////////////////////////////////////////////////////////////////////
 public void searchCatalog(String searchText) {
    try {
        String sql = "SELECT course_code, course_name FROM courses " +
                     "WHERE course_code = ? OR course_name LIKE ?";
        PreparedStatement pst = conn.prepareStatement(sql);
        pst.setString(1, searchText);
        pst.setString(2, "%" + searchText + "%");
        ResultSet rs = pst.executeQuery();

        DefaultTableModel model = (DefaultTableModel) DispalyAllCourseTable.getModel();
        model.setRowCount(0);

        while (rs.next()) {
            model.addRow(new Object[]{
                rs.getString("course_code"),
                rs.getString("course_name")
            });
        }

        rs.close();
        pst.close();

    } catch (Exception e) {
        JOptionPane.showMessageDialog(this, "Error searching catalog: " + e.getMessage());
    }
}
 
 ////////////////////////////////////////////////////////////////////////////////////////////
 public void sortCourses() {
    String sortOption = course_sortby.getSelectedItem().toString();

    String sql = "";

    switch (sortOption) {
        case "Course Code":
            sql = "SELECT * FROM courses ORDER BY course_code ASC";
            break;

        case "Course Name":
            sql = "SELECT * FROM courses ORDER BY course_name ASC";
            break;

        case "Capacity":
            sql = "SELECT * FROM courses ORDER BY capacity ASC";
            break;

        default:
            loadCourses(); 
            return;
    }

    try {
        PreparedStatement pst = conn.prepareStatement(sql);
        ResultSet rs = pst.executeQuery();

        DefaultTableModel model = (DefaultTableModel) courseTABLE.getModel();
        model.setRowCount(0);

        while (rs.next()) {
            model.addRow(new Object[]{
                rs.getString("course_code"),
                rs.getString("course_name"),
                rs.getString("instructor"),
                rs.getInt("capacity"),
                rs.getString("schedule"),
                rs.getString("date_created")
            });
        }

        rs.close();
        pst.close();

    } catch (Exception e) {
        JOptionPane.showMessageDialog(this, "❌ Error sorting courses: " + e.getMessage());
    }
}

 ////////////////////////////////////////////////////////////////////////////////////////////
public void loadStudents() {
    try {
        String sql = "SELECT * FROM students ORDER BY student_id ASC";
        PreparedStatement pst = conn.prepareStatement(sql);
        ResultSet rs = pst.executeQuery();

        DefaultTableModel model = (DefaultTableModel) studentTable.getModel();
        model.setRowCount(0);

        while (rs.next()) {
            model.addRow(new Object[]{
                rs.getInt("student_id"),
                rs.getString("full_name"),
                rs.getString("program"),
                rs.getString("year_level"),
                rs.getString("date_registered")
            });
        }

        pst.close();
        rs.close();

    } catch (Exception e) {
        JOptionPane.showMessageDialog(this, "Error loading students: " + e.getMessage());
    }
}

///////////////////////////////////////////////////////////////////////////////////////////////
public void enrollStudentPopup() {
  
    int row = studentTable.getSelectedRow();
    if (row == -1) {
        JOptionPane.showMessageDialog(this, "Please select a student first!");
        return;
    }

    String studentID = studentTable.getValueAt(row, 0).toString();
    String fullName = studentTable.getValueAt(row, 1).toString();

    try {
        
        PreparedStatement pst = conn.prepareStatement(
                "SELECT course_code, course_name FROM courses"
        );
        ResultSet rs = pst.executeQuery();

        ArrayList<String> courseList = new ArrayList<>();
        while (rs.next()) {
            courseList.add(rs.getString("course_code") + " - " + rs.getString("course_name"));
        }

        rs.close();
        pst.close();

        if (courseList.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No courses available!");
            return;
        }

       
        String selectedCourse = (String) JOptionPane.showInputDialog(
                this,
                "Enroll " + fullName + " in which course?",
                "Enroll Student",
                JOptionPane.QUESTION_MESSAGE,
                null,
                courseList.toArray(),
                courseList.get(0)
        );

        if (selectedCourse == null) return; 

        String courseCode = selectedCourse.split(" - ")[0];

       
        enrollStudentInCourse(studentID, courseCode);

      
        loadEnrollmentsTable();
        loadEnrollmentHistoryTable();

    } catch (Exception e) {
        JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
    }
}

/////////////////////////////////////////////////////////////////////////////////////////////////
public void enrollStudentInCourse(String studentID, String courseCode) {
    try {
       
        String checkEnrollment = "SELECT * FROM enrollments WHERE student_id=? AND course_code=?";
        PreparedStatement checkStmt = conn.prepareStatement(checkEnrollment);
        checkStmt.setString(1, studentID);
        checkStmt.setString(2, courseCode);
        ResultSet rs = checkStmt.executeQuery();
        
        if (rs.next()) {
            JOptionPane.showMessageDialog(this, "Student is already enrolled in this course!");
            checkStmt.close();
            return;
        }
        checkStmt.close();

      
        String capacitySql = "SELECT capacity, (SELECT COUNT(*) FROM enrollments WHERE course_code = ?) as current_enrollment " +
                           "FROM courses WHERE course_code = ?";
        PreparedStatement capacityStmt = conn.prepareStatement(capacitySql);
        capacityStmt.setString(1, courseCode);
        capacityStmt.setString(2, courseCode);
        ResultSet capacityRs = capacityStmt.executeQuery();
        
        if (capacityRs.next()) {
            int capacity = capacityRs.getInt("capacity");
            //int currentEnrollment = capacityRs.getInt("current_enrollment");
            
           if (capacity > 0) {
               
                String enrollSql = "INSERT INTO enrollments (student_id, course_code) VALUES (?, ?)";
                PreparedStatement enrollStmt = conn.prepareStatement(enrollSql);
                enrollStmt.setString(1, studentID);
                enrollStmt.setString(2, courseCode);
                enrollStmt.executeUpdate();
                enrollStmt.close();

               
                String updateCapacitySql = "UPDATE courses SET capacity = capacity - 1 WHERE course_code = ?";
                PreparedStatement updateStmt = conn.prepareStatement(updateCapacitySql);
                updateStmt.setString(1, courseCode);
                updateStmt.executeUpdate();
                updateStmt.close();

                
                String historySql = "INSERT INTO enrollment_history (student_id, course_code, action_type) VALUES (?, ?, 'ENROLL')";
                PreparedStatement historyStmt = conn.prepareStatement(historySql);
                historyStmt.setString(1, studentID);
                historyStmt.setString(2, courseCode);
                historyStmt.executeUpdate();
                historyStmt.close();

             
                enrollmentStack.push(studentID + "|" + courseCode + "|ENROLL");
                
                JOptionPane.showMessageDialog(this, "Student enrolled successfully!");
                
            } else {
              
                addToWaitlist(studentID, courseCode);
                JOptionPane.showMessageDialog(this, "Course is full! Student added to waitlist.");
            }
        }
        
        capacityRs.close();
        capacityStmt.close();

      
        loadEnrollmentsTable();
        loadEnrollmentHistoryTable();
        loadCourses(); 

    } catch (Exception e) {
        JOptionPane.showMessageDialog(this, "Error enrolling student: " + e.getMessage());
    }
}

/////////////////////////////////////////////////////////////////////////////////////////////////
public void loadEnrollmentsTable() {
    try {
        String sql = "SELECT e.student_id, s.full_name, " +
                     "GROUP_CONCAT(CONCAT(e.course_code, ' - ', c.course_name) SEPARATOR ', ') as enrolled_courses, " +
                     "MAX(e.date_enrolled) as last_enrolled " +
                     "FROM enrollments e " +
                     "JOIN students s ON e.student_id = s.student_id " +
                     "JOIN courses c ON e.course_code = c.course_code " +
                     "GROUP BY e.student_id, s.full_name " +
                     "ORDER BY e.student_id";

        PreparedStatement pst = conn.prepareStatement(sql);
        ResultSet rs = pst.executeQuery();

        DefaultTableModel model = (DefaultTableModel) jTableEnrollments.getModel();
        model.setRowCount(0);

        while (rs.next()) {
            model.addRow(new Object[]{
                rs.getString("student_id"),
                rs.getString("full_name"),
                rs.getString("enrolled_courses"),
                rs.getString("last_enrolled")
            });
        }

        rs.close();
        pst.close();

    } catch (Exception e) {
        JOptionPane.showMessageDialog(this, "Error loading enrollments: " + e.getMessage());
    }
}

//////////////////////////////////////////////////////////////////////////////////////////////////
public void loadEnrollmentHistoryTable() {
    try {
        String sql = "SELECT h.student_id, s.full_name, h.course_code, c.course_name, h.action_type, h.action_time " +
                     "FROM enrollment_history h " +
                     "JOIN students s ON h.student_id = s.student_id " +
                     "JOIN courses c ON h.course_code = c.course_code";

        PreparedStatement pst = conn.prepareStatement(sql);
        ResultSet rs = pst.executeQuery();

        DefaultTableModel model = (DefaultTableModel) jtableHistory.getModel();
        model.setRowCount(0);

        while (rs.next()) {
            model.addRow(new Object[]{
                rs.getString("student_id"),
                rs.getString("full_name"),
                rs.getString("course_code"),
                rs.getString("course_name"),
                rs.getString("action_type"),
                rs.getString("action_time")
            });
        }

        rs.close();
        pst.close();

    } catch (Exception e) {
        JOptionPane.showMessageDialog(this, "Error loading enrollment history: " + e.getMessage());
    }
}

///////////////////////////////////////////////////////////////////////////////////////////////////
public void dropStudentFromCourse() {
    // Check if user selected a student
    int row = jTableEnrollments.getSelectedRow();
    if (row == -1) {
        JOptionPane.showMessageDialog(this, "Please select a student to drop from courses!");
        return;
    }

    String studentID = jTableEnrollments.getValueAt(row, 0).toString();
    String studentName = jTableEnrollments.getValueAt(row, 1).toString();

    try {
        // Get all courses this student is enrolled in
        String getCoursesSql = "SELECT e.course_code, c.course_name FROM enrollments e " +
                             "JOIN courses c ON e.course_code = c.course_code " +
                             "WHERE e.student_id=?";
        PreparedStatement getCoursesStmt = conn.prepareStatement(getCoursesSql);
        getCoursesStmt.setString(1, studentID);
        ResultSet coursesRs = getCoursesStmt.executeQuery();

        ArrayList<String> courseList = new ArrayList<>();
        while (coursesRs.next()) {
            courseList.add(coursesRs.getString("course_code") + " - " + coursesRs.getString("course_name"));
        }
        coursesRs.close();
        getCoursesStmt.close();

        if (courseList.isEmpty()) {
            JOptionPane.showMessageDialog(this, "This student is not enrolled in any courses!");
            return;
        }

        
        String selectedCourse = (String) JOptionPane.showInputDialog(
            this,
            "Drop " + studentName + " from which course?",
            "Drop Student from Course",
            JOptionPane.QUESTION_MESSAGE,
            null,
            courseList.toArray(),
            courseList.get(0)
        );

        if (selectedCourse == null) return; // user cancelled

        String courseCode = selectedCourse.split(" - ")[0];

       
        int confirm = JOptionPane.showConfirmDialog(this,
            "Are you sure you want to drop " + studentName + 
            " from course " + selectedCourse + "?",
            "Confirm Drop", JOptionPane.YES_NO_OPTION);

        if (confirm != JOptionPane.YES_OPTION) return;

        
        String deleteSql = "DELETE FROM enrollments WHERE student_id=? AND course_code=?";
        PreparedStatement deleteStmt = conn.prepareStatement(deleteSql);
        deleteStmt.setString(1, studentID);
        deleteStmt.setString(2, courseCode);
        deleteStmt.executeUpdate();
        deleteStmt.close();

        
        String updateCapacitySql = "UPDATE courses SET capacity = capacity + 1 WHERE course_code = ?";
        PreparedStatement updateStmt = conn.prepareStatement(updateCapacitySql);
        updateStmt.setString(1, courseCode);
        updateStmt.executeUpdate();
        updateStmt.close();

        
        String historySql = "INSERT INTO enrollment_history (student_id, course_code, action_type) VALUES (?, ?, 'DROP')";
        PreparedStatement historyStmt = conn.prepareStatement(historySql);
        historyStmt.setString(1, studentID);
        historyStmt.setString(2, courseCode);
        historyStmt.executeUpdate();
        historyStmt.close();

        // Push to stack for undo
        enrollmentStack.push(studentID + "|" + courseCode + "|DROP");

        JOptionPane.showMessageDialog(this, "Student dropped from course successfully!");

        
        loadEnrollmentsTable();
        loadEnrollmentHistoryTable();
        loadCourses();
        
        
        //processWaitlist();

    } catch (Exception e) {
        JOptionPane.showMessageDialog(this, "Error dropping student: " + e.getMessage());
    }
}

///////////////////////////////////////////////////////////////////////////////////////////////////
public void viewStudentSchedule() {
    
    int row = jTableEnrollments.getSelectedRow();
    if (row == -1) {
        JOptionPane.showMessageDialog(this, "Please select a student first!");
        return;
    }

    String studentID = jTableEnrollments.getValueAt(row, 0).toString();
    String studentName = jTableEnrollments.getValueAt(row, 1).toString();

    try {
       
        String sql = "SELECT c.course_code, c.course_name, c.schedule " +
                     "FROM enrollments e " +
                     "JOIN courses c ON e.course_code = c.course_code " +
                     "WHERE e.student_id = ? " +
                     "ORDER BY c.course_code";

        PreparedStatement pst = conn.prepareStatement(sql);
        pst.setString(1, studentID);
        ResultSet rs = pst.executeQuery();

        
        StringBuilder schedule = new StringBuilder();
        schedule.append("<html><b>Student: ").append(studentName).append(" (").append(studentID).append(")</b><br><br>");
        schedule.append("<b>Enrolled Courses:</b><br>");

        int courseCount = 0;
        while (rs.next()) {
            courseCount++;
            schedule.append("• ").append(rs.getString("course_code"))
                   .append(" - ").append(rs.getString("course_name"))
                   .append(" (").append(rs.getString("schedule")).append(")<br>");
        }

        if (courseCount == 0) {
            schedule.append("No courses enrolled.");
        } else {
            schedule.append("<br><b>Total Courses: ").append(courseCount).append("</b>");
        }

        schedule.append("</html>");

        rs.close();
        pst.close();

        
        JOptionPane.showMessageDialog(this, schedule.toString(), 
                                    "Student Schedule", JOptionPane.INFORMATION_MESSAGE);

    } catch (Exception e) {
        JOptionPane.showMessageDialog(this, "Error loading student schedule: " + e.getMessage());
    }
}

//////////////////////////////////////////////////////////////////////////////////////////////////
public void addToWaitlist(String studentID, String courseCode) {
    try {
        
        String checkWaitlist = "SELECT * FROM waitlist WHERE student_id=? AND course_code=?";
        PreparedStatement checkStmt = conn.prepareStatement(checkWaitlist);
        checkStmt.setString(1, studentID);
        checkStmt.setString(2, courseCode);
        ResultSet rs = checkStmt.executeQuery();
        
        if (!rs.next()) {
            
            String waitlistSql = "INSERT INTO waitlist (student_id, course_code) VALUES (?, ?)";
            PreparedStatement waitlistStmt = conn.prepareStatement(waitlistSql);
            waitlistStmt.setString(1, studentID);
            waitlistStmt.setString(2, courseCode);
            waitlistStmt.executeUpdate();
            waitlistStmt.close();
            
           
            String historySql = "INSERT INTO enrollment_history (student_id, course_code, action_type) VALUES (?, ?, 'WAITLIST')";
            PreparedStatement historyStmt = conn.prepareStatement(historySql);
            historyStmt.setString(1, studentID);
            historyStmt.setString(2, courseCode);
            historyStmt.executeUpdate();
            historyStmt.close();
        } else {
            JOptionPane.showMessageDialog(this, "Student is already in the waitlist for this course!");
        }
        
        rs.close();
        checkStmt.close();
        
    } catch (Exception e) {
        JOptionPane.showMessageDialog(this, "Error adding to waitlist: " + e.getMessage());
    }
}

/////////////////////////////////////////////Using Queue First in First Out//////////////////////////////////////////////////////
public void processWaitlist() {
    
    if (wailistTable.getRowCount() == 0) {
        JOptionPane.showMessageDialog(this, 
            "Waitlist is empty! There are no students in the waitlist to process.",
            "Empty Waitlist", 
            JOptionPane.WARNING_MESSAGE);
        return;
    }
    
    try {
        String waitlistSql = "SELECT w.id, w.student_id, w.course_code, s.full_name, c.course_name " +
                           "FROM waitlist w " +
                           "JOIN students s ON w.student_id = s.student_id " +
                           "JOIN courses c ON w.course_code = c.course_code " +
                           "ORDER BY w.date_added ASC"; // FIFO queue
                           
        PreparedStatement waitlistStmt = conn.prepareStatement(waitlistSql);
        ResultSet waitlistRs = waitlistStmt.executeQuery();
        
        int enrolledCount = 0;
        
        while (waitlistRs.next()) {
            String studentID = waitlistRs.getString("student_id");
            String courseCode = waitlistRs.getString("course_code");
            String studentName = waitlistRs.getString("full_name");
            int waitlistId = waitlistRs.getInt("id");
            
            if (checkCourseAvailability(courseCode)) {
                enrollStudentFromWaitlist(studentID, courseCode, waitlistId);
                enrolledCount++;
            }
        }
        
        waitlistRs.close();
        waitlistStmt.close();
        
        if (enrolledCount > 0) {
            JOptionPane.showMessageDialog(this, enrolledCount + " students enrolled from waitlist!");
            loadWaitlistTable();
            loadEnrollmentsTable();
            loadCourses();
        } else {
            JOptionPane.showMessageDialog(this, "No students could be enrolled from waitlist - courses still full.");
        }
        
    } catch (Exception e) {
        JOptionPane.showMessageDialog(this, "Error processing waitlist: " + e.getMessage());
    }
}

/////////////////////////////////////////////Using Stack push////////////////////////////////////////////////////////
private void enrollStudentFromWaitlist(String studentID, String courseCode, int waitlistId) {
    try {
        
        String removeWaitlistSql = "DELETE FROM waitlist WHERE id = ?";
        PreparedStatement removeStmt = conn.prepareStatement(removeWaitlistSql);
        removeStmt.setInt(1, waitlistId);
        removeStmt.executeUpdate();
        removeStmt.close();
        
       
        String enrollSql = "INSERT INTO enrollments (student_id, course_code) VALUES (?, ?)";
        PreparedStatement enrollStmt = conn.prepareStatement(enrollSql);
        enrollStmt.setString(1, studentID);
        enrollStmt.setString(2, courseCode);
        enrollStmt.executeUpdate();
        enrollStmt.close();
        
       
        String updateCapacitySql = "UPDATE courses SET capacity = capacity - 1 WHERE course_code = ?";
        PreparedStatement updateStmt = conn.prepareStatement(updateCapacitySql);
        updateStmt.setString(1, courseCode);
        updateStmt.executeUpdate();
        updateStmt.close();
        
        
        String historySql = "INSERT INTO enrollment_history (student_id, course_code, action_type) VALUES (?, ?, 'ENROLL_FROM_WAITLIST')";
        PreparedStatement historyStmt = conn.prepareStatement(historySql);
        historyStmt.setString(1, studentID);
        historyStmt.setString(2, courseCode);
        historyStmt.executeUpdate();
        historyStmt.close();
        
        
        enrollmentStack.push(studentID + "|" + courseCode + "|ENROLL_FROM_WAITLIST");
        
    } catch (Exception e) {
        JOptionPane.showMessageDialog(this, "Error enrolling from waitlist: " + e.getMessage());
    }
}

///////////////////////////////////////////////////////////////////////////////////////////////////
public void loadWaitlistTable() {
    try {
        String sql = "SELECT w.id, w.course_code, c.course_name, w.student_id, s.full_name, w.date_added " +
                     "FROM waitlist w " +
                     "JOIN students s ON w.student_id = s.student_id " +
                     "JOIN courses c ON w.course_code = c.course_code " +
                     "ORDER BY w.date_added ASC";
                     
        PreparedStatement pst = conn.prepareStatement(sql);
        ResultSet rs = pst.executeQuery();

        DefaultTableModel model = (DefaultTableModel) wailistTable.getModel();
        model.setRowCount(0);

        while (rs.next()) {
            model.addRow(new Object[]{
                rs.getString("course_code"),
                rs.getString("course_name"),
                rs.getString("student_id"),
                rs.getString("full_name"),
                rs.getString("date_added")
            });
        }

        rs.close();
        pst.close();

    } catch (Exception e) {
        JOptionPane.showMessageDialog(this, "Error loading waitlist: " + e.getMessage());
    }
}

////////////////////////////////////////////////////////////////////////////////////////////////////
public void viewCourseRoster() {
    try {
        
        int row = courseTABLE.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select a course first!");
            return;
        }

        String courseCode = courseTABLE.getValueAt(row, 0).toString();
        String courseName = courseTABLE.getValueAt(row, 1).toString();

    
        String sql = "SELECT e.student_id, s.full_name, s.program, s.year_level, e.date_enrolled " +
                     "FROM enrollments e " +
                     "JOIN students s ON e.student_id = s.student_id " +
                     "WHERE e.course_code = ? " +
                     "ORDER BY e.date_enrolled";
                     
        PreparedStatement pst = conn.prepareStatement(sql);
        pst.setString(1, courseCode);
        ResultSet rs = pst.executeQuery();

       
        JDialog rosterDialog = new JDialog(this, "Course Roster: " + courseName, true);
        rosterDialog.setLayout(new BorderLayout());
        rosterDialog.setSize(600, 400);
        rosterDialog.setLocationRelativeTo(this);

     
        DefaultTableModel model = new DefaultTableModel();
        model.addColumn("Student ID");
        model.addColumn("Full Name");
        model.addColumn("Program");
        model.addColumn("Year Level");
        model.addColumn("Date Enrolled");

        int studentCount = 0;
        while (rs.next()) {
            studentCount++;
            model.addRow(new Object[]{
                rs.getString("student_id"),
                rs.getString("full_name"),
                rs.getString("program"),
                rs.getString("year_level"),
                rs.getString("date_enrolled")
            });
        }

        JTable rosterTable = new JTable(model);
        JScrollPane scrollPane = new JScrollPane(rosterTable);

      
        JPanel infoPanel = new JPanel(new FlowLayout());
        infoPanel.add(new JLabel("Course: " + courseName + " (" + courseCode + ")"));
        infoPanel.add(new JLabel("Total Students: " + studentCount));

        
        JPanel buttonPanel = new JPanel();
        JButton closeButton = new JButton("Close");
        closeButton.addActionListener(e -> rosterDialog.dispose());
        buttonPanel.add(closeButton);

        
        rosterDialog.add(infoPanel, BorderLayout.NORTH);
        rosterDialog.add(scrollPane, BorderLayout.CENTER);
        rosterDialog.add(buttonPanel, BorderLayout.SOUTH);

        rs.close();
        pst.close();

        rosterDialog.setVisible(true);

    } catch (Exception e) {
        JOptionPane.showMessageDialog(this, "Error loading course roster: " + e.getMessage());
    }
}

/////////////////////////////////////////////////////////////////////////////////////////////////////
public boolean checkCourseAvailability(String courseCode) {
    try {
        String sql = "SELECT capacity, (SELECT COUNT(*) FROM enrollments WHERE course_code = ?) as current_enrollment " +
                     "FROM courses WHERE course_code = ?";
        PreparedStatement pst = conn.prepareStatement(sql);
        pst.setString(1, courseCode);
        pst.setString(2, courseCode);
        ResultSet rs = pst.executeQuery();
        
        if (rs.next()) {
            int capacity = rs.getInt("capacity");
            int currentEnrollment = rs.getInt("current_enrollment");
           
           boolean available = capacity > 0;
            
            rs.close();
            pst.close();
            return available;
        }
        
        rs.close();
        pst.close();
        return false;
        
    } catch (Exception e) {
        JOptionPane.showMessageDialog(this, "Error checking course availability: " + e.getMessage());
        return false;
    }
}
////////////////////////////////////////////Using Stack pop/////////////////////////////////////////////////////////
public void undoLastEnrollment() {
    if (enrollmentStack.isEmpty()) {
        JOptionPane.showMessageDialog(this, "No enrollment actions to undo!");
        return;
    }

    try {
        String lastAction = enrollmentStack.pop();
        String[] parts = lastAction.split("\\|");
        String studentID = parts[0];
        String courseCode = parts[1];
        String actionType = parts[2];

        switch (actionType) {
            case "ENROLL":
            case "ENROLL_FROM_WAITLIST":
             
                String deleteSql = "DELETE FROM enrollments WHERE student_id=? AND course_code=?";
                PreparedStatement deleteStmt = conn.prepareStatement(deleteSql);
                deleteStmt.setString(1, studentID);
                deleteStmt.setString(2, courseCode);
                deleteStmt.executeUpdate();
                deleteStmt.close();

                
                String increaseCapacitySql = "UPDATE courses SET capacity = capacity + 1 WHERE course_code = ?";
                PreparedStatement increaseStmt = conn.prepareStatement(increaseCapacitySql);
                increaseStmt.setString(1, courseCode);
                increaseStmt.executeUpdate();
                increaseStmt.close();

          
                String historySql = "INSERT INTO enrollment_history (student_id, course_code, action_type) VALUES (?, ?, 'UNDO_ENROLL')";
                PreparedStatement historyStmt = conn.prepareStatement(historySql);
                historyStmt.setString(1, studentID);
                historyStmt.setString(2, courseCode);
                historyStmt.executeUpdate();
                historyStmt.close();

                JOptionPane.showMessageDialog(this, "Last enrollment action undone!");
                break;

            case "DROP":
                
                String enrollSql = "INSERT INTO enrollments (student_id, course_code) VALUES (?, ?)";
                PreparedStatement enrollStmt = conn.prepareStatement(enrollSql);
                enrollStmt.setString(1, studentID);
                enrollStmt.setString(2, courseCode);
                enrollStmt.executeUpdate();
                enrollStmt.close();

                
                String decreaseCapacitySql = "UPDATE courses SET capacity = capacity - 1 WHERE course_code = ?";
                PreparedStatement decreaseStmt = conn.prepareStatement(decreaseCapacitySql);
                decreaseStmt.setString(1, courseCode);
                decreaseStmt.executeUpdate();
                decreaseStmt.close();

             
                String undoHistorySql = "INSERT INTO enrollment_history (student_id, course_code, action_type) VALUES (?, ?, 'UNDO_DROP')";
                PreparedStatement undoHistoryStmt = conn.prepareStatement(undoHistorySql);
                undoHistoryStmt.setString(1, studentID);
                undoHistoryStmt.setString(2, courseCode);
                undoHistoryStmt.executeUpdate();
                undoHistoryStmt.close();

                JOptionPane.showMessageDialog(this, "Last drop action undone!");
                break;
                
            case "WAITLIST":
                
                String removeWaitlistSql = "DELETE FROM waitlist WHERE student_id=? AND course_code=?";
                PreparedStatement removeWaitlistStmt = conn.prepareStatement(removeWaitlistSql);
                removeWaitlistStmt.setString(1, studentID);
                removeWaitlistStmt.setString(2, courseCode);
                removeWaitlistStmt.executeUpdate();
                removeWaitlistStmt.close();
                
                
                String undoWaitlistSql = "INSERT INTO enrollment_history (student_id, course_code, action_type) VALUES (?, ?, 'UNDO_WAITLIST')";
                PreparedStatement undoWaitlistStmt = conn.prepareStatement(undoWaitlistSql);
                undoWaitlistStmt.setString(1, studentID);
                undoWaitlistStmt.setString(2, courseCode);
                undoWaitlistStmt.executeUpdate();
                undoWaitlistStmt.close();
                
                JOptionPane.showMessageDialog(this, "Waitlist addition undone!");
                break;
        }

        
        loadEnrollmentsTable();
        loadEnrollmentHistoryTable();
        loadCourses();
        loadWaitlistTable();

    } catch (Exception e) {
        JOptionPane.showMessageDialog(this, "Error undoing last action: " + e.getMessage());
    }
}

/////////////////////////////////////////////////////////////////////////////////////////////////////////

private void setupButtonHoverEffects() {
   
    JButton[] navButtons = {
        vcousecatalog, vcourse_btn, view_student_btn, 
        vc_btn, veh_btn, waitlistbtn, manageStaffBTN
    };
    
    for (JButton button : navButtons) {
        
        Color originalBackground = button.getBackground();
        Color originalForeground = button.getForeground();
        Color originalBorderColor = new Color(255, 255, 255); 
        Color hoverBackground = new Color(0, 102, 255);
        Color hoverForeground = Color.WHITE;
        
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(hoverBackground);
                button.setForeground(hoverForeground);
                button.setBorder(javax.swing.BorderFactory.createMatteBorder(2, 2, 2, 2, Color.YELLOW));
            }
            
            @Override
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(originalBackground);
                button.setForeground(originalForeground);
                button.setBorder(javax.swing.BorderFactory.createMatteBorder(2, 2, 2, 2, originalBorderColor));
            }
            
            @Override
            public void mousePressed(java.awt.event.MouseEvent evt) {
                button.setBackground(new Color(0, 153, 255)); 
            }
            
            @Override
            public void mouseReleased(java.awt.event.MouseEvent evt) {
                button.setBackground(hoverBackground);
            }
        });
    }
}


//constructor
    public Home() {
        
        initComponents();
         homeInstance = this;
         loadCourses();    
         loadCourseCatalog();   
         course_sortby.addActionListener(evt -> sortCourses());
         loadStudents();
         setLocationRelativeTo(null);
         setResizable(false);  
         setupButtonHoverEffects();
 

    }  
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        NavigationPanel = new javax.swing.JPanel();
        vc_btn = new javax.swing.JButton();
        veh_btn = new javax.swing.JButton();
        view_student_btn = new javax.swing.JButton();
        lg_btn = new javax.swing.JButton();
        vcousecatalog = new javax.swing.JButton();
        vcourse_btn = new javax.swing.JButton();
        waitlistbtn = new javax.swing.JButton();
        jLabel7 = new javax.swing.JLabel();
        username_label = new javax.swing.JLabel();
        manageStaffBTN = new javax.swing.JButton();
        AllPanels = new javax.swing.JPanel();
        courseCatalogPanel = new javax.swing.JPanel();
        jPanel8 = new javax.swing.JPanel();
        jPanel9 = new javax.swing.JPanel();
        jLabel2 = new javax.swing.JLabel();
        jScrollPane3 = new javax.swing.JScrollPane();
        DispalyAllCourseTable = new javax.swing.JTable();
        CoursesPanel = new javax.swing.JPanel();
        jScrollPane1 = new javax.swing.JScrollPane();
        courseTABLE = new javax.swing.JTable();
        course_searchbar = new javax.swing.JTextField();
        search_coursebutton = new javax.swing.JButton();
        jPanel10 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        course_sortby = new javax.swing.JComboBox<>();
        viewRoster_btn = new javax.swing.JButton();
        course_addbutton = new javax.swing.JButton();
        course_update_button = new javax.swing.JButton();
        course_remove_button = new javax.swing.JButton();
        StudentPanel = new javax.swing.JPanel();
        jScrollPane2 = new javax.swing.JScrollPane();
        studentTable = new javax.swing.JTable();
        student_searchbar = new javax.swing.JTextField();
        student_searchbtn = new javax.swing.JButton();
        jPanel2 = new javax.swing.JPanel();
        jLabel3 = new javax.swing.JLabel();
        student_enroll_btn = new javax.swing.JButton();
        student_add_btn = new javax.swing.JButton();
        student_update_btn = new javax.swing.JButton();
        student_remove_btn = new javax.swing.JButton();
        EnrollementsPanel = new javax.swing.JPanel();
        jScrollPane5 = new javax.swing.JScrollPane();
        jTableEnrollments = new javax.swing.JTable();
        jPanel4 = new javax.swing.JPanel();
        jLabel4 = new javax.swing.JLabel();
        DropstudentBTN = new javax.swing.JButton();
        ViewStudent_btn = new javax.swing.JButton();
        UndoEnrollment_btn = new javax.swing.JButton();
        EnrollmentHistoryPanel = new javax.swing.JPanel();
        jPanel11 = new javax.swing.JPanel();
        jScrollPane4 = new javax.swing.JScrollPane();
        jtableHistory = new javax.swing.JTable();
        jPanel3 = new javax.swing.JPanel();
        jLabel5 = new javax.swing.JLabel();
        waitlistPanel = new javax.swing.JPanel();
        jPanel7 = new javax.swing.JPanel();
        jScrollPane7 = new javax.swing.JScrollPane();
        wailistTable = new javax.swing.JTable();
        enrollWaitlistStudents_btn = new javax.swing.JButton();
        jPanel1 = new javax.swing.JPanel();
        jLabel6 = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        NavigationPanel.setBackground(new java.awt.Color(0, 51, 204));
        NavigationPanel.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        vc_btn.setBackground(new java.awt.Color(0, 51, 204));
        vc_btn.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        vc_btn.setForeground(new java.awt.Color(0, 0, 0));
        vc_btn.setText("Enrollments");
        vc_btn.setBorder(javax.swing.BorderFactory.createMatteBorder(2, 2, 2, 2, new java.awt.Color(255, 255, 255)));
        vc_btn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                vc_btnActionPerformed(evt);
            }
        });
        NavigationPanel.add(vc_btn, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 400, 170, 30));

        veh_btn.setBackground(new java.awt.Color(0, 51, 204));
        veh_btn.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        veh_btn.setForeground(new java.awt.Color(0, 0, 0));
        veh_btn.setText("Enrollment History");
        veh_btn.setBorder(javax.swing.BorderFactory.createMatteBorder(2, 2, 2, 2, new java.awt.Color(255, 255, 255)));
        veh_btn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                veh_btnActionPerformed(evt);
            }
        });
        NavigationPanel.add(veh_btn, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 460, 170, 30));

        view_student_btn.setBackground(new java.awt.Color(0, 51, 204));
        view_student_btn.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        view_student_btn.setForeground(new java.awt.Color(0, 0, 0));
        view_student_btn.setText("Manage Students");
        view_student_btn.setBorder(javax.swing.BorderFactory.createMatteBorder(2, 2, 2, 2, new java.awt.Color(255, 255, 255)));
        view_student_btn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                view_student_btnActionPerformed(evt);
            }
        });
        NavigationPanel.add(view_student_btn, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 340, 170, 30));

        lg_btn.setBackground(new java.awt.Color(0, 51, 204));
        lg_btn.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lg_btn.setForeground(new java.awt.Color(0, 0, 0));
        lg_btn.setText("logout");
        lg_btn.setBorder(javax.swing.BorderFactory.createMatteBorder(2, 2, 2, 2, new java.awt.Color(255, 0, 0)));
        lg_btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                lg_btnMouseEntered(evt);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                lg_btnMouseExited(evt);
            }
        });
        lg_btn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                lg_btnActionPerformed(evt);
            }
        });
        NavigationPanel.add(lg_btn, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 610, 170, 30));

        vcousecatalog.setBackground(new java.awt.Color(0, 51, 204));
        vcousecatalog.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        vcousecatalog.setForeground(new java.awt.Color(0, 0, 0));
        vcousecatalog.setText("Course Catalog");
        vcousecatalog.setBorder(javax.swing.BorderFactory.createMatteBorder(2, 2, 2, 2, new java.awt.Color(255, 255, 255)));
        vcousecatalog.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                vcousecatalogActionPerformed(evt);
            }
        });
        NavigationPanel.add(vcousecatalog, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 220, 170, 30));

        vcourse_btn.setBackground(new java.awt.Color(0, 51, 204));
        vcourse_btn.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        vcourse_btn.setForeground(new java.awt.Color(0, 0, 0));
        vcourse_btn.setText("Manage Courses");
        vcourse_btn.setBorder(javax.swing.BorderFactory.createMatteBorder(2, 2, 2, 2, new java.awt.Color(255, 255, 255)));
        vcourse_btn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                vcourse_btnActionPerformed(evt);
            }
        });
        NavigationPanel.add(vcourse_btn, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 280, 170, 30));

        waitlistbtn.setBackground(new java.awt.Color(0, 51, 204));
        waitlistbtn.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        waitlistbtn.setForeground(new java.awt.Color(0, 0, 0));
        waitlistbtn.setText("Waitlist");
        waitlistbtn.setBorder(javax.swing.BorderFactory.createMatteBorder(2, 2, 2, 2, new java.awt.Color(255, 255, 255)));
        waitlistbtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                waitlistbtnActionPerformed(evt);
            }
        });
        NavigationPanel.add(waitlistbtn, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 520, 170, 30));

        jLabel7.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/CesLogo.png"))); // NOI18N
        NavigationPanel.add(jLabel7, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 20, 150, 130));

        username_label.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        username_label.setForeground(new java.awt.Color(255, 255, 255));
        username_label.setText("Username");
        NavigationPanel.add(username_label, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 150, 160, -1));

        manageStaffBTN.setText("Manage Staffs");
        manageStaffBTN.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                manageStaffBTNActionPerformed(evt);
            }
        });
        NavigationPanel.add(manageStaffBTN, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 180, 110, 20));

        AllPanels.setBackground(new java.awt.Color(0, 51, 204));
        AllPanels.setLayout(new java.awt.CardLayout());

        jPanel8.setBackground(new java.awt.Color(255, 255, 255));

        jPanel9.setBackground(new java.awt.Color(0, 51, 204));
        jPanel9.setPreferredSize(new java.awt.Dimension(162, 44));

        jLabel2.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        jLabel2.setForeground(new java.awt.Color(255, 255, 255));
        jLabel2.setText("Course Catalog");

        javax.swing.GroupLayout jPanel9Layout = new javax.swing.GroupLayout(jPanel9);
        jPanel9.setLayout(jPanel9Layout);
        jPanel9Layout.setHorizontalGroup(
            jPanel9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel9Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 185, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(592, Short.MAX_VALUE))
        );
        jPanel9Layout.setVerticalGroup(
            jPanel9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel9Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jLabel2)
                .addContainerGap())
        );

        DispalyAllCourseTable.setBackground(new java.awt.Color(255, 255, 255));
        DispalyAllCourseTable.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        DispalyAllCourseTable.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null},
                {null, null},
                {null, null},
                {null, null}
            },
            new String [] {
                "Course Code", "Course Name"
            }
        ));
        jScrollPane3.setViewportView(DispalyAllCourseTable);

        javax.swing.GroupLayout jPanel8Layout = new javax.swing.GroupLayout(jPanel8);
        jPanel8.setLayout(jPanel8Layout);
        jPanel8Layout.setHorizontalGroup(
            jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel8Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jScrollPane3)
                    .addComponent(jPanel9, javax.swing.GroupLayout.DEFAULT_SIZE, 783, Short.MAX_VALUE))
                .addContainerGap())
        );
        jPanel8Layout.setVerticalGroup(
            jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel8Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel9, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jScrollPane3, javax.swing.GroupLayout.DEFAULT_SIZE, 585, Short.MAX_VALUE)
                .addContainerGap())
        );

        javax.swing.GroupLayout courseCatalogPanelLayout = new javax.swing.GroupLayout(courseCatalogPanel);
        courseCatalogPanel.setLayout(courseCatalogPanelLayout);
        courseCatalogPanelLayout.setHorizontalGroup(
            courseCatalogPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel8, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
        );
        courseCatalogPanelLayout.setVerticalGroup(
            courseCatalogPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel8, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
        );

        AllPanels.add(courseCatalogPanel, "card5");

        CoursesPanel.setBackground(new java.awt.Color(255, 255, 255));

        courseTABLE.setBackground(new java.awt.Color(255, 255, 255));
        courseTABLE.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0), 2));
        courseTABLE.setForeground(new java.awt.Color(0, 0, 0));
        courseTABLE.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null}
            },
            new String [] {
                "Course Code", "Course Name", "Instructor", "Capacity", "Schedule", "Date created"
            }
        ));
        courseTABLE.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                courseTABLEMouseClicked(evt);
            }
        });
        jScrollPane1.setViewportView(courseTABLE);
        if (courseTABLE.getColumnModel().getColumnCount() > 0) {
            courseTABLE.getColumnModel().getColumn(0).setHeaderValue("Course Code");
        }

        course_searchbar.setBackground(new java.awt.Color(255, 255, 255));
        course_searchbar.setForeground(new java.awt.Color(0, 0, 0));
        course_searchbar.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        course_searchbar.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                course_searchbarKeyReleased(evt);
            }
            public void keyTyped(java.awt.event.KeyEvent evt) {
                course_searchbarKeyTyped(evt);
            }
        });

        search_coursebutton.setBackground(new java.awt.Color(255, 255, 255));
        search_coursebutton.setFont(new java.awt.Font("Segoe UI", 2, 12)); // NOI18N
        search_coursebutton.setForeground(new java.awt.Color(0, 0, 0));
        search_coursebutton.setText("Search Course");
        search_coursebutton.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        search_coursebutton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                search_coursebuttonActionPerformed(evt);
            }
        });

        jPanel10.setBackground(new java.awt.Color(0, 51, 204));

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(255, 255, 255));
        jLabel1.setText("All Courses Available");

        javax.swing.GroupLayout jPanel10Layout = new javax.swing.GroupLayout(jPanel10);
        jPanel10.setLayout(jPanel10Layout);
        jPanel10Layout.setHorizontalGroup(
            jPanel10Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel10Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 248, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel10Layout.setVerticalGroup(
            jPanel10Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel10Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel1)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        course_sortby.setBackground(new java.awt.Color(255, 255, 255));
        course_sortby.setForeground(new java.awt.Color(0, 0, 0));
        course_sortby.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Sort By", "Course Code", "Course Name", "Capacity" }));
        course_sortby.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        course_sortby.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                course_sortbyActionPerformed(evt);
            }
        });

        viewRoster_btn.setText("View Roster");
        viewRoster_btn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                viewRoster_btnActionPerformed(evt);
            }
        });

        course_addbutton.setBackground(new java.awt.Color(0, 204, 0));
        course_addbutton.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        course_addbutton.setForeground(new java.awt.Color(0, 0, 0));
        course_addbutton.setText("Add");
        course_addbutton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                course_addbuttonActionPerformed(evt);
            }
        });

        course_update_button.setBackground(new java.awt.Color(0, 204, 0));
        course_update_button.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        course_update_button.setForeground(new java.awt.Color(0, 0, 0));
        course_update_button.setText("Update");
        course_update_button.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                course_update_buttonActionPerformed(evt);
            }
        });

        course_remove_button.setBackground(new java.awt.Color(255, 51, 51));
        course_remove_button.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        course_remove_button.setForeground(new java.awt.Color(0, 0, 0));
        course_remove_button.setText("Remove");
        course_remove_button.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                course_remove_buttonActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout CoursesPanelLayout = new javax.swing.GroupLayout(CoursesPanel);
        CoursesPanel.setLayout(CoursesPanelLayout);
        CoursesPanelLayout.setHorizontalGroup(
            CoursesPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(CoursesPanelLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(CoursesPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jPanel10, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 783, Short.MAX_VALUE)
                    .addGroup(CoursesPanelLayout.createSequentialGroup()
                        .addGroup(CoursesPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(CoursesPanelLayout.createSequentialGroup()
                                .addComponent(course_addbutton)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(course_update_button)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(course_remove_button))
                            .addGroup(CoursesPanelLayout.createSequentialGroup()
                                .addComponent(course_searchbar, javax.swing.GroupLayout.PREFERRED_SIZE, 226, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(search_coursebutton, javax.swing.GroupLayout.PREFERRED_SIZE, 113, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(course_sortby, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(viewRoster_btn)))
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addContainerGap())
        );
        CoursesPanelLayout.setVerticalGroup(
            CoursesPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(CoursesPanelLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel10, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGroup(CoursesPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(CoursesPanelLayout.createSequentialGroup()
                        .addGap(29, 29, 29)
                        .addGroup(CoursesPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(course_searchbar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(search_coursebutton)
                            .addComponent(course_sortby, javax.swing.GroupLayout.PREFERRED_SIZE, 18, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(18, 18, 18))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, CoursesPanelLayout.createSequentialGroup()
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(viewRoster_btn, javax.swing.GroupLayout.PREFERRED_SIZE, 21, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)))
                .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 472, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(CoursesPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(course_addbutton)
                    .addComponent(course_update_button)
                    .addComponent(course_remove_button))
                .addGap(33, 33, 33))
        );

        AllPanels.add(CoursesPanel, "card2");

        StudentPanel.setBackground(new java.awt.Color(255, 255, 255));

        studentTable.setBackground(new java.awt.Color(255, 255, 255));
        studentTable.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0), 2));
        studentTable.setForeground(new java.awt.Color(0, 0, 0));
        studentTable.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null}
            },
            new String [] {
                "Student Id", "Fullname", "Program", "Year Level", "Date Registered"
            }
        ));
        jScrollPane2.setViewportView(studentTable);

        student_searchbar.setBackground(new java.awt.Color(255, 255, 255));
        student_searchbar.setForeground(new java.awt.Color(0, 0, 0));
        student_searchbar.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        student_searchbar.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                student_searchbarKeyReleased(evt);
            }
        });

        student_searchbtn.setBackground(new java.awt.Color(255, 255, 255));
        student_searchbtn.setFont(new java.awt.Font("Segoe UI", 3, 12)); // NOI18N
        student_searchbtn.setForeground(new java.awt.Color(0, 0, 0));
        student_searchbtn.setText("Search Student");
        student_searchbtn.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        student_searchbtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                student_searchbtnActionPerformed(evt);
            }
        });

        jPanel2.setBackground(new java.awt.Color(0, 51, 204));

        jLabel3.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        jLabel3.setForeground(new java.awt.Color(255, 255, 255));
        jLabel3.setText("Registered Students");

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 248, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel3)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        student_enroll_btn.setBackground(new java.awt.Color(0, 204, 0));
        student_enroll_btn.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        student_enroll_btn.setForeground(new java.awt.Color(0, 0, 0));
        student_enroll_btn.setText("Enroll Student");
        student_enroll_btn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                student_enroll_btnActionPerformed(evt);
            }
        });

        student_add_btn.setBackground(new java.awt.Color(0, 204, 0));
        student_add_btn.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        student_add_btn.setForeground(new java.awt.Color(0, 0, 0));
        student_add_btn.setText("Add");
        student_add_btn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                student_add_btnActionPerformed(evt);
            }
        });

        student_update_btn.setBackground(new java.awt.Color(0, 204, 0));
        student_update_btn.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        student_update_btn.setForeground(new java.awt.Color(0, 0, 0));
        student_update_btn.setText("Update");
        student_update_btn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                student_update_btnActionPerformed(evt);
            }
        });

        student_remove_btn.setBackground(new java.awt.Color(255, 51, 51));
        student_remove_btn.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        student_remove_btn.setForeground(new java.awt.Color(0, 0, 0));
        student_remove_btn.setText("Remove");
        student_remove_btn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                student_remove_btnActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout StudentPanelLayout = new javax.swing.GroupLayout(StudentPanel);
        StudentPanel.setLayout(StudentPanelLayout);
        StudentPanelLayout.setHorizontalGroup(
            StudentPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(StudentPanelLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(StudentPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jScrollPane2, javax.swing.GroupLayout.DEFAULT_SIZE, 783, Short.MAX_VALUE)
                    .addGroup(StudentPanelLayout.createSequentialGroup()
                        .addGroup(StudentPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(StudentPanelLayout.createSequentialGroup()
                                .addComponent(student_searchbar, javax.swing.GroupLayout.PREFERRED_SIZE, 226, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(student_searchbtn, javax.swing.GroupLayout.PREFERRED_SIZE, 113, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(StudentPanelLayout.createSequentialGroup()
                                .addComponent(student_enroll_btn)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(student_add_btn)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(student_update_btn)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(student_remove_btn)))
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addContainerGap())
        );
        StudentPanelLayout.setVerticalGroup(
            StudentPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(StudentPanelLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(29, 29, 29)
                .addGroup(StudentPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(student_searchbar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(student_searchbtn))
                .addGap(18, 18, 18)
                .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 472, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(StudentPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(student_enroll_btn)
                    .addComponent(student_add_btn)
                    .addComponent(student_update_btn)
                    .addComponent(student_remove_btn))
                .addGap(33, 33, 33))
        );

        AllPanels.add(StudentPanel, "card3");

        EnrollementsPanel.setBackground(new java.awt.Color(255, 255, 255));

        jTableEnrollments.setBackground(new java.awt.Color(255, 255, 255));
        jTableEnrollments.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        jTableEnrollments.setForeground(new java.awt.Color(0, 0, 0));
        jTableEnrollments.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Student ID", "Full Name", "Enrolled Courses", "Last Enrolled"
            }
        ));
        jScrollPane5.setViewportView(jTableEnrollments);

        jPanel4.setBackground(new java.awt.Color(0, 51, 204));

        jLabel4.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        jLabel4.setForeground(new java.awt.Color(255, 255, 255));
        jLabel4.setText("Enrollments");

        javax.swing.GroupLayout jPanel4Layout = new javax.swing.GroupLayout(jPanel4);
        jPanel4.setLayout(jPanel4Layout);
        jPanel4Layout.setHorizontalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel4, javax.swing.GroupLayout.PREFERRED_SIZE, 173, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel4Layout.setVerticalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );

        DropstudentBTN.setBackground(new java.awt.Color(255, 51, 51));
        DropstudentBTN.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        DropstudentBTN.setForeground(new java.awt.Color(0, 0, 0));
        DropstudentBTN.setText("Drop Student ");
        DropstudentBTN.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                DropstudentBTNActionPerformed(evt);
            }
        });

        ViewStudent_btn.setBackground(new java.awt.Color(51, 204, 0));
        ViewStudent_btn.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        ViewStudent_btn.setForeground(new java.awt.Color(0, 0, 0));
        ViewStudent_btn.setText("View Student");
        ViewStudent_btn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                ViewStudent_btnActionPerformed(evt);
            }
        });

        UndoEnrollment_btn.setBackground(new java.awt.Color(0, 102, 255));
        UndoEnrollment_btn.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        UndoEnrollment_btn.setForeground(new java.awt.Color(0, 0, 0));
        UndoEnrollment_btn.setText("Undo Enrollment");
        UndoEnrollment_btn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                UndoEnrollment_btnActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout EnrollementsPanelLayout = new javax.swing.GroupLayout(EnrollementsPanel);
        EnrollementsPanel.setLayout(EnrollementsPanelLayout);
        EnrollementsPanelLayout.setHorizontalGroup(
            EnrollementsPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jScrollPane5, javax.swing.GroupLayout.DEFAULT_SIZE, 795, Short.MAX_VALUE)
            .addGroup(EnrollementsPanelLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(EnrollementsPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jPanel4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(EnrollementsPanelLayout.createSequentialGroup()
                        .addComponent(ViewStudent_btn)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(DropstudentBTN)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(UndoEnrollment_btn)
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addContainerGap())
        );
        EnrollementsPanelLayout.setVerticalGroup(
            EnrollementsPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, EnrollementsPanelLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jScrollPane5, javax.swing.GroupLayout.PREFERRED_SIZE, 364, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 163, Short.MAX_VALUE)
                .addGroup(EnrollementsPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(ViewStudent_btn)
                    .addComponent(DropstudentBTN)
                    .addComponent(UndoEnrollment_btn))
                .addGap(31, 31, 31))
        );

        AllPanels.add(EnrollementsPanel, "card4");

        EnrollmentHistoryPanel.setBackground(new java.awt.Color(255, 255, 255));

        jPanel11.setBackground(new java.awt.Color(255, 255, 255));

        jtableHistory.setBackground(new java.awt.Color(255, 255, 255));
        jtableHistory.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        jtableHistory.setForeground(new java.awt.Color(0, 0, 0));
        jtableHistory.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null}
            },
            new String [] {
                "Student Id", "Fullname", "Course Code", "Course Name", "Action Type", "Action Time"
            }
        ));
        jScrollPane4.setViewportView(jtableHistory);

        jPanel3.setBackground(new java.awt.Color(0, 51, 204));

        jLabel5.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        jLabel5.setForeground(new java.awt.Color(255, 255, 255));
        jLabel5.setText("Enrollment History");

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel5, javax.swing.GroupLayout.PREFERRED_SIZE, 261, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel3Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel5, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );

        javax.swing.GroupLayout jPanel11Layout = new javax.swing.GroupLayout(jPanel11);
        jPanel11.setLayout(jPanel11Layout);
        jPanel11Layout.setHorizontalGroup(
            jPanel11Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel11Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel11Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane4, javax.swing.GroupLayout.DEFAULT_SIZE, 783, Short.MAX_VALUE)
                    .addComponent(jPanel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap())
        );
        jPanel11Layout.setVerticalGroup(
            jPanel11Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel11Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jScrollPane4, javax.swing.GroupLayout.DEFAULT_SIZE, 579, Short.MAX_VALUE)
                .addContainerGap())
        );

        javax.swing.GroupLayout EnrollmentHistoryPanelLayout = new javax.swing.GroupLayout(EnrollmentHistoryPanel);
        EnrollmentHistoryPanel.setLayout(EnrollmentHistoryPanelLayout);
        EnrollmentHistoryPanelLayout.setHorizontalGroup(
            EnrollmentHistoryPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel11, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        EnrollmentHistoryPanelLayout.setVerticalGroup(
            EnrollmentHistoryPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel11, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );

        AllPanels.add(EnrollmentHistoryPanel, "card6");

        jPanel7.setBackground(new java.awt.Color(255, 255, 255));

        wailistTable.setBackground(new java.awt.Color(255, 255, 255));
        wailistTable.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        wailistTable.setForeground(new java.awt.Color(0, 0, 0));
        wailistTable.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null}
            },
            new String [] {
                "Course Code ", "Course Name", "Student ID", "Student Name", "Date Added"
            }
        ));
        jScrollPane7.setViewportView(wailistTable);

        enrollWaitlistStudents_btn.setBackground(new java.awt.Color(0, 204, 0));
        enrollWaitlistStudents_btn.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        enrollWaitlistStudents_btn.setForeground(new java.awt.Color(0, 0, 0));
        enrollWaitlistStudents_btn.setText("Enroll Student");
        enrollWaitlistStudents_btn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                enrollWaitlistStudents_btnActionPerformed(evt);
            }
        });

        jPanel1.setBackground(new java.awt.Color(0, 51, 204));

        jLabel6.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        jLabel6.setForeground(new java.awt.Color(255, 255, 255));
        jLabel6.setText("Waitlist");

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel6, javax.swing.GroupLayout.PREFERRED_SIZE, 219, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel6, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );

        javax.swing.GroupLayout jPanel7Layout = new javax.swing.GroupLayout(jPanel7);
        jPanel7.setLayout(jPanel7Layout);
        jPanel7Layout.setHorizontalGroup(
            jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel7Layout.createSequentialGroup()
                .addGroup(jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane7, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, 789, Short.MAX_VALUE)
                    .addGroup(jPanel7Layout.createSequentialGroup()
                        .addContainerGap()
                        .addGroup(jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel7Layout.createSequentialGroup()
                                .addComponent(enrollWaitlistStudents_btn)
                                .addGap(0, 0, Short.MAX_VALUE))
                            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))))
                .addContainerGap())
        );
        jPanel7Layout.setVerticalGroup(
            jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel7Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jScrollPane7, javax.swing.GroupLayout.DEFAULT_SIZE, 514, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(enrollWaitlistStudents_btn)
                .addGap(38, 38, 38))
        );

        javax.swing.GroupLayout waitlistPanelLayout = new javax.swing.GroupLayout(waitlistPanel);
        waitlistPanel.setLayout(waitlistPanelLayout);
        waitlistPanelLayout.setHorizontalGroup(
            waitlistPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel7, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        waitlistPanelLayout.setVerticalGroup(
            waitlistPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel7, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );

        AllPanels.add(waitlistPanel, "card7");

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(NavigationPanel, javax.swing.GroupLayout.PREFERRED_SIZE, 194, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(AllPanels, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(NavigationPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(AllPanels, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void vc_btnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_vc_btnActionPerformed
    
    AllPanels.removeAll();
    AllPanels.add(EnrollementsPanel);
    AllPanels.repaint();
    AllPanels.revalidate();
    loadEnrollmentsTable();         
    }//GEN-LAST:event_vc_btnActionPerformed

    private void student_update_btnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_student_update_btnActionPerformed
        int selectedRow = studentTable.getSelectedRow();

    if (selectedRow == -1) {
        JOptionPane.showMessageDialog(this, "Please select a student to update!");
        return;
    }

    String studentID = studentTable.getValueAt(selectedRow, 0).toString();
    String oldName = studentTable.getValueAt(selectedRow, 1).toString();
    String oldProgram = studentTable.getValueAt(selectedRow, 2).toString();
    String oldYear = studentTable.getValueAt(selectedRow, 3).toString();

  
    String newName = JOptionPane.showInputDialog(this, "Edit Full Name:", oldName);
    if (newName == null) return;

    String newProgram = JOptionPane.showInputDialog(this, "Edit Program:", oldProgram);
    if (newProgram == null) return;

    String newYear = JOptionPane.showInputDialog(this, "Edit Year Level:", oldYear);
    if (newYear == null) return;

    try {
        String sql = "UPDATE students SET fullname=?, program=?, year_level=? WHERE student_id=?";
        PreparedStatement pst = conn.prepareStatement(sql);

        pst.setString(1, newName);
        pst.setString(2, newProgram);
        pst.setString(3, newYear);
        pst.setString(4, studentID);

        pst.executeUpdate();
        pst.close();

        JOptionPane.showMessageDialog(this, "✅ Student updated successfully!");
        loadStudents();

    } catch (Exception e) {
        JOptionPane.showMessageDialog(this, "❌ Error updating student: " + e.getMessage());
    }
    }//GEN-LAST:event_student_update_btnActionPerformed

    private void course_update_buttonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_course_update_buttonActionPerformed
         int selectedRow = courseTABLE.getSelectedRow();
    if (selectedRow == -1) {
        JOptionPane.showMessageDialog(this, "Please select a course to update!");
        return;
    }

    String courseCode = courseTABLE.getValueAt(selectedRow, 0).toString();
    String oldName = courseTABLE.getValueAt(selectedRow, 1).toString();
    String oldInstructor = courseTABLE.getValueAt(selectedRow, 2).toString();
    String oldCapacity = courseTABLE.getValueAt(selectedRow, 3).toString();
    String oldSchedule = courseTABLE.getValueAt(selectedRow, 4).toString();

    String newName = JOptionPane.showInputDialog(this, "Edit Course Name:", oldName);
    if (newName == null) return;

    String newInstructor = JOptionPane.showInputDialog(this, "Edit Instructor:", oldInstructor);
    if (newInstructor == null) return;

    String newCapacity = JOptionPane.showInputDialog(this, "Edit Capacity:", oldCapacity);
    if (newCapacity == null) return;

    String newSchedule = JOptionPane.showInputDialog(this, "Edit Schedule:", oldSchedule);
    if (newSchedule == null) return;

    try {
        String sql = "UPDATE courses SET course_name=?, instructor=?, capacity=?, schedule=? WHERE course_code=?";
        PreparedStatement pst = conn.prepareStatement(sql);
        pst.setString(1, newName);
        pst.setString(2, newInstructor);
        pst.setInt(3, Integer.parseInt(newCapacity));
        pst.setString(4, newSchedule);
        pst.setString(5, courseCode);
        pst.executeUpdate();
        pst.close();

        JOptionPane.showMessageDialog(this, "✅ Course updated successfully!");
        loadCourses();

    } catch (Exception e) {
        JOptionPane.showMessageDialog(this, "❌ Error updating course: " + e.getMessage());
    }
    }//GEN-LAST:event_course_update_buttonActionPerformed

    private void course_addbuttonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_course_addbuttonActionPerformed
      add_course ac = new add_course();
      ac.setVisible(true);
    }//GEN-LAST:event_course_addbuttonActionPerformed

    private void courseTABLEMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_courseTABLEMouseClicked
        int selectedRow = courseTABLE.getSelectedRow();
    if (selectedRow != -1) {
        String course = courseTABLE.getValueAt(selectedRow, 1).toString();
        String year = courseTABLE.getValueAt(selectedRow, 2).toString();
        String desc = courseTABLE.getValueAt(selectedRow, 3).toString();

    
        System.out.println("Selected course: " + course + " (" + year + ")");
    }
    }//GEN-LAST:event_courseTABLEMouseClicked

    private void view_student_btnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_view_student_btnActionPerformed
    AllPanels.removeAll();
    AllPanels.add(StudentPanel);
    AllPanels.repaint();
    AllPanels.revalidate();

    loadStudents();
    }//GEN-LAST:event_view_student_btnActionPerformed

    private void course_remove_buttonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_course_remove_buttonActionPerformed
         int selectedRow = courseTABLE.getSelectedRow();
    if (selectedRow == -1) {
        JOptionPane.showMessageDialog(this, "Please select a course to delete!");
        return;
    }

    String courseCode = courseTABLE.getValueAt(selectedRow, 0).toString();
    String courseName = courseTABLE.getValueAt(selectedRow, 1).toString();

    int confirm = JOptionPane.showConfirmDialog(this,
        "Are you sure you want to delete: " + courseName + "?",
        "Confirm Delete", JOptionPane.YES_NO_OPTION);

    if (confirm != JOptionPane.YES_OPTION) return;

    try {
        String sql = "DELETE FROM courses WHERE course_code=?";
        PreparedStatement pst = conn.prepareStatement(sql);
        pst.setString(1, courseCode);
        pst.executeUpdate();
        pst.close();

        JOptionPane.showMessageDialog(this, "✅ Course deleted successfully!");
        loadCourses();

    } catch (Exception e) {
        JOptionPane.showMessageDialog(this, "❌ Error deleting course: " + e.getMessage());
    }
    }//GEN-LAST:event_course_remove_buttonActionPerformed

    private void search_coursebuttonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_search_coursebuttonActionPerformed
        String searchText = course_searchbar.getText().trim();

    if (searchText.isEmpty()) {
        JOptionPane.showMessageDialog(this, "Please enter a Course Code or Name to search!");
        loadCourses(); // show all if empty
        return;
    }

    try {
        String sql = "SELECT course_code, course_name, instructor, capacity, schedule, date_created " +
                     "FROM courses WHERE course_code = ? OR course_name LIKE ?";
        PreparedStatement pst = conn.prepareStatement(sql);
        pst.setString(1, searchText);
        pst.setString(2, "%" + searchText + "%"); // partial match for names

        ResultSet rs = pst.executeQuery();
        DefaultTableModel model = (DefaultTableModel) courseTABLE.getModel();
        model.setRowCount(0);

        boolean hasResults = false;
        while (rs.next()) {
            hasResults = true;
            model.addRow(new Object[]{
                rs.getString("course_code"),
                rs.getString("course_name"),
                rs.getString("instructor"),
                rs.getInt("capacity"),
                rs.getString("schedule"),
                rs.getString("date_created")
            });
        }

        if (!hasResults) {
            JOptionPane.showMessageDialog(this, "No course found for: " + searchText);
        }

        rs.close();
        pst.close();

    } catch (Exception e) {
        JOptionPane.showMessageDialog(this, "❌ Error searching course: " + e.getMessage());
    }
    }//GEN-LAST:event_search_coursebuttonActionPerformed

    private void student_searchbtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_student_searchbtnActionPerformed
        String searchText = student_searchbar.getText().trim();

    if (searchText.isEmpty()) {
        loadStudents();
        return;
    }

    try {
        String sql = "SELECT * FROM students WHERE student_id = ? OR full_name LIKE ?";
        PreparedStatement pst = conn.prepareStatement(sql);

        pst.setString(1, searchText);
        pst.setString(2, "%" + searchText + "%");

        ResultSet rs = pst.executeQuery();

        DefaultTableModel model = (DefaultTableModel) studentTable.getModel();
        model.setRowCount(0);

        while (rs.next()) {
            model.addRow(new Object[]{
                rs.getInt("student_id"),
                rs.getString("full_name"),
                rs.getString("program"),
                rs.getString("year_level"),
                rs.getString("date_registered")
            });
        }

        rs.close();
        pst.close();

    } catch (Exception e) {
        JOptionPane.showMessageDialog(this, "Error searching student: " + e.getMessage());
    }
    }//GEN-LAST:event_student_searchbtnActionPerformed

    private void student_add_btnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_student_add_btnActionPerformed
       AddStudent add = new AddStudent();
    add.setVisible(true);
    }//GEN-LAST:event_student_add_btnActionPerformed

    private void student_remove_btnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_student_remove_btnActionPerformed
        int row = studentTable.getSelectedRow();

    if (row == -1) {
        JOptionPane.showMessageDialog(this, "Please select a student to delete!");
        return;
    }

    String studentID = studentTable.getValueAt(row, 0).toString();
    String fullname = studentTable.getValueAt(row, 1).toString();

    int confirm = JOptionPane.showConfirmDialog(this,
        "Delete student: " + fullname + "?",
        "Confirm Delete", JOptionPane.YES_NO_OPTION);

    if (confirm != JOptionPane.YES_OPTION) return;

    try {
        String sql = "DELETE FROM students WHERE student_id=?";
        PreparedStatement pst = conn.prepareStatement(sql);

        pst.setString(1, studentID);
        pst.executeUpdate();

        pst.close();
        JOptionPane.showMessageDialog(this, "Student removed successfully!");
        loadStudents();

    } catch (Exception e) {
        JOptionPane.showMessageDialog(this, "Error deleting student: " + e.getMessage());
    }
    }//GEN-LAST:event_student_remove_btnActionPerformed

    private void lg_btnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_lg_btnActionPerformed
       logout();
    }//GEN-LAST:event_lg_btnActionPerformed

    private void vcousecatalogActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_vcousecatalogActionPerformed
    AllPanels.removeAll();
    AllPanels.add(courseCatalogPanel);
    AllPanels.repaint();
    AllPanels.revalidate();

    loadCourseCatalog();
    }//GEN-LAST:event_vcousecatalogActionPerformed

    private void vcourse_btnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_vcourse_btnActionPerformed
    AllPanels.removeAll();
    AllPanels.add(CoursesPanel);
    AllPanels.repaint();
    AllPanels.revalidate();

    loadCourses();
    }//GEN-LAST:event_vcourse_btnActionPerformed

    private void course_searchbarKeyTyped(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_course_searchbarKeyTyped
        // TODO add your handling code here:
    }//GEN-LAST:event_course_searchbarKeyTyped

    private void course_searchbarKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_course_searchbarKeyReleased
         if (course_searchbar.getText().trim().isEmpty()) {
            loadCourses(); 
        }
    }//GEN-LAST:event_course_searchbarKeyReleased

    private void course_sortbyActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_course_sortbyActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_course_sortbyActionPerformed

    private void student_searchbarKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_student_searchbarKeyReleased
        if (student_searchbar.getText().trim().isEmpty()) {
            loadStudents();
        }
    }//GEN-LAST:event_student_searchbarKeyReleased

    private void student_enroll_btnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_student_enroll_btnActionPerformed
        enrollStudentPopup();
    }//GEN-LAST:event_student_enroll_btnActionPerformed

    private void veh_btnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_veh_btnActionPerformed
    AllPanels.removeAll();
    AllPanels.add(EnrollmentHistoryPanel);
    AllPanels.repaint();
    AllPanels.revalidate();

    loadEnrollmentHistoryTable();
    }//GEN-LAST:event_veh_btnActionPerformed

    private void DropstudentBTNActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_DropstudentBTNActionPerformed
 dropStudentFromCourse();      

    }//GEN-LAST:event_DropstudentBTNActionPerformed

    private void ViewStudent_btnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_ViewStudent_btnActionPerformed
      viewStudentSchedule();
    }//GEN-LAST:event_ViewStudent_btnActionPerformed

    private void waitlistbtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_waitlistbtnActionPerformed
    AllPanels.removeAll();
    AllPanels.add(waitlistPanel); 
    AllPanels.repaint();
    AllPanels.revalidate();
    loadWaitlistTable();
    }//GEN-LAST:event_waitlistbtnActionPerformed

    private void enrollWaitlistStudents_btnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_enrollWaitlistStudents_btnActionPerformed
        processWaitlist();
    }//GEN-LAST:event_enrollWaitlistStudents_btnActionPerformed

    private void UndoEnrollment_btnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_UndoEnrollment_btnActionPerformed
        undoLastEnrollment();
    }//GEN-LAST:event_UndoEnrollment_btnActionPerformed

    private void viewRoster_btnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_viewRoster_btnActionPerformed
       viewCourseRoster();
    }//GEN-LAST:event_viewRoster_btnActionPerformed

    private void manageStaffBTNActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_manageStaffBTNActionPerformed
openStaffManagement();              
    }//GEN-LAST:event_manageStaffBTNActionPerformed

    private void lg_btnMouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_lg_btnMouseEntered
        //lg_btn.setBackground(new Color(255, 0, 0)); // Red
        lg_btn.setForeground(Color.RED);
    }//GEN-LAST:event_lg_btnMouseEntered

    private void lg_btnMouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_lg_btnMouseExited
       //lg_btn.setBackground(new Color(0, 51, 204)); // Original blue
        lg_btn.setForeground(Color.RED);
    }//GEN-LAST:event_lg_btnMouseExited

    
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
            
            
          
        } catch (ClassNotFoundException ex) {
            java.util.logging.Logger.getLogger(Home.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(Home.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(Home.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(Home.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new Home().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel AllPanels;
    private javax.swing.JPanel CoursesPanel;
    private javax.swing.JTable DispalyAllCourseTable;
    private javax.swing.JButton DropstudentBTN;
    private javax.swing.JPanel EnrollementsPanel;
    private javax.swing.JPanel EnrollmentHistoryPanel;
    private javax.swing.JPanel NavigationPanel;
    private javax.swing.JPanel StudentPanel;
    private javax.swing.JButton UndoEnrollment_btn;
    private javax.swing.JButton ViewStudent_btn;
    private javax.swing.JPanel courseCatalogPanel;
    private javax.swing.JTable courseTABLE;
    private javax.swing.JButton course_addbutton;
    private javax.swing.JButton course_remove_button;
    private javax.swing.JTextField course_searchbar;
    private javax.swing.JComboBox<String> course_sortby;
    private javax.swing.JButton course_update_button;
    private javax.swing.JButton enrollWaitlistStudents_btn;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel10;
    private javax.swing.JPanel jPanel11;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JPanel jPanel7;
    private javax.swing.JPanel jPanel8;
    private javax.swing.JPanel jPanel9;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JScrollPane jScrollPane3;
    private javax.swing.JScrollPane jScrollPane4;
    private javax.swing.JScrollPane jScrollPane5;
    private javax.swing.JScrollPane jScrollPane7;
    private javax.swing.JTable jTableEnrollments;
    private javax.swing.JTable jtableHistory;
    private javax.swing.JButton lg_btn;
    private javax.swing.JButton manageStaffBTN;
    private javax.swing.JButton search_coursebutton;
    private javax.swing.JTable studentTable;
    private javax.swing.JButton student_add_btn;
    private javax.swing.JButton student_enroll_btn;
    private javax.swing.JButton student_remove_btn;
    private javax.swing.JTextField student_searchbar;
    private javax.swing.JButton student_searchbtn;
    private javax.swing.JButton student_update_btn;
    private javax.swing.JLabel username_label;
    private javax.swing.JButton vc_btn;
    private javax.swing.JButton vcourse_btn;
    private javax.swing.JButton vcousecatalog;
    private javax.swing.JButton veh_btn;
    private javax.swing.JButton viewRoster_btn;
    private javax.swing.JButton view_student_btn;
    private javax.swing.JTable wailistTable;
    private javax.swing.JPanel waitlistPanel;
    private javax.swing.JButton waitlistbtn;
    // End of variables declaration//GEN-END:variables
}
