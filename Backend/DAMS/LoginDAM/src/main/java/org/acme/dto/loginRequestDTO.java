package org.acme.dto;

public class loginRequestDTO {
    int branchID;
    int userID;
    String password;
    public int getBranchID() {
        return branchID;
    }
    public void setBranchID(int branchID) {
        this.branchID = branchID;
    }
    public int getUserID() {
        return userID;
    }
    public void setUserID(int userID) {
        this.userID = userID;
    }
    public String getPassword() {
        return password;
    }
    public void setPassword(String password) {
        this.password = password;
    }
    public loginRequestDTO(int branchID, int userID, String password) {
        this.branchID = branchID;
        this.userID = userID;
        this.password = password;
    }
    @Override
    public String toString() {
        return "loginRequestDTO [branchID=" + branchID + ", userID=" + userID + ", password=" + password + "]";
    }

    
    
}
