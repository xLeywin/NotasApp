package com.example.notas.feature;

public class Note {

    private long id;
    private String title; // Title is optional
    private String body;

    public Note() {

    }

    public Note(String title, String body) {
        this.title = title;
        this.body = body;
    }

    public Note(long id, String title, String body) {
        this.id = id;
        this.title = title;
        this.body = body;
    }

    public boolean hasTitle() {
        return title != null && !title.isEmpty();
    }

    // Getters and Setters
    public long getId() {
        return id;
    }
    public void setId(long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }
    public void setTitle(String title) {
        this.title = title;
    }

    public String getBody() {
        return body;
    }
    public void setBody(String body) {
        this.body = body;
    }
}