
package org.acme.dto;

public class SignatureRequestDTO {

    private String accountNumber;
    private String accountTitle;

    private String refNo;
    private String instrumentNo;
    private String branchCode;
    private String customerNo;

    private String loggedInUserID;
    private String loggedInBranchCD;

    public SignatureRequestDTO() {
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public void setAccountNumber(String accountNumber) {
        this.accountNumber = accountNumber;
    }

    public String getAccountTitle() {
        return accountTitle;
    }

    public void setAccountTitle(String accountTitle) {
        this.accountTitle = accountTitle;
    }

    public String getRefNo() {
        return refNo;
    }

    public void setRefNo(String refNo) {
        this.refNo = refNo;
    }

    public String getInstrumentNo() {
        return instrumentNo;
    }

    public void setInstrumentNo(String instrumentNo) {
        this.instrumentNo = instrumentNo;
    }

    public String getBranchCode() {
        return branchCode;
    }

    public void setBranchCode(String branchCode) {
        this.branchCode = branchCode;
    }

    public String getCustomerNo() {
        return customerNo;
    }

    public void setCustomerNo(String customerNo) {
        this.customerNo = customerNo;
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

    public SignatureRequestDTO(String accountNumber, String accountTitle, String refNo, String instrumentNo,
            String branchCode, String customerNo, String loggedInUserID, String loggedInBranchCD) {
        this.accountNumber = accountNumber;
        this.accountTitle = accountTitle;
        this.refNo = refNo;
        this.instrumentNo = instrumentNo;
        this.branchCode = branchCode;
        this.customerNo = customerNo;
        this.loggedInUserID = loggedInUserID;
        this.loggedInBranchCD = loggedInBranchCD;
    }

    @Override
    public String toString() {
        return "SignatureRequestDTO [accountNumber=" + accountNumber + ", accountTitle=" + accountTitle + ", refNo="
                + refNo + ", instrumentNo=" + instrumentNo + ", branchCode=" + branchCode + ", customerNo=" + customerNo
                + ", loggedInUserID=" + loggedInUserID + ", loggedInBranchCD=" + loggedInBranchCD + "]";
    }

    
}
