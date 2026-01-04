package com.example.myapplication.model;

public class Message {
    private long id;
    private long fromId;
    private long toId;
    private long itemId;
    private String body;
    private long time;

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public long getFromId() { return fromId; }
    public void setFromId(long fromId) { this.fromId = fromId; }
    public long getToId() { return toId; }
    public void setToId(long toId) { this.toId = toId; }
    public long getItemId() { return itemId; }
    public void setItemId(long itemId) { this.itemId = itemId; }
    public String getBody() { return body; }
    public void setBody(String body) { this.body = body; }
    public long getTime() { return time; }
    public void setTime(long time) { this.time = time; }
}

