package org.acme.utils;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import org.acme.dto.AccountDetailRequestDTO;
import org.acme.dto.AccountNo;
import org.jboss.logging.Logger;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

@ApplicationScoped 
public class AccountUtils 
{
    @Inject 
    Logger loggerObj;


    public AccountNo AccountExists(AccountDetailRequestDTO accountDetailRequestDTO, Connection connection, SplitAccNo account, String cc)
    {
        
        String query = """
                    SELECT a.BRANCH_CODE AS BRANCH_CODE, a.ACCOUNT_TYPE_ID AS ACCOUNT_TYPE_ID,
                    a.CUSTOMER_NO AS CUSTOMER_NO, a.RUN_NO AS RUN_NO, a.CHECK_DIGIT AS CHECK_DIGIT, 
                    as2.AS_NAME AS AS_NAME, a.CURRENCY_CODE AS CURRENCY_CODE FROM ACCOUNT a 
                    INNER JOIN ACCOUNT_STATUS_MAPPING asm 
                    ON a.BRANCH_CODE = asm.BRANCH_CODE AND a.ACCOUNT_TYPE_ID = asm.ACCOUNT_TYPE_ID 
                    AND a.CUSTOMER_NO = asm.CUSTOMER_NO AND a.RUN_NO = asm.RUN_NO AND a.CHECK_DIGIT = asm.CHECK_DIGIT
                    INNER JOIN ACCOUNT_STATUS as2
                    ON asm.AS_CODE = as2.AS_CODE 
                    WHERE a.BRANCH_CODE = ? AND a.ACCOUNT_TYPE_ID = ? AND a.CUSTOMER_NO = ? AND a.RUN_NO = ? 
                    AND a.CHECK_DIGIT = ?;""";
                    
        try(PreparedStatement preparedStatement = connection.prepareStatement(query))        
        {
            preparedStatement.setString(1, account.getBranchCode());
            preparedStatement.setString(2, account.getAccountType());
            preparedStatement.setString(3, account.getCustomerNo());
            preparedStatement.setString(4, account.getRunNo());
            preparedStatement.setString(5, account.getCheckDigit());

            try(ResultSet resultSet = preparedStatement.executeQuery())
            {
                if (resultSet.next()) 
                {
                    if (!(resultSet.getString("CURRENCY_CODE").equals(cc))) 
                    {
                        return new AccountNo("Currency Code miss match", false);
                    }
                    else if ("ACTIVE".equals(resultSet.getString("AS_NAME"))) 
                    {
                        String accNo = CombineAccNo(resultSet.getString("BRANCH_CODE"),resultSet.getString("ACCOUNT_TYPE_ID")
                                        ,resultSet.getString("CUSTOMER_NO"),resultSet.getString("RUN_NO")
                                        ,resultSet.getString("CHECK_DIGIT"));
                        return new AccountNo(accNo, true);
                    }
                    else
                    {
                        String a_status = resultSet.getString("AS_NAME");
                        return new AccountNo(("Account is "+a_status), false);
                    }
                }
                else
                {
                    return new AccountNo("Account Not Found", false);
                }
            }
        } 
        catch (Exception e) 
        {
            loggerObj.error("Unexpected error occurred while checking Account Existance" + accountDetailRequestDTO.toString(), e);
            throw new RuntimeException(e);           
        }
    }

    public String AddDashes(String accNo)
    {
        return accNo.substring(0, 4) + "-"
            + accNo.substring(4, 8) + "-"
            + accNo.substring(8, 14) + "-"
            + accNo.substring(14, 16) + "-"
            + accNo.substring(16);    
    }

    public String CombineAccNo(String branchCD, String accTypeID, String cusNo, String runNo, String checkD)
    {
        return branchCD+accTypeID+cusNo+runNo+checkD;
    }
}
