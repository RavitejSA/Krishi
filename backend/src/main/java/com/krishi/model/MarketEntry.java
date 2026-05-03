package com.krishi.model;

public class MarketEntry {
    private String crop;
    private String mandi;
    private String state;
    private double min;
    private double max;
    private double modal;

    public MarketEntry() {
    }

    public MarketEntry(String crop, String mandi, String state, double min, double max, double modal) {
        this.crop = crop;
        this.mandi = mandi;
        this.state = state;
        this.min = min;
        this.max = max;
        this.modal = modal;
    }

    public String getCrop() {
        return crop;
    }

    public void setCrop(String crop) {
        this.crop = crop;
    }

    public String getMandi() {
        return mandi;
    }

    public void setMandi(String mandi) {
        this.mandi = mandi;
    }

    public String getState() {
        return state;
    }

    public void setState(String state) {
        this.state = state;
    }

    public double getMin() {
        return min;
    }

    public void setMin(double min) {
        this.min = min;
    }

    public double getMax() {
        return max;
    }

    public void setMax(double max) {
        this.max = max;
    }

    public double getModal() {
        return modal;
    }

    public void setModal(double modal) {
        this.modal = modal;
    }
}
