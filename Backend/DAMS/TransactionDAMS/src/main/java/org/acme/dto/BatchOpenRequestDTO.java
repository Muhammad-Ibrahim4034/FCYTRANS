package org.acme.dto;

public class BatchOpenRequestDTO {

    int userID;
    int branchID;
    String password;
    public int getUserID() {
        return userID;
    }
    public void setUserID(int userID) {
        this.userID = userID;
    }
    public int getBranchID() {
        return branchID;
    }
    public void setBranchID(int branchID) {
        this.branchID = branchID;
    }
    public String getPassword() {
        return password;
    }
    public void setPassword(String password) {
        this.password = password;
    }
    public BatchOpenRequestDTO(int userID, int branchID, String password) {
        this.userID = userID;
        this.branchID = branchID;
        this.password = password;
    }
    @Override
    public String toString() {
        return "BatchOpenRequestDTO [userID=" + userID + ", branchID=" + branchID + ", password=" + password + "]";
    }
    
}
