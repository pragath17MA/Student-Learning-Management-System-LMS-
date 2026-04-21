package com.lms.model;

public class Course {
    private int id;
    private String title;
    private String description;
    private String instructorName;
    private String thumbnailUrl;

    // Optional for joining
    private int enrolledStudents;
    private int progress; 

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getInstructorName() { return instructorName; }
    public void setInstructorName(String instructorName) { this.instructorName = instructorName; }

    public String getThumbnailUrl() { return thumbnailUrl; }
    public void setThumbnailUrl(String thumbnailUrl) { this.thumbnailUrl = thumbnailUrl; }

    public int getEnrolledStudents() { return enrolledStudents; }
    public void setEnrolledStudents(int enrolledStudents) { this.enrolledStudents = enrolledStudents; }
    
    public int getProgress() { return progress; }
    public void setProgress(int progress) { this.progress = progress; }
}
