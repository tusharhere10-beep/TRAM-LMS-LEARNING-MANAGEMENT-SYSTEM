package model;

import java.io.Serializable;

/**
 * CourseContent entity representing an individual syllabus topic or study resource
 * belonging to a Course (maps to the course_content database table).
 */
public class CourseContent implements Serializable {
    private static final long serialVersionUID = 1L;

    private int id;
    private int courseId;
    private String topic;
    private String description;
    private String resourceLink;
    private int moduleOrder;

    public CourseContent() {
        this.moduleOrder = 1;
    }

    public CourseContent(int id, int courseId, String topic, String description, String resourceLink, int moduleOrder) {
        this.id = id;
        this.courseId = courseId;
        this.topic = topic;
        this.description = description;
        this.resourceLink = resourceLink;
        this.moduleOrder = moduleOrder;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getCourseId() { return courseId; }
    public void setCourseId(int courseId) { this.courseId = courseId; }

    public String getTopic() { return topic; }
    public void setTopic(String topic) { this.topic = topic; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getResourceLink() { return resourceLink; }
    public void setResourceLink(String resourceLink) { this.resourceLink = resourceLink; }

    public int getModuleOrder() { return moduleOrder; }
    public void setModuleOrder(int moduleOrder) { this.moduleOrder = moduleOrder; }
}
