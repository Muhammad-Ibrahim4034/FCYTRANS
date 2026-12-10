package org.acme.dto;

public class UserInfo {

    int userID;
    String Name;
    public UserInfo(int userID, String name, String lastlogin) {
        this.userID = userID;
        Name = name;
        Lastlogin = lastlogin;
    }
    public int getUserID() {
        return userID;
    }
    @Override
    public String toString() {
        return "UserInfo [userID=" + userID + ", Name=" + Name + ", Lastlogin=" + Lastlogin + "]";
    }
    public void setUserID(int userID) {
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
