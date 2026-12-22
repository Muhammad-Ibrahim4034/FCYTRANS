package org.acme.dto;

public class TransactionVoucherRequestDTO 
{
    String ftrID;
    String posterID;
    String branchID;
    String postdate;
    String batchID;
    String cc;
    String accNo;

    String flag;

    public String getFtrID() {
        return ftrID;
    }

    public void setFtrID(String ftrID) {
        this.ftrID = ftrID;
    }

    public String getPosterID() {
        return posterID;
    }

    public void setPosterID(String posterID) {
        this.posterID = posterID;
    }

    public String getBranchID() {
        return branchID;
    }

    public void setBranchID(String branchID) {
        this.branchID = branchID;
    }

    public String getPostdate() {
        return postdate;
    }

    public void setPostdate(String postdate) {
        this.postdate = postdate;
    }

    public String getBatchID() {
        return batchID;
    }

    public void setBatchID(String batchID) {
        this.batchID = batchID;
    }

    public String getCc() {
        return cc;
    }

    public void setCc(String cc) {
        this.cc = cc;
    }

    public String getAccNo() {
        return accNo;
    }

    public void setAccNo(String accNo) {
        this.accNo = accNo;
    }

    public String getFlag() {
        return flag;
    }

    public void setFlag(String flag) {
        this.flag = flag;
    }

    public TransactionVoucherRequestDTO(String ftrID, String posterID, String branchID, String postdate, String batchID,
            String cc, String accNo, String flag) {
        this.ftrID = ftrID;
        this.posterID = posterID;
        this.branchID = branchID;
        this.postdate = postdate;
        this.batchID = batchID;
        this.cc = cc;
        this.accNo = accNo;
        this.flag = flag;
    }

    @Override
    public String toString() {
        return "TransactionVoucherRequestDTO [ftrID=" + ftrID + ", posterID=" + posterID + ", branchID=" + branchID
                + ", postdate=" + postdate + ", batchID=" + batchID + ", cc=" + cc + ", accNo=" + accNo + ", flag="
                + flag + "]";
    }
    
    

    
}
