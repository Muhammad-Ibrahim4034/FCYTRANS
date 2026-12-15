package org.acme.dto;

public class AccountRequestDTO {

    private String branchCode;
    private String currencyCode;
    private String accountNumber;

    public AccountRequestDTO() {
    }

    public AccountRequestDTO(String branchCode, String currencyCode, String accountNumber) {
        this.branchCode = branchCode;
        this.currencyCode = currencyCode;
        this.accountNumber = accountNumber;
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

    @Override
    public String toString() {
        return "AccountRequestDTO [branchCode=" + branchCode
                + ", currencyCode=" + currencyCode
                + ", accountNumber=" + accountNumber + "]";
    }
}