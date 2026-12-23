package org.acme.dto;

import java.util.List;

public class AccountDetailResponseDTO {
    String accNo;
    String title;
    String currencyCode;
    String IBAN;
    String accType;
    String cnicExp;
    String message;
    String exg_rate;
    List<String> purposes;
    List<String> id_types;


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
    public String getExg_rate() {
        return exg_rate;
    }
    public void setExg_rate(String exg_rate) {
        this.exg_rate = exg_rate;
    }
    public List<String> getPurposes() {
        return purposes;
    }
    public void setPurposes(List<String> purposes) {
        this.purposes = purposes;
    }
    public List<String> getId_types() {
        return id_types;
    }
    public void setId_types(List<String> id_types) {
        this.id_types = id_types;
    }
    public AccountDetailResponseDTO(String accNo, String title, String currencyCode, String iBAN, String accType,
            String cnicExp, String message, String exg_rate, List<String> purposes, List<String> id_types) {
        this.accNo = accNo;
        this.title = title;
        this.currencyCode = currencyCode;
        IBAN = iBAN;
        this.accType = accType;
        this.cnicExp = cnicExp;
        this.message = message;
        this.exg_rate = exg_rate;
        this.purposes = purposes;
        this.id_types = id_types;
    }
    @Override
    public String toString() {
        return "AccountDetailResponseDTO [accNo=" + accNo + ", title=" + title + ", currencyCode=" + currencyCode
                + ", IBAN=" + IBAN + ", accType=" + accType + ", cnicExp=" + cnicExp + ", message=" + message
                + ", exg_rate=" + exg_rate + ", purposes=" + purposes + ", id_types=" + id_types + "]";
    }

}
