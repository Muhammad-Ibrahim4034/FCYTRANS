package org.acme.dto;

public class AccountDetailRequestDTO {
    int branchCD;
    String currencyCode;
    String accNo;

    
    public int getBranchCD() {
        return branchCD;
    }
    public void setBranchCD(int branchCD) {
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
    public AccountDetailRequestDTO(int branchCD, String currencyCode, String accNo) {
        this.branchCD = branchCD;
        this.currencyCode = currencyCode;
        this.accNo = accNo;
    }
    @Override
    public String toString() {
        return "AccountDetailRequestDTO [branchCD=" + branchCD + ", currencyCode=" + currencyCode + ", accNo=" + accNo
                + "]";
    }

    
}
