package com.farmsense.dto;

/** YieldRequest — for AI yield prediction. */
public class YieldRequest {
    private String crop;
    private String area;
    private String soilType;
    private String irrigationType;
    private String season;
    private String state;
    private String lang;

    public String getCrop() { return crop; }
    public void setCrop(String crop) { this.crop = crop; }
    public String getArea() { return area; }
    public void setArea(String area) { this.area = area; }
    public String getSoilType() { return soilType; }
    public void setSoilType(String soilType) { this.soilType = soilType; }
    public String getIrrigationType() { return irrigationType; }
    public void setIrrigationType(String irrigationType) { this.irrigationType = irrigationType; }
    public String getSeason() { return season; }
    public void setSeason(String season) { this.season = season; }
    public String getState() { return state; }
    public void setState(String state) { this.state = state; }
    public String getLang() { return lang; }
    public void setLang(String lang) { this.lang = lang; }
}
