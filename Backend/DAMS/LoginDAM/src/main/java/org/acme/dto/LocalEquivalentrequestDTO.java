package org.acme.dto;

public class LocalEquivalentrequestDTO 
{
    String loggedInBranchCD;
    String loggedInUserID;
    String amount;
    String exg_rate;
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
    public String getAmount() {
        return amount;
    }
    public void setAmount(String amount) {
        this.amount = amount;
    }
    public String getExg_rate() {
        return exg_rate;
    }
    public void setExg_rate(String exg_rate) {
        this.exg_rate = exg_rate;
    }
    public LocalEquivalentrequestDTO(String loggedInBranchCD, String loggedInUserID, String amount, String exg_rate) {
        this.loggedInBranchCD = loggedInBranchCD;
        this.loggedInUserID = loggedInUserID;
        this.amount = amount;
        this.exg_rate = exg_rate;
    }
    @Override
    public String toString() {
        return "LocalEquivalentrequestDTO [loggedInBranchCD=" + loggedInBranchCD + ", loggedInUserID=" + loggedInUserID
                + ", amount=" + amount + ", exg_rate=" + exg_rate + "]";
    }

    
}
