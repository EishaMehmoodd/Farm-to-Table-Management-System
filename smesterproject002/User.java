package org.example.smesterproject002;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.Serializable;
import java.util.ArrayList;

public abstract class User implements Serializable {
    private static final long serialVersionUID = 1L;

    protected String name;
    protected String id;
    protected String contactNumber;
    protected String username;
    protected String password;

    // Notification History
    protected ArrayList<String> notificationLog;

    public User(String name, String id, String contactNumber, String username, String password) {
        this.name = name;
        this.id = id;
        this.contactNumber = contactNumber;
        this.username = username;
        this.password = password;
        this.notificationLog = new ArrayList<>();
    }

    // --- MAGIC FIX: FILE LOAD HOTAY HI LIST BANAO ---
    private void readObject(ObjectInputStream ois) throws ClassNotFoundException, IOException {
        ois.defaultReadObject(); // Normal data load karo
        // Agar load karnay ke baad list null hai, to new banao
        if (this.notificationLog == null) {
            this.notificationLog = new ArrayList<>();
        }
    }

    public String getName() { return name; }
    public String getId() { return id; }
    public String getContact() { return contactNumber; }
    public String getUsername() { return username; }

    public boolean checkPassword(String inputPass) {
        return this.password.equals(inputPass);
    }

    public void addNotification(String msg) {
        if (this.notificationLog == null) this.notificationLog = new ArrayList<>();
        this.notificationLog.add(msg);
    }

    public ArrayList<String> getNotificationLog() {
        if (this.notificationLog == null) this.notificationLog = new ArrayList<>();
        return notificationLog;
    }
}