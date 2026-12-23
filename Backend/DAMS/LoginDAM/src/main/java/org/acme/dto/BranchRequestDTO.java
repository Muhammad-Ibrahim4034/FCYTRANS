package org.acme.dto;

public class BranchRequestDTO {

    private String userID;
    private String branchCD;

    public BranchRequestDTO(String userID, String branchCD) {
        this.userID = userID;
        this.branchCD = branchCD;
    }

    public String getUserID() {
        return userID;
    }

    public void setUserID(String userID) {
        this.userID = userID;
    }

    public String getBranchCD() {
        return branchCD;
    }

    public void setBranchCD(String branchCD) {
        this.branchCD = branchCD;
    }
}