package org.acme.dto;

public class GetAuthExceptionRequestDTO 
{
    private String loggedInBranchCD;
    private String loggedInUserID;
    private String ftr_id;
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
    public String getFtr_id() {
        return ftr_id;
    }
    public void setFtr_id(String ftr_id) {
        this.ftr_id = ftr_id;
    }
    public GetAuthExceptionRequestDTO(String loggedInBranchCD, String loggedInUserID, String ftr_id) {
        this.loggedInBranchCD = loggedInBranchCD;
        this.loggedInUserID = loggedInUserID;
        this.ftr_id = ftr_id;
    }
    @Override
    public String toString() {
        return "GetAuthExceptionRequestDTO [loggedInBranchCD=" + loggedInBranchCD + ", loggedInUserID=" + loggedInUserID
                + ", ftr_id=" + ftr_id + "]";
    }

}
