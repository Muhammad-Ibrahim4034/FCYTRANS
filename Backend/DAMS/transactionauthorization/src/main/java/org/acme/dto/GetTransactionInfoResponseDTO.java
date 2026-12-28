
package org.acme.dto;

public class GetTransactionInfoResponseDTO {

    private String customerRefNo;
    private String customerVoucherNo;
    private String customerVoucherYear;
    private String customerInstrumentNo;
    private String customerTransactionNo;

    private String currentRefNo;
    private String currentVoucherNo;
    private String currentVoucherYear;
    private String currentTransactionNo;

    public GetTransactionInfoResponseDTO() {
    }

    public GetTransactionInfoResponseDTO(
            String customerRefNo,
            String customerVoucherNo,
            String customerVoucherYear,
            String customerInstrumentNo,
            String customerTransactionNo,
            String currentRefNo,
            String currentVoucherNo,
            String currentVoucherYear,
            String currentTransactionNo) {

        this.customerRefNo = customerRefNo;
        this.customerVoucherNo = customerVoucherNo;
        this.customerVoucherYear = customerVoucherYear;
        this.customerInstrumentNo=customerInstrumentNo;
        this.customerTransactionNo=customerTransactionNo;
        this.currentRefNo = currentRefNo;
        this.currentVoucherNo = currentVoucherNo;
        this.currentVoucherYear = currentVoucherYear;
        this.currentTransactionNo=currentTransactionNo;
    }

    public String getCustomerRefNo() {
        return customerRefNo;
    }

    public void setCustomerRefNo(String customerRefNo) {
        this.customerRefNo = customerRefNo;
    }

    public String getCustomerVoucherNo() {
        return customerVoucherNo;
    }

    public void setCustomerVoucherNo(String customerVoucherNo) {
        this.customerVoucherNo = customerVoucherNo;
    }

    public String getCustomerInstrumentNo() {
        return customerInstrumentNo;
    }

    public void setCustomerInstrumentNo(String customerInstrumentNo) {
        this.customerInstrumentNo = customerInstrumentNo;
    }

    public String getCustomerVoucherYear() {
        return customerVoucherYear;
    }

    public void setCustomerVoucherYear(String customerVoucherYear) {
        this.customerVoucherYear = customerVoucherYear;
    }

    public String getCustomerTransactionNo() {
        return customerTransactionNo;
    }

    public void setCustomerTransactionNo(String customerTransactionNo) {
        this.customerTransactionNo = customerTransactionNo;
    }

    public String getCurrentRefNo() {
        return currentRefNo;
    }

    public void setCurrentRefNo(String currentRefNo) {
        this.currentRefNo = currentRefNo;
    }

    public String getCurrentVoucherNo() {
        return currentVoucherNo;
    }

    public void setCurrentVoucherNo(String currentVoucherNo) {
        this.currentVoucherNo = currentVoucherNo;
    }

    public String getCurrentVoucherYear() {
        return currentVoucherYear;
    }

    public void setCurrentVoucherYear(String currentVoucherYear) {
        this.currentVoucherYear = currentVoucherYear;
    }

    public String getCurrentTransactionNo() {
        return currentTransactionNo;
    }

    public void setCurrentTransactionNo(String currentTransactionNo) {
        this.currentTransactionNo = currentTransactionNo;
    }
}
