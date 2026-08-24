package com.farmsense.dto;

/** TasksRequest — for AI 7-day task calendar. */
public class TasksRequest {
    private String crop;
    private String stage;
    private String lang;

    public String getCrop() { return crop; }
    public void setCrop(String crop) { this.crop = crop; }
    public String getStage() { return stage; }
    public void setStage(String stage) { this.stage = stage; }
    public String getLang() { return lang; }
    public void setLang(String lang) { this.lang = lang; }
}
