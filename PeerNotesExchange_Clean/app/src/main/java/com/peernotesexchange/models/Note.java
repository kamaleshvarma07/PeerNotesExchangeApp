package com.peernotesexchange.models;

public class Note {
    private int id;
    private String title;
    private String description;
    private String filePath;
    private String fileType; // "pdf" or "image"
    private String uploadDate;
    private int userId;
    private String uploaderName;

    public Note() {}

    public Note(int id, String title, String description, String filePath,
                String fileType, String uploadDate, int userId, String uploaderName) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.filePath = filePath;
        this.fileType = fileType;
        this.uploadDate = uploadDate;
        this.userId = userId;
        this.uploaderName = uploaderName;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getFilePath() { return filePath; }
    public void setFilePath(String filePath) { this.filePath = filePath; }

    public String getFileType() { return fileType; }
    public void setFileType(String fileType) { this.fileType = fileType; }

    public String getUploadDate() { return uploadDate; }
    public void setUploadDate(String uploadDate) { this.uploadDate = uploadDate; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public String getUploaderName() { return uploaderName; }
    public void setUploaderName(String uploaderName) { this.uploaderName = uploaderName; }
}
