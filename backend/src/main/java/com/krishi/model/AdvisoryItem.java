package com.krishi.model;

public class AdvisoryItem {
    private Long id;
    private String crop;
    private String title;
    private String description;
    private String recommendation;
    private String safety;

    public AdvisoryItem() {
    }

    public AdvisoryItem(String crop, String title, String description, String recommendation, String safety) {
        this.crop = crop;
        this.title = title;
        this.description = description;
        this.recommendation = recommendation;
        this.safety = safety;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCrop() {
        return crop;
    }

    public void setCrop(String crop) {
        this.crop = crop;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getRecommendation() {
        return recommendation;
    }

    public void setRecommendation(String recommendation) {
        this.recommendation = recommendation;
    }

    public String getSafety() {
        return safety;
    }

    public void setSafety(String safety) {
        this.safety = safety;
    }
}
