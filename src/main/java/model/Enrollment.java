package model;

import java.io.Serializable;
import java.sql.Timestamp;

/**
 * Enrollment entity linking a Student to a Course along with progress tracking.
 */
public class Enrollment implements Serializable {
    private static final long serialVersionUID = 1L;

    private int id;
    private int studentId;
    private int courseId;
    private Timestamp enrollmentDate;
    private int progress; // 0 - 100

    // Joined display fields populated by EnrollmentDAO queries
    private String studentName;
    private String studentEmail;
    private String courseName;
    private String instructor;
    private String category;
    private String duration;
    private String courseLevel;

    public Enrollment() {}

    public Enrollment(int id, int studentId, int courseId, Timestamp enrollmentDate, int progress) {
        this.id = id;
        this.studentId = studentId;
        this.courseId = courseId;
        this.enrollmentDate = enrollmentDate;
        this.progress = progress;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getStudentId() { return studentId; }
    public void setStudentId(int studentId) { this.studentId = studentId; }

    public int getCourseId() { return courseId; }
    public void setCourseId(int courseId) { this.courseId = courseId; }

    public Timestamp getEnrollmentDate() { return enrollmentDate; }
    public void setEnrollmentDate(Timestamp enrollmentDate) { this.enrollmentDate = enrollmentDate; }

    public int getProgress() { return progress; }
    public void setProgress(int progress) { this.progress = progress; }

    public String getStudentName() { return studentName; }
    public void setStudentName(String studentName) { this.studentName = studentName; }

    public String getStudentEmail() { return studentEmail; }
    public void setStudentEmail(String studentEmail) { this.studentEmail = studentEmail; }

    public String getCourseName() { return courseName; }
    public void setCourseName(String courseName) { this.courseName = courseName; }

    public String getInstructor() { return instructor; }
    public void setInstructor(String instructor) { this.instructor = instructor; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getDuration() { return duration; }
    public void setDuration(String duration) { this.duration = duration; }

    public String getCourseLevel() { return courseLevel; }
    public void setCourseLevel(String courseLevel) { this.courseLevel = courseLevel; }

    /**
     * Derives a clear human-readable status label from numeric progress.
     */
    public String getStatusLabel() {
        if (progress >= 100) {
            return "Completed";
        } else if (progress > 0) {
            return "In Progress";
        }
        return "Not Started";
    }
}