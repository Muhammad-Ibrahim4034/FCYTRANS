package org.acme.dto;

public class TransactionExceptionReqeustDTO 
{
    String amount;
    String accNo;
    String cc;
    String batchID;
    String userID;
    String localEQ;
    String branchCD;
    public String getAmount() {
        return amount;
    }
    public void setAmount(String amount) {
        this.amount = amount;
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
    public String getLocalEQ() {
        return localEQ;
    }
    public void setLocalEQ(String localEQ) {
        this.localEQ = localEQ;
    }
    public String getBranchCD() {
        return branchCD;
    }
    public void setBranchCD(String branchCD) {
        this.branchCD = branchCD;
    }
    public TransactionExceptionReqeustDTO(String amount, String accNo, String cc, String batchID, String userID,
            String localEQ, String branchCD) {
        this.amount = amount;
        this.accNo = accNo;
        this.cc = cc;
        this.batchID = batchID;
        this.userID = userID;
        this.localEQ = localEQ;
        this.branchCD = branchCD;
    }
    @Override
    public String toString() {
        return "TransactionExceptionReqeustDTO [amount=" + amount + ", accNo=" + accNo + ", cc=" + cc + ", batchID="
                + batchID + ", userID=" + userID + ", localEQ=" + localEQ + ", branchCD=" + branchCD + "]";
    } 
}
