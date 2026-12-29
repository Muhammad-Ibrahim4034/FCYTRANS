package org.acme.dto;

public class loginRequestDTO {

    private String branchID;
    private String userID;
    private String password;

    public loginRequestDTO() {
    }

    public loginRequestDTO(String branchID, String userID, String password) {
        this.branchID = branchID;
        this.userID = userID;
        this.password = password;
    }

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
}