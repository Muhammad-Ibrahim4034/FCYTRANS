package org.acme.dto;

public class LoginRequestDto {
    String loginId;
    String branchCode;
    String password;
    public String getLoginId() {
        return loginId;
    }
    public void setLoginId(String loginId) {
        this.loginId = loginId;
    }
    public String getBranchCode() {
        return branchCode;
    }
    public void setBranchCode(String branchCode) {
        this.branchCode = branchCode;
    }
    public String getPassword() {
        return password;
    }
    public void setPassword(String password) {
        this.password = password;
    }
    @Override
    public String toString() {
        return "LoginRequestDto [loginId=" + loginId + ", branchCode=" + branchCode + ", password=" + password + "]";
    }
    public LoginRequestDto(String loginId, String branchCode, String password) {
        this.loginId = loginId;
        this.branchCode = branchCode;
        this.password = password;
    }
}


    