
package org.acme.dto;

public class BranchDTO {

    private String branchName;
    private String branchCode;
    private Boolean branchAD;

    public BranchDTO(String branchName, String branchCode, Boolean branchAD) {
        this.branchName = branchName;
        this.branchCode = branchCode;
        this.branchAD = branchAD;
    }

    public String getBranchName() {
        return branchName;
    }

    public void setBranchName(String branchName) {
        this.branchName = branchName;
    }

    public String getBranchCode() {
        return branchCode;
    }

    public void setBranchCode(String branchCode) {
        this.branchCode = branchCode;
    }

    public Boolean getBranchAD() {
        return branchAD;
    }

    public void setBranchAD(Boolean branchAD) {
        this.branchAD = branchAD;
    }
}
