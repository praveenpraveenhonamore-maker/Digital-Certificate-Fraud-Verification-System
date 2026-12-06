package com.certverify.model;

public class User {
    private int id; private String name, email, passwordHash, role; private boolean approved;
    public int getId() { return id; } public void setId(int v) { id = v; }
    public String getName() { return name; } public void setName(String v) { name = v; }
    public String getEmail() { return email; } public void setEmail(String v) { email = v; }
    public String getPasswordHash() { return passwordHash; } public void setPasswordHash(String v) { passwordHash = v; }
    public String getRole() { return role; } public void setRole(String v) { role = v; }
    public boolean isApproved() { return approved; } public void setApproved(boolean v) { approved = v; }
}
