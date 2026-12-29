package org.acme.dto;

public class ReportRequestDTO {

    private String loggedInUserID;
    private String loggedInBranchCD;

    public ReportRequestDTO() {
    }

    public ReportRequestDTO(
            String loggedInUserID,
            String loggedInBranchCD) {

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