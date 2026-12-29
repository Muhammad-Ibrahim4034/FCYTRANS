package org.acme.dto;

public class GetUserTransactionsRequestDTO 
{
    String posterID;
    String loggedInUserID;
    String loggedInBranchCD;
    public String getPosterID() {
        return posterID;
    }
    public void setPosterID(String posterID) {
        this.posterID = posterID;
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
    public GetUserTransactionsRequestDTO(String posterID, String loggedInUserID, String loggedInBranchCD) {
        this.posterID = posterID;
        this.loggedInUserID = loggedInUserID;
        this.loggedInBranchCD = loggedInBranchCD;
    }
    @Override
    public String toString() {
        return "GetUserTransactionsRequestDTO [posterID=" + posterID + ", loggedInUserID=" + loggedInUserID
                + ", loggedInBranchCD=" + loggedInBranchCD + "]";
    }
    
}
