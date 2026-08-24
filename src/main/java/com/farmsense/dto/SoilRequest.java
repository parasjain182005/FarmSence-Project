package com.farmsense.dto;

/** SoilRequest — for AI soil analysis. */
public class SoilRequest {
    private Double nitrogen;
    private Double phosphorus;
    private Double potassium;
    private Double ph;
    private Double moisture;
    private String crop;
    private String lang;

    public Double getNitrogen() { return nitrogen; }
    public void setNitrogen(Double nitrogen) { this.nitrogen = nitrogen; }
    public Double getPhosphorus() { return phosphorus; }
    public void setPhosphorus(Double phosphorus) { this.phosphorus = phosphorus; }
    public Double getPotassium() { return potassium; }
    public void setPotassium(Double potassium) { this.potassium = potassium; }
    public Double getPh() { return ph; }
    public void setPh(Double ph) { this.ph = ph; }
    public Double getMoisture() { return moisture; }
    public void setMoisture(Double moisture) { this.moisture = moisture; }
    public String getCrop() { return crop; }
    public void setCrop(String crop) { this.crop = crop; }
    public String getLang() { return lang; }
    public void setLang(String lang) { this.lang = lang; }
}
