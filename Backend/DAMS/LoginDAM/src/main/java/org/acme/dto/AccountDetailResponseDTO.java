package org.acme.dto;

public class AccountDetailResponseDTO {
    String accNo;
    String title;
    String currencyCode;
    String IBAN;
    String accType;
    String cnicExp;
    String message;



    public String getAccNo() {
        return accNo;
    }
    public void setAccNo(String accNo) {
        this.accNo = accNo;
    }
    public String getTitle() {
        return title;
    }
    public void setTitle(String title) {
        this.title = title;
    }
    public String getCurrencyCode() {
        return currencyCode;
    }
    public void setCurrencyCode(String currencyCode) {
        this.currencyCode = currencyCode;
    }
    public String getIBAN() {
        return IBAN;
    }
    public void setIBAN(String iBAN) {
        IBAN = iBAN;
    }
    public String getAccType() {
        return accType;
    }
    public void setAccType(String accType) {
        this.accType = accType;
    }
    public String getCnicExp() {
        return cnicExp;
    }
    public void setCnicExp(String cnicExp) {
        this.cnicExp = cnicExp;
    }
    public String getMessage() {
        return message;
    }
    public void setMessage(String message) {
        this.message = message;
    }
    public AccountDetailResponseDTO(String accNo, String title, String currencyCode, String iBAN, String accType,
            String cnicExp, String message) {
        this.accNo = accNo;
        this.title = title;
        this.currencyCode = currencyCode;
        IBAN = iBAN;
        this.accType = accType;
        this.cnicExp = cnicExp;
        this.message = message;
    }
    @Override
    public String toString() {
        return "AccountDetailResponseDTO [accNo=" + accNo + ", title=" + title + ", currencyCode=" + currencyCode
                + ", IBAN=" + IBAN + ", accType=" + accType + ", cnicExp=" + cnicExp + ", message=" + message + "]";
    }
    

}
