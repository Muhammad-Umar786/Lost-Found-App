package com.example.myapplication.model;

public class Report {
    private long id;
    private long userId;
    private String type;
    private String body;
    private long time;

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public long getUserId() { return userId; }
    public void setUserId(long userId) { this.userId = userId; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public String getBody() { return body; }
    public void setBody(String body) { this.body = body; }
    public long getTime() { return time; }
    public void setTime(long time) { this.time = time; }
}

