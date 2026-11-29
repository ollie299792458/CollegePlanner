package com.ollieapps.collegeplanner.Backend;

public class HomeworkItem {
    private String data;
    private String dueDate;
    private long id;
    private String priority;
    private String subject;
    private String teacher;

    public void setId(long id) {
        this.id = id;
    }

    public void setTeacher(String teacher) {
        this.teacher = teacher;
    }

    public void setSubject(String subject) {
        this.subject = subject;
    }

    public void setPriority(String priority) {
        this.priority = priority;
    }

    public void setData(String data) {
        this.data = data;
    }

    public void setDueDate(String dueDate) {
        this.dueDate = dueDate;
    }

    public String getSubject() {
        return this.subject != null ? this.subject : "";
    }

    public String getTeacher() {
        return this.teacher != null ? this.teacher : "";
    }

    public String getDueDate() {
        return this.dueDate != null ? this.dueDate : "";
    }

    public String getData() {
        return this.data != null ? this.data : "";
    }

    public String getPriority() {
        return this.priority;
    }

    public long getId() {
        return this.id;
    }
}
