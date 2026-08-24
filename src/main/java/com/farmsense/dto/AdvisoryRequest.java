package com.farmsense.dto;

/** AdvisoryRequest — for AI farming advice. */
public class AdvisoryRequest {
    private String question;
    private String crop;
    private String lang;

    public String getQuestion() { return question; }
    public void setQuestion(String question) { this.question = question; }
    public String getCrop() { return crop; }
    public void setCrop(String crop) { this.crop = crop; }
    public String getLang() { return lang; }
    public void setLang(String lang) { this.lang = lang; }
}
