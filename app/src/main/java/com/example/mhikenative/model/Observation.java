package com.example.mhikenative.model;

public class Observation {
    private long id;
    private long hikeId;

    private String text;
    private String time;
    private String comments;

    public Observation() {}

    public Observation(long id, long hikeId, String text, String time, String comments) {
        this.id = id;
        this.hikeId = hikeId;
        this.text = text;
        this.time = time;
        this.comments = comments;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public long getHikeId() { return hikeId; }
    public void setHikeId(long hikeId) { this.hikeId = hikeId; }

    public String getText() { return text; }
    public void setText(String text) { this.text = text; }

    public String getTime() { return time; }
    public void setTime(String time) { this.time = time; }

    public String getComments() { return comments; }
    public void setComments(String comments) { this.comments = comments; }
}
