package com.farmsense.dto;

/** ImageRequest — for AI image diagnosis (JSON body mode). */
public class ImageRequest {
    private String image;      // base64 encoded image
    private String mimeType;   // e.g., "image/jpeg"
    private String lang;

    public String getImage() { return image; }
    public void setImage(String image) { this.image = image; }
    public String getMimeType() { return mimeType; }
    public void setMimeType(String mimeType) { this.mimeType = mimeType; }
    public String getLang() { return lang; }
    public void setLang(String lang) { this.lang = lang; }
}
