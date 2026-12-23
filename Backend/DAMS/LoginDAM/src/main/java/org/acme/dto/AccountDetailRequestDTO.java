package org.acme.dto;

public class AccountDetailRequestDTO 
{
    String branchCD;
    String currencyCode;
    String accNo;
    String userID;

    public String getBranchCD() {
        return branchCD;
    }
    public void setBranchCD(String branchCD) {
        this.branchCD = branchCD;
    }
    public String getCurrencyCode() {
        return currencyCode;
    }
    public void setCurrencyCode(String currencyCode) {
        this.currencyCode = currencyCode;
    }
    public String getAccNo() {
        return accNo;
    }
    public void setAccNo(String accNo) {
        this.accNo = accNo;
    }
    public String getUserID() {
        return userID;
    }
    public void setUserID(String userID) {
        this.userID = userID;
    }
    public AccountDetailRequestDTO(String branchCD, String currencyCode, String accNo, String userID) {
        this.branchCD = branchCD;
        this.currencyCode = currencyCode;
        this.accNo = accNo;
        this.userID = userID;
    }
    @Override
    public String toString() {
        return "AccountDetailRequestDTO [branchCD=" + branchCD + ", currencyCode=" + currencyCode + ", accNo=" + accNo
                + ", userID=" + userID + "]";
    }

    
}
