package org.acme.dto;

import org.acme.utils.ResponseParam;
import org.acme.utils.Table;

public class BatchOpenResponseDTO {

    @Table(column = "USER_ID")
    @ResponseParam(name = "userID")
    int userID;

    @Table(column = "BRANCH_ID")
    @ResponseParam(name = "branchID")
    int branchID;

    @Table(column = "PASSWORD")
    @ResponseParam(name = "password")
    String password;

    @Table(column = "BATCH_ID")
    @ResponseParam(name = "batchID")
    int batchID;
    
    public BatchOpenResponseDTO(int userID, int branchID, String password, int batchID) {
        this.userID = userID;
        this.branchID = branchID;
        this.password = password;
        this.batchID = batchID;
    }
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
    @Override
    public String toString() {
        return "BatchOpenRequestDTO [userID=" + userID + ", branchID=" + branchID + ", password=" + password
                + ", batchID=" + batchID + "]";
    }
    public int getBatchID() {
        return batchID;
    }
    public void setBatchID(int batchID) {
        this.batchID = batchID;
    }
    
}
