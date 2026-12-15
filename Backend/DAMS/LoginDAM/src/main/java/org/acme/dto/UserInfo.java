package org.acme.dto;

public class UserInfo {

    String userID;
    String Name;
    public UserInfo(String userID, String name, String lastlogin) {
        this.userID = userID;
        Name = name;
        Lastlogin = lastlogin;
    }
    public String getUserID() {
        return userID;
    }
    @Override
    public String toString() {
        return "UserInfo [userID=" + userID + ", Name=" + Name + ", Lastlogin=" + Lastlogin + "]";
    }
    public void setUserID(String userID) {
        this.userID = userID;
    }
    public String getName() {
        return Name;
    }
    public void setName(String name) {
        Name = name;
    }
    public String getLastlogin() {
        return Lastlogin;
    }
    public void setLastlogin(String lastlogin) {
        Lastlogin = lastlogin;
    }
    String Lastlogin;

    
    
}
