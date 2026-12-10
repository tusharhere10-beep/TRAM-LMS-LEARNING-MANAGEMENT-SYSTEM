package model;

import java.io.Serializable;
import java.sql.Timestamp;

/**
 * Course entity representing a learning course in the catalog.
 */
public class Course implements Serializable {
    private static final long serialVersionUID = 1L;

    private int id;
    private String courseName;
    private String description;
    private String instructor;
    private String duration;
    private String category;
    private String level;
    private String status;
    private Timestamp createdAt;
    private int enrolledCount;

    public Course() {
        this.level = "Beginner";
        this.status = "ACTIVE";
    }

    public Course(int id, String courseName, String description, String instructor, String duration, String category) {
        this(id, courseName, description, instructor, duration, category, "Beginner", "ACTIVE");
    }

    public Course(int id, String courseName, String description, String instructor,
                  String duration, String category, String level, String status) {
        this.id = id;
        this.courseName = courseName;
        this.description = description;
        this.instructor = instructor;
        this.duration = duration;
        this.category = category;
        this.level = (level != null && !level.isBlank()) ? level : "Beginner";
        this.status = (status != null && !status.isBlank()) ? status : "ACTIVE";
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getCourseName() { return courseName; }
    public void setCourseName(String courseName) { this.courseName = courseName; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getInstructor() { return instructor; }
    public void setInstructor(String instructor) { this.instructor = instructor; }

    public String getDuration() { return duration; }
    public void setDuration(String duration) { this.duration = duration; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getLevel() { return level; }
    public void setLevel(String level) { this.level = level; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }

    public int getEnrolledCount() { return enrolledCount; }
    public void setEnrolledCount(int enrolledCount) { this.enrolledCount = enrolledCount; }

    public boolean isEnrollable() {
        return "ACTIVE".equalsIgnoreCase(this.status);
    }
}