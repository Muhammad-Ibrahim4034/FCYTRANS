package org.acme.dto;

public class ChequeValidationReqeustDTO 
{
    String accNo;
    String currencyCode;
    String amount;
    String chequeNo;
    String chequeDate;
    String remarks;
    String branchCD;
    String userID;
    
    public String getAccNo() {
        return accNo;
    }
    public void setAccNo(String accNo) {
        this.accNo = accNo;
    }
    public String getCurrencyCode() {
        return currencyCode;
    }
    public void setCurrencyCode(String currencyCode) {
        this.currencyCode = currencyCode;
    }
    public String getAmount() {
        return amount;
    }
    public void setAmount(String amount) {
        this.amount = amount;
    }
    public String getChequeNo() {
        return chequeNo;
    }
    public void setChequeNo(String chequeNo) {
        this.chequeNo = chequeNo;
    }
    public String getChequeDate() {
        return chequeDate;
    }
    public void setChequeDate(String chequeDate) {
        this.chequeDate = chequeDate;
    }
    public String getRemarks() {
        return remarks;
    }
    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }
    public String getBranchCD() {
        return branchCD;
    }
    public void setBranchCD(String branchCD) {
        this.branchCD = branchCD;
    }
    public String getUserID() {
        return userID;
    }
    public void setUserID(String userID) {
        this.userID = userID;
    }
    public ChequeValidationReqeustDTO(String accNo, String currencyCode, String amount, String chequeNo,
            String chequeDate, String remarks, String branchCD, String userID) {
        this.accNo = accNo;
        this.currencyCode = currencyCode;
        this.amount = amount;
        this.chequeNo = chequeNo;
        this.chequeDate = chequeDate;
        this.remarks = remarks;
        this.branchCD = branchCD;
        this.userID = userID;
    }
    @Override
    public String toString() {
        return "ChequeValidationReqeustDTO [accNo=" + accNo + ", currencyCode=" + currencyCode + ", amount=" + amount
                + ", chequeNo=" + chequeNo + ", chequeDate=" + chequeDate + ", remarks=" + remarks + ", branchCD="
                + branchCD + ", userID=" + userID + "]";
    }

    
}
