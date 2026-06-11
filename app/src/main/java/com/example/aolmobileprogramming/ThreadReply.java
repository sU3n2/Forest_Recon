package com.example.aolmobileprogramming;

public class ThreadReply {

    private String updateText;
    private long timestamp;
    private String imageUri;

    public ThreadReply(String updateText, String imageUri) {
        this.updateText = updateText;
        this.imageUri = imageUri;
        this.timestamp = System.currentTimeMillis();
    }

    public String getUpdateText() {
        return updateText != null ? updateText : "";
    }

    public long getTimestamp() {
        return timestamp;
    }

    public String getImageUri() {
        return imageUri;
    }
}