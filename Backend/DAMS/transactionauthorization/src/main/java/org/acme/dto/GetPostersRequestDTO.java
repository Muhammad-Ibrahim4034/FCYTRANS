package org.acme.dto;

public class GetPostersRequestDTO {

    private String loggedInBranchCD;
    private String loggedInUserID;

    public GetPostersRequestDTO() {
    }

    public String getLoggedInBranchCD() {
        return loggedInBranchCD;
    }

    public void setLoggedInBranchCD(String loggedInBranchCD) {
        this.loggedInBranchCD = loggedInBranchCD;
    }

    public String getLoggedInUserID() {
        return loggedInUserID;
    }

    public void setLoggedInUserID(String loggedInUserID) {
        this.loggedInUserID = loggedInUserID;
    }

    public GetPostersRequestDTO(String loggedInBranchCD, String loggedInUserID) {
        this.loggedInBranchCD = loggedInBranchCD;
        this.loggedInUserID = loggedInUserID;
    }

    @Override
    public String toString() {
        return "GetPostersRequestDTO [loggedInBranchCD=" + loggedInBranchCD
                + ", loggedInUserID=" + loggedInUserID + "]";
    }
}