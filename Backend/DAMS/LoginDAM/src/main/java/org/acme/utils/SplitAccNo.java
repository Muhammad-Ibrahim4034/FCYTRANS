
package org.acme.utils;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

@ApplicationScoped 
public class SplitAccNo {

    private String branchCode;
    private String accountType;
    private String CustomerNo;
    private String runNo;
    private String checkDigit;

    @Inject
    AccountUtils accountUtils;

    public SplitAccNo splitAccNo(String accNo) 
    {

        System.out.println("Testing split");
        String[] accountParts = accNo.split("\\s*-\\s*");

        if (accountParts.length != 5) 
        {
            accNo = accountUtils.AddDashes(accNo);
            accountParts = accNo.split("\\s*-\\s*");
        }
        System.out.println("Testing split 2");

        SplitAccNo account = new SplitAccNo();

        account.branchCode = accountParts[0];
        account.accountType = accountParts[1];
        account.CustomerNo = accountParts[2];
        account.runNo = accountParts[3];
        account.checkDigit = accountParts[4];
        System.out.println("Testing split 3");

        return account;
    }

    public String getBranchCode() {
        return branchCode;
    }

    public String getAccountType() {
        return accountType;
    }

    public String getCustomerNo() {
        return CustomerNo;
    }

    public String getRunNo() {
        return runNo;
    }

    public String getCheckDigit() {
        return checkDigit;
    }
}
