package org.acme.dto;



public class CurrencyRequestDTO {

    private String loggedInUserID;
    private String loggedInBranchCD;

    public CurrencyRequestDTO(String loggedInUserID, String loggedInBranchCD) {
        this.loggedInUserID = loggedInUserID;
        this.loggedInBranchCD = loggedInBranchCD;
    }

    public String getLoggedInUserID() {
        return loggedInUserID;
    }

    public void setLoggedInUserID(String loggedInUserID) {
        this.loggedInUserID = loggedInUserID;
    }

    public String getLoggedInBranchCD() {
        return loggedInBranchCD;
    }

    public void setLoggedInBranchCD(String loggedInBranchCD) {
        this.loggedInBranchCD = loggedInBranchCD;
    }
}