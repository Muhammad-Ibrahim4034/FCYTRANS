package org.acme.dto;

public class GLDTO 
{
    String Iden;
    String MainHD;
    String SubHD1;
    String SubHD2;
    String RunNo;
    String checkDigit;
    
    public String getIden() {
        return Iden;
    }
    public void setIden(String iden) {
        Iden = iden;
    }
    public String getMainHD() {
        return MainHD;
    }
    public void setMainHD(String mainHD) {
        MainHD = mainHD;
    }
    public String getSubHD1() {
        return SubHD1;
    }
    public void setSubHD1(String subHD1) {
        SubHD1 = subHD1;
    }
    public String getSubHD2() {
        return SubHD2;
    }
    public void setSubHD2(String subHD2) {
        SubHD2 = subHD2;
    }
    public String getRunNo() {
        return RunNo;
    }
    public void setRunNo(String runNo) {
        RunNo = runNo;
    }
    public String getCheckDigit() {
        return checkDigit;
    }
    public void setCheckDigit(String checkDigit) {
        this.checkDigit = checkDigit;
    }
    public GLDTO(String iden, String mainHD, String subHD1, String subHD2, String runNo, String checkDigit) {
        Iden = iden;
        MainHD = mainHD;
        SubHD1 = subHD1;
        SubHD2 = subHD2;
        RunNo = runNo;
        this.checkDigit = checkDigit;
    }
    @Override
    public String toString() {
        return "GLDTO [Iden=" + Iden + ", MainHD=" + MainHD + ", SubHD1=" + SubHD1 + ", SubHD2=" + SubHD2 + ", RunNo="
                + RunNo + ", checkDigit=" + checkDigit + "]";
    }
    
    
}
