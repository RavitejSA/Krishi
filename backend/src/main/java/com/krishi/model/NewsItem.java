package com.krishi.model;

public class NewsItem {
    private Long id;
    private String title;
    private String summary;
    private String category;

    public NewsItem() {
    }

    public NewsItem(String title, String summary, String category) {
        this.title = title;
        this.summary = summary;
        this.category = category;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getSummary() {
        return summary;
    }

    public void setSummary(String summary) {
        this.summary = summary;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }
}
