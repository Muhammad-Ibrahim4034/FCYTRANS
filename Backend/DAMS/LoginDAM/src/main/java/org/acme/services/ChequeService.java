package org.acme.services;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import org.acme.database.Datasources;
import org.acme.dto.AccountDetailRequestDTO;
import org.acme.dto.AccountDetailResponseDTO;
import org.acme.dto.AccountNo;
import org.acme.utils.SplitAccNo;
import org.jboss.logging.Logger;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

@ApplicationScoped 
public class ChequeService {
    @Inject 
    Logger loggerObj;

    @Inject 
    Datasources datasource;

    @Inject 
    SplitAccNo splitAcc;

    public AccountDetailResponseDTO getAccountDetails(AccountDetailRequestDTO accountDetailRequestDTO)
    {
        SplitAccNo account = SplitAccNo.splitAccNo(accountDetailRequestDTO.getAccNo());

        try(Connection connection = datasource.getConnection())
        {
            AccountNo accNO = AccountExists(accountDetailRequestDTO, connection, account);
            if (accNO.getAccStatus()) 
            {

                
                                
                return new AccountDetailResponseDTO(AddDashes(accNO.getMessage()), null, null, null, null, null);
            }
        } 
        catch (Exception e) 
        {
            loggerObj.error("Unexpected error occurred while getting Account details" + accountDetailRequestDTO.toString(), e);
            throw new RuntimeException(e);           
        }

        

    }

    public AccountDetailResponseDTO getDetails(AccountDetailRequestDTO accountDetailRequestDTO, Connection connection, SplitAccNo account)
    {
        String query = """                        
                        SELECT a.ACCOUNT_TITLE, a.CURRENCY_CODE , c.CURRENCY_NAME, a.IBAN, a.ACCOUNT_TYPE_ID, at2.ACCOUNT_TYPE_NAME, c2.CNIC_EXPIRY  FROM ACCOUNT a
                        INNER JOIN CURRENCY c ON a.CURRENCY_CODE = c.CURRENCY_CODE 
                        INNER JOIN ACCOUNT_TYPE at2 ON a.ACCOUNT_TYPE_ID = AT2.ACCOUNT_TYPE_ID 
                        INNER JOIN CUSTOMER c2 ON c2.CUSTOMER_NO = a.CUSTOMER_NO 
                        WHERE a.BRANCH_CODE = ? AND a.ACCOUNT_TYPE_ID = ? AND a.CUSTOMER_NO = ? AND a.RUN_NO = ? AND a.CHECK_DIGIT = ?;""";
                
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
                    String accNo = CombineAccNo(resultSet.getString("a.BRANCH_CODE"),resultSet.getString("a.ACCOUNT_TYPE_ID")
                                        ,resultSet.getString("a.CUSTOMER_NO"),resultSet.getString("a.RUN_NO")
                                        ,resultSet.getString("a.CHECK_DIGIT"));

                    return new AccountDetailResponseDTO(AddDashes(accNo), 
                                                        resultSet.getString("a.ACCOUNT_TITLE"), 
                                                        (resultSet.getString("c.CURRENCY_NAME")+"-"+resultSet.getString("a.CURRENCY_CODE")), 
                                                        resultSet.getString("a.IBAN"), 
                                                        (resultSet.getString("at2.ACCOUNT_TYPE_NAME")+"-"+resultSet.getString("a.ACCOUNT_TYPE_ID")), 
                                                        resultSet.getString("c2.CNIC_EXPIRY"));  
                }
                
            }
            return null;
        } 
        catch (Exception e) 
        {
            loggerObj.error("Unexpected error occurred while getting Account details" + accountDetailRequestDTO.toString(), e);
            throw new RuntimeException(e);           
        }
    }


    public String AddDashes(String accNo)
    {
        return (accNo.substring(0, 4)+"-"+accNo.substring(4, 9)+"-"+accNo.substring(9, 14)+"-"+accNo.substring(14, 16)+"-"+accNo.substring(16));
    }

    public String CombineAccNo(String branchCD, String accTypeID, String cusNo, String runNo, String checkD)
    {
        return branchCD+accTypeID+cusNo+runNo+checkD;
    }

    public AccountNo AccountExists(AccountDetailRequestDTO accountDetailRequestDTO, Connection connection, SplitAccNo account)
    {
        
        String query = """
                    SELECT a.BRANCH_CODE, a.ACCOUNT_TYPE_ID, a.CUSTOMER_NO, a.RUN_NO, a.CHECK_DIGIT, as2.AS_NAME FROM ACCOUNT a 
                    INNER JOIN ACCOUNT_STATUS_MAPPING asm 
                    ON a.BRANCH_CODE = asm.BRANCH_CODE AND a.ACCOUNT_TYPE_ID = asm.ACCOUNT_TYPE_ID 
                    AND a.CUSTOMER_NO = asm.CUSTOMER_NO AND a.RUN_NO = asm.RUN_NO AND a.CHECK_DIGIT = asm.CHECK_DIGIT
                    INNER JOIN ACCOUNT_STATUS as2
                    ON asm.AS_CODE = as2.AS_CODE 
                    WHERE a.BRANCH_CODE = ? AND a.ACCOUNT_TYPE_ID = ? AND a.CUSTOMER_NO = ? AND a.RUN_NO = ? AND a.CHECK_DIGIT = ?;""";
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
                    if ("ACTIVE".equals(resultSet.getString("as2.AS_NAME"))) 
                    {
                        String accNo = CombineAccNo(resultSet.getString("a.BRANCH_CODE"),resultSet.getString("a.ACCOUNT_TYPE_ID")
                                        ,resultSet.getString("a.CUSTOMER_NO"),resultSet.getString("a.RUN_NO")
                                        ,resultSet.getString("a.CHECK_DIGIT"));
                        return new AccountNo(accNo, true);
                    }
                    else
                    {
                        String a_status = resultSet.getString("as2.AS_NAME");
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
}
