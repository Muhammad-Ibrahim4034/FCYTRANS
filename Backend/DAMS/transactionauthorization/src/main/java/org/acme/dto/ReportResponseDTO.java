package org.acme.dto;

import java.math.BigDecimal;

public class ReportResponseDTO {

    private String ftrID;
    private String branchCode;
    private String branchName;
    private String accountTitle;
    private String accountNumber;
    private String currencyCode;
    private BigDecimal amount;
    private String posterName;
    private String posterID;
    private String authorizerName;
    private String authorizerID;

    public ReportResponseDTO() {
    }

    public ReportResponseDTO(
            String ftrID,
            String branchCode,
            String branchName,
            String accountTitle,
            String accountNumber,
            String currencyCode,
            BigDecimal amount,
            String posterName,
            String posterID,
            String authorizerName,
            String authorizerID) {

        this.ftrID = ftrID;
        this.branchCode = branchCode;
        this.branchName = branchName;
        this.accountTitle = accountTitle;
        this.accountNumber = accountNumber;
        this.currencyCode = currencyCode;
        this.amount = amount;
        this.posterName = posterName;
        this.posterID = posterID;
        this.authorizerName = authorizerName;
        this.authorizerID = authorizerID;
    }

    public String getFtrID() {
        return ftrID;
    }

    public void setFtrID(String ftrID) {
        this.ftrID = ftrID;
    }

    public String getBranchCode() {
        return branchCode;
    }

    public void setBranchCode(String branchCode) {
        this.branchCode = branchCode;
    }

    public String getBranchName() {
        return branchName;
    }

    public void setBranchName(String branchName) {
        this.branchName = branchName;
    }

    public String getAccountTitle() {
        return accountTitle;
    }

    public void setAccountTitle(String accountTitle) {
        this.accountTitle = accountTitle;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public void setAccountNumber(String accountNumber) {
        this.accountNumber = accountNumber;
    }

    public String getCurrencyCode() {
        return currencyCode;
    }

    public void setCurrencyCode(String currencyCode) {
        this.currencyCode = currencyCode;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public String getPosterName() {
        return posterName;
    }

    public void setPosterName(String posterName) {
        this.posterName = posterName;
    }

    public String getPosterID() {
        return posterID;
    }

    public void setPosterID(String posterID) {
        this.posterID = posterID;
    }

    public String getAuthorizerName() {
        return authorizerName;
    }

    public void setAuthorizerName(String authorizerName) {
        this.authorizerName = authorizerName;
    }

    public String getAuthorizerID() {
        return authorizerID;
    }

    public void setAuthorizerID(String authorizerID) {
        this.authorizerID = authorizerID;
    }
}