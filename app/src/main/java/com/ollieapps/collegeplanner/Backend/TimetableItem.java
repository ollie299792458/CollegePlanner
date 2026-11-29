package com.ollieapps.collegeplanner.Backend;

public class TimetableItem {
    private String colour;
    private int id;
    private String room;
    private String subject;
    private String teacher;

    public String getTeacher() {
        return this.teacher != null ? this.teacher : "";
    }

    public String getSubject() {
        return this.subject != null ? this.subject : "";
    }

    public int getId() {
        return this.id;
    }

    public String getRoom() {
        return this.room != null ? this.room : "";
    }

    public void setId(int id) {
        this.id = id;
    }

    public void setTeacher(String teacher) {
        this.teacher = teacher;
    }

    public void setSubject(String subject) {
        this.subject = subject;
    }

    public void setRoom(String room) {
        this.room = room;
    }

    public void setColour(String colour) {
        this.colour = colour;
    }

    public String getColour() {
        return this.colour;
    }
}
