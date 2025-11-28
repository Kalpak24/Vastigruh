package com.example.vastigruha;

public class NoticeModel {
    private String id;
    private String notice;

    public void setId(String id) {
        this.id = id;
    }

    public void setNotice(String notice) {
        this.notice = notice;
    }

    public NoticeModel() {
        // Default constructor required for Firebase
    }

    public NoticeModel(String id, String notice) {
        this.id = id;
        this.notice = notice;
    }

    public String getId() {
        return id;
    }

    public String getNotice() {
        return notice;
    }
}
