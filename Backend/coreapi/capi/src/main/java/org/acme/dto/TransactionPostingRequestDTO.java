package org.acme.dto;

public class TransactionPostingRequestDTO 
{
    String amount;
    String insNo;
    String insDate;
    String accNo;
    String cc;
    String batchID;
    String userID;
    String purpose;
    String remarks;
    String ID_type;
    String ID_No;
    String customer_name;
    String localEQ;
    String exg_rate;
    String branchCD;
    String otherpurpose;

    
    public String getOtherpurpose() {
        return otherpurpose;
    }
    public void setOtherpurpose(String otherpurpose) {
        this.otherpurpose = otherpurpose;
    }
    public String getLocalEQ() {
        return localEQ;
    }
    public void setLocalEQ(String localEQ) {
        this.localEQ = localEQ;
    }
    public String getexg_rate() {
        return exg_rate;
    }
    public void setexg_rate(String exg_rate) {
        this.exg_rate = exg_rate;
    }
    public String getAmount() {
        return amount;
    }
    public void setAmount(String amount) {
        this.amount = amount;
    }
    public String getInsNo() {
        return insNo;
    }
    public void setInsNo(String insNo) {
        this.insNo = insNo;
    }
    public String getInsDate() {
        return insDate;
    }
    public void setInsDate(String insDate) {
        this.insDate = insDate;
    }
    public String getAccNo() {
        return accNo;
    }
    public void setAccNo(String accNo) {
        this.accNo = accNo;
    }
    public String getCc() {
        return cc;
    }
    public void setCc(String cc) {
        this.cc = cc;
    }
    public String getBatchID() {
        return batchID;
    }
    public void setBatchID(String batchID) {
        this.batchID = batchID;
    }
    public String getUserID() {
        return userID;
    }
    public void setUserID(String userID) {
        this.userID = userID;
    }
    public String getPurpose() {
        return purpose;
    }
    public void setPurpose(String purpose) {
        this.purpose = purpose;
    }
    public String getRemarks() {
        return remarks;
    }
    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }
    public String getID_type() {
        return ID_type;
    }
    public void setID_type(String iD_type) {
        this.ID_type = iD_type;
    }
    public String getID_No() {
        return ID_No;
    }
    public void setID_No(String iD_No) {
        this.ID_No = iD_No;
    }
    public String getCustomer_name() {
        return customer_name;
    }
    public void setCustomer_name(String customer_name) {
        this.customer_name = customer_name;
    }
    public String getBranchCD() {
        return branchCD;
    }
    public void setBranchCD(String branchCD) {
        this.branchCD = branchCD;
    }
    public TransactionPostingRequestDTO(String amount, String insNo, String insDate, String accNo, String cc,
            String batchID, String userID, String purpose, String remarks, String iD_type, String iD_No,
            String customer_name, String localEQ, String exg_rate, String branchCD, String otherpurpose) {
        this.amount = amount;
        this.insNo = insNo;
        this.insDate = insDate;
        this.accNo = accNo;
        this.cc = cc;
        this.batchID = batchID;
        this.userID = userID;
        this.purpose = purpose;
        this.remarks = remarks;
        this.ID_type = iD_type;
        this.ID_No = iD_No;
        this.customer_name = customer_name;
        this.localEQ = localEQ;
        this.exg_rate = exg_rate;
        this.branchCD = branchCD;
        this.otherpurpose = otherpurpose;
    }
    @Override
    public String toString() {
        return "TransactionPostingRequestDTO [amount=" + amount + ", insNo=" + insNo + ", insDate=" + insDate
                + ", accNo=" + accNo + ", cc=" + cc + ", batchID=" + batchID + ", userID=" + userID + ", purpose="
                + purpose + ", remarks=" + remarks + ", ID_type=" + ID_type + ", ID_No=" + ID_No + ", customer_name="
                + customer_name + ", localEQ=" + localEQ + ", exg_rate=" + exg_rate + ", branchCD=" + branchCD
                + ", otherpurpose=" + otherpurpose + "]";
    }

    
    
}
