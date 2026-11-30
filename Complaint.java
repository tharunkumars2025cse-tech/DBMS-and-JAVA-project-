package model;

import java.sql.Timestamp;
import java.text.SimpleDateFormat;

/**
 * Model class representing a hostel complaint.
 */
public class Complaint {
    private int complaintId;
    private Timestamp complaintDate;
    private String studentId;
    private String studentName;
    private String hostelBlock;
    private String roomNumber;
    private String category;
    private String description;
    private String status; // "OPEN", "IN_PROGRESS", "RESOLVED", "REJECTED"
    private String resolutionNote;
    private Timestamp updatedAt;

    public Complaint() {
        this.status = "OPEN";
    }

    public Complaint(int complaintId, Timestamp complaintDate, String studentId, String studentName, 
                     String hostelBlock, String roomNumber, String category, String description, 
                     String status, String resolutionNote) {
        this.complaintId = complaintId;
        this.complaintDate = complaintDate;
        this.studentId = studentId;
        this.studentName = studentName;
        this.hostelBlock = hostelBlock;
        this.roomNumber = roomNumber;
        this.category = category;
        this.description = description;
        this.status = (status != null && !status.isEmpty()) ? status : "OPEN";
        this.resolutionNote = resolutionNote;
    }

    public int getComplaintId() {
        return complaintId;
    }

    public void setComplaintId(int complaintId) {
        this.complaintId = complaintId;
    }

    public Timestamp getComplaintDate() {
        return complaintDate;
    }

    public void setComplaintDate(Timestamp complaintDate) {
        this.complaintDate = complaintDate;
    }

    public String getFormattedDate() {
        if (complaintDate == null) return "N/A";
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm");
        return sdf.format(complaintDate);
    }

    public String getStudentId() {
        return studentId;
    }

    public void setStudentId(String studentId) {
        this.studentId = studentId;
    }

    public String getStudentName() {
        return studentName;
    }

    public void setStudentName(String studentName) {
        this.studentName = studentName;
    }

    public String getHostelBlock() {
        return hostelBlock;
    }

    public void setHostelBlock(String hostelBlock) {
        this.hostelBlock = hostelBlock;
    }

    public String getRoomNumber() {
        return roomNumber;
    }

    public void setRoomNumber(String roomNumber) {
        this.roomNumber = roomNumber;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getResolutionNote() {
        return resolutionNote;
    }

    public void setResolutionNote(String resolutionNote) {
        this.resolutionNote = resolutionNote;
    }

    public Timestamp getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Timestamp updatedAt) {
        this.updatedAt = updatedAt;
    }

    @Override
    public String toString() {
        return "Complaint{" +
                "complaintId=" + complaintId +
                ", date=" + getFormattedDate() +
                ", studentId='" + studentId + '\'' +
                ", studentName='" + studentName + '\'' +
                ", category='" + category + '\'' +
                ", status='" + status + '\'' +
                '}';
    }
}
