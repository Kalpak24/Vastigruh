//package com.mohitladhe.vastigruha;
//
//import java.util.List;
//
//public class ComplaintModel {
//    private String title;
//    private String description;
//    private List<String> imageUrls;
//    private String timestamp; // Added timestamp field
//
//    // Constructor
//    public ComplaintModel() {
//        this.title = title;
//        this.description = description;
//        this.imageUrls = imageUrls;
//        this.timestamp = timestamp;
//    }
//
//    // Getters and Setters
//    public String getTitle() {
//        return title;
//    }
//
//    public void setTitle(String title) {
//        this.title = title;
//    }
//
//    public String getDescription() {
//        return description;
//    }
//
//    public void setDescription(String description) {
//        this.description = description;
//    }
//
//    public List<String> getImageUrls() {
//        return imageUrls;
//    }
//
//    public void setImageUrls(List<String> imageUrls) {
//        this.imageUrls = imageUrls;
//    }
//
//    public String getTimestamp() {
//        return timestamp;
//    }
//
//    public void setTimestamp(String timestamp) {
//        this.timestamp = timestamp;
//    }
//}


package com.example.vastigruha;

import java.util.List;

public class ComplaintModel {
    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    private String name;

    public String getComplaintKey() {
        return complaintKey;
    }

    public void setComplaintKey(String complaintKey) {
        this.complaintKey = complaintKey;
    }

    private String complaintKey;
    private String complaintId;
    private String title;
    private String description;
    private List<String> imageUrls;
    private String email;
    private String timestamp;

    // Default constructor (required for Firebase)
    public ComplaintModel() {
    }

    // Parameterized constructor
    public ComplaintModel(String complaintId, String title, String description, List<String> imageUrls, String email, String timestamp) {
        this.complaintId = complaintId;
        this.title = title;
        this.description = description;
        this.imageUrls = imageUrls;
        this.email = email;
        this.timestamp = timestamp;
    }

    // Getters and Setters
    public String getComplaintId() {
        return complaintId;
    }

    public void setComplaintId(String complaintId) {
        this.complaintId = complaintId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public List<String> getImageUrls() {
        return imageUrls;
    }

    public void setImageUrls(List<String> imageUrls) {
        this.imageUrls = imageUrls;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(String timestamp) {
        this.timestamp = timestamp;
    }
}
