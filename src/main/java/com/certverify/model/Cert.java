package com.certverify.model;

public class Cert {
    private int id, institutionId;
    private String certificateId, studentName, rollNo, course, grade, issueDate, sha256Hash, filePath, status, institutionName, createdAt;
    public int getId() { return id; } public void setId(int v) { id = v; }
    public int getInstitutionId() { return institutionId; } public void setInstitutionId(int v) { institutionId = v; }
    public String getCertificateId() { return certificateId; } public void setCertificateId(String v) { certificateId = v; }
    public String getStudentName() { return studentName; } public void setStudentName(String v) { studentName = v; }
    public String getRollNo() { return rollNo; } public void setRollNo(String v) { rollNo = v; }
    public String getCourse() { return course; } public void setCourse(String v) { course = v; }
    public String getGrade() { return grade; } public void setGrade(String v) { grade = v; }
    public String getIssueDate() { return issueDate; } public void setIssueDate(String v) { issueDate = v; }
    public String getSha256Hash() { return sha256Hash; } public void setSha256Hash(String v) { sha256Hash = v; }
    public String getFilePath() { return filePath; } public void setFilePath(String v) { filePath = v; }
    public String getStatus() { return status; } public void setStatus(String v) { status = v; }
    public String getInstitutionName() { return institutionName; } public void setInstitutionName(String v) { institutionName = v; }
    public String getCreatedAt() { return createdAt; } public void setCreatedAt(String v) { createdAt = v; }
}
