package com.example.aolmobileprogramming;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class Post {

    // ✅ NEW: stable ID (fixes crash from indexOf)
    public String id = UUID.randomUUID().toString();

    public String topic;
    public String description;
    public double lat;
    public double lng;
    public String imageUri;

    private List<ThreadReply> replies = new ArrayList<>();
    private boolean isDiscontinued = false;
    private long discontinuedTimestamp = 0;

    public Post(String topic, String description, double lat, double lng, String imageUri) {
        this.topic = topic;
        this.description = description;
        this.lat = lat;
        this.lng = lng;
        this.imageUri = imageUri;
    }

    public List<ThreadReply> getReplies() {
        return replies;
    }

    public void addReply(ThreadReply reply) {
        replies.add(reply);
    }

    public boolean isDiscontinued() {
        return isDiscontinued;
    }

    public void discontinue() {
        isDiscontinued = true;
        discontinuedTimestamp = System.currentTimeMillis();
    }

    public long getDiscontinuedTimestamp() {
        return discontinuedTimestamp;
    }
}