package org.acme.dto;

public class BatchRequestDTO {

    String branchID;
    String userID;
    String password;

    public String getBranchID() {
        return branchID;
    }
    public void setBranchID(String branchID) {
        this.branchID = branchID;
    }
    public String getUserID() {
        return userID;
    }
    public void setUserID(String userID) {
        this.userID = userID;
    }
    public String getPassword() {
        return password;
    }
    public void setPassword(String password) {
        this.password = password;
    }
    @Override
    public String toString() {
        return "BatchOpenRequestDTO [branchID=" + branchID + ", userID=" + userID + ", password=" + password + "]";
    }
    public BatchRequestDTO(String branchID, String userID, String password) {
        this.branchID = branchID;
        this.userID = userID;
        this.password = password;
    }
    
}
