package org.acme.dto;

public class TransactionVoucher 
{
    String Branch; //branch name and code
    String Voucher_No;
    String Tran_No_Ref_No;
    String Tran_Code;
    String Inst_No;
    String Acc_No;
    String Acc_Title;
    String Currency;
    String Dr;
    String Cr;

    
    String postBy;
    String authBy;
    String voucherType;
    String voucherStatus;
    String ftrID_Year;

    public String getBranch() {
        return Branch;
    }
    public void setBranch(String branch) {
        Branch = branch;
    }
    public String getVoucher_No() {
        return Voucher_No;
    }
    public void setVoucher_No(String voucher_No) {
        Voucher_No = voucher_No;
    }
    public String getTran_No_Ref_No() {
        return Tran_No_Ref_No;
    }
    public void setTran_No_Ref_No(String tran_No_Ref_No) {
        Tran_No_Ref_No = tran_No_Ref_No;
    }
    public String getTran_Code() {
        return Tran_Code;
    }
    public void setTran_Code(String tran_Code) {
        Tran_Code = tran_Code;
    }
    public String getInst_No() {
        return Inst_No;
    }
    public void setInst_No(String inst_No) {
        Inst_No = inst_No;
    }
    public String getAcc_No() {
        return Acc_No;
    }
    public void setAcc_No(String acc_No) {
        Acc_No = acc_No;
    }
    public String getAcc_Title() {
        return Acc_Title;
    }
    public void setAcc_Title(String acc_Title) {
        Acc_Title = acc_Title;
    }
    public String getCurrency() {
        return Currency;
    }
    public void setCurrency(String currency) {
        Currency = currency;
    }
    public String getDr() {
        return Dr;
    }
    public void setDr(String dr) {
        Dr = dr;
    }
    public String getCr() {
        return Cr;
    }
    public void setCr(String cr) {
        Cr = cr;
    }
    public String getPostBy() {
        return postBy;
    }
    public void setPostBy(String postBy) {
        this.postBy = postBy;
    }
    public String getAuthBy() {
        return authBy;
    }
    public void setAuthBy(String authBy) {
        this.authBy = authBy;
    }
    public String getVoucherType() {
        return voucherType;
    }
    public void setVoucherType(String voucherType) {
        this.voucherType = voucherType;
    }
    public String getVoucherStatus() {
        return voucherStatus;
    }
    public void setVoucherStatus(String voucherStatus) {
        this.voucherStatus = voucherStatus;
    }
    public String getFtrID_Year() {
        return ftrID_Year;
    }
    public void setFtrID_Year(String ftrID_Year) {
        this.ftrID_Year = ftrID_Year;
    }
    public TransactionVoucher(String branch, String voucher_No, String tran_No_Ref_No, String tran_Code, String inst_No,
            String acc_No, String acc_Title, String currency, String dr, String cr, String postBy, String authBy,
            String voucherType, String voucherStatus, String ftrID_Year) {
        Branch = branch;
        Voucher_No = voucher_No;
        Tran_No_Ref_No = tran_No_Ref_No;
        Tran_Code = tran_Code;
        Inst_No = inst_No;
        Acc_No = acc_No;
        Acc_Title = acc_Title;
        Currency = currency;
        Dr = dr;
        Cr = cr;
        this.postBy = postBy;
        this.authBy = authBy;
        this.voucherType = voucherType;
        this.voucherStatus = voucherStatus;
        this.ftrID_Year = ftrID_Year;
    }
    @Override
    public String toString() {
        return "TransactionVoucher [Branch=" + Branch + ", Voucher_No=" + Voucher_No + ", Tran_No_Ref_No="
                + Tran_No_Ref_No + ", Tran_Code=" + Tran_Code + ", Inst_No=" + Inst_No + ", Acc_No=" + Acc_No
                + ", Acc_Title=" + Acc_Title + ", Currency=" + Currency + ", Dr=" + Dr + ", Cr=" + Cr + ", postBy="
                + postBy + ", authBy=" + authBy + ", voucherType=" + voucherType + ", voucherStatus=" + voucherStatus
                + ", ftrID_Year=" + ftrID_Year + "]";
    }
    
}
