package org.acme.dto;

public class AccountRequestDTO {

    private String branchCode;
    private String currencyCode;
    private String accountNumber;
    private String accountIdentifierType;
    private String loggedInUserID;
    private String loggedInBranchCD;

    public AccountRequestDTO() {
    }

    public AccountRequestDTO(String branchCode, String currencyCode, String accountNumber,String accountIdentifierType, String loggedInUserID,String loggedInBranchCD) {
        this.branchCode = branchCode;
        this.currencyCode = currencyCode;
        this.accountNumber = accountNumber;
        this.accountIdentifierType=accountIdentifierType;
        this.loggedInUserID = loggedInUserID;
        this.loggedInBranchCD=loggedInBranchCD;
    }

    public String getBranchCode() {
        return branchCode;
    }

    public void setBranchCode(String branchCode) {
        this.branchCode = branchCode;
    }

    public String getCurrencyCode() {
        return currencyCode;
    }

    public void setCurrencyCode(String currencyCode) {
        this.currencyCode = currencyCode;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public void setAccountNumber(String accountNumber) {
        this.accountNumber = accountNumber;
    }

    public String getAccountIdentifierType() {
        return accountIdentifierType;
    }

    public void setAccountIdentifierType(String accountIdentifierType) {
        this.accountIdentifierType = accountIdentifierType;
    }

    @Override
    public String toString() {
        return "AccountRequestDTO [branchCode=" + branchCode + ", currencyCode=" + currencyCode + ", accountNumber="
                + accountNumber + ", userID=" + loggedInUserID + "]";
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