package com.farmsense.dto;

/** MarketRequest — for AI market insights. */
public class MarketRequest {
    private String crop;
    private String lang;

    public String getCrop() { return crop; }
    public void setCrop(String crop) { this.crop = crop; }
    public String getLang() { return lang; }
    public void setLang(String lang) { this.lang = lang; }
}
