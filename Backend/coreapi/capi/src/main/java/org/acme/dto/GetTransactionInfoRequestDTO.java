
package org.acme.dto;

public class GetTransactionInfoRequestDTO {

    private String ftrID;
    private String loggedInUserID;
    private String loggedInBranchCD;

    public GetTransactionInfoRequestDTO() {
    }

    public GetTransactionInfoRequestDTO(
            String ftrID,
            String loggedInUserID,
            String loggedInBranchCD) {

        this.ftrID = ftrID;
        this.loggedInUserID = loggedInUserID;
        this.loggedInBranchCD = loggedInBranchCD;
    }

    public String getFtrID() {
        return ftrID;
    }

    public void setFtrID(String ftrID) {
        this.ftrID = ftrID;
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
