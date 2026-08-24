package com.farmsense.dto;

/** DiagnosisRequest — for saving a new diagnosis. */
public class DiagnosisRequest {
    private String crop;
    private String diagnosis;
    private String severity;
    private String imageThumb;

    public String getCrop() { return crop; }
    public void setCrop(String crop) { this.crop = crop; }
    public String getDiagnosis() { return diagnosis; }
    public void setDiagnosis(String diagnosis) { this.diagnosis = diagnosis; }
    public String getSeverity() { return severity; }
    public void setSeverity(String severity) { this.severity = severity; }
    public String getImageThumb() { return imageThumb; }
    public void setImageThumb(String imageThumb) { this.imageThumb = imageThumb; }
}
