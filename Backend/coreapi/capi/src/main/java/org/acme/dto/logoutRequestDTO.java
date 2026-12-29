
package org.acme.dto;

public class logoutRequestDTO {

    private String loggedInUserID;
    private String loggedInBranchCD;
    private String batchID;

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

    public String getBatchID() {
        return batchID;
    }

    public void setBatchID(String batchID) {
        this.batchID = batchID;
    }

    public logoutRequestDTO(String loggedInUserID,
                            String loggedInBranchCD,
                            String batchID) {
        this.loggedInUserID = loggedInUserID;
        this.loggedInBranchCD = loggedInBranchCD;
        this.batchID = batchID;
    }

    public logoutRequestDTO() {
    }

    @Override
    public String toString() {
        return "logoutRequestDTO [loggedInUserID=" + loggedInUserID
                + ", loggedInBranchCD=" + loggedInBranchCD
                + ", batchID=" + batchID + "]";
    }
}
