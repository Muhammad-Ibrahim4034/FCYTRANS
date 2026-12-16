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
import jakarta.transaction.Transactional;

@ApplicationScoped 
public class ChequeService {
    @Inject 
    Logger loggerObj;

    @Inject 
    Datasources datasource;

    @Inject 
    SplitAccNo splitAcc;

    @Transactional(rollbackOn = Exception.class)
    public AccountDetailResponseDTO getAccountDetails(AccountDetailRequestDTO accountDetailRequestDTO)
    {
        
        try(Connection connection = datasource.getConnection())
        {
            SplitAccNo account;
            if(accountDetailRequestDTO.getAccNo().startsWith("PK"))
            {
                account = SplitAccNo.splitAccNo(AddDashes(getAccNoFromIBAN(accountDetailRequestDTO, connection)));
            }
            else
            {
                account = SplitAccNo.splitAccNo(accountDetailRequestDTO.getAccNo());
            }

            if (!accountDetailRequestDTO.getBranchCD().equals(account.getBranchCode())) 
            {
                return new AccountDetailResponseDTO(null, null, null, null, 
                                                    null, null, "Account Does not Exist");
            }

            AccountNo accNO = AccountExists(accountDetailRequestDTO, connection, account);
            if (accNO.getAccStatus()) 
            {
                return getDetails(accountDetailRequestDTO, connection, account,accNO.getMessage());
            }
            else if(accNO.getMessage().startsWith("Account is "))
            {
                return new AccountDetailResponseDTO(null, null, null, null, 
                                                    null, null, accNO.getMessage());
            }
            else
            {
                return new AccountDetailResponseDTO(null, null, null, null, 
                                                    null, null, "Account Does not Exists");
            }

        } 
        catch (Exception e) 
        {
            loggerObj.error("Unexpected error occurred while getting Account details" + accountDetailRequestDTO.toString(), e);
            throw new RuntimeException(e);           
        } 

    }

    public String getAccNoFromIBAN(AccountDetailRequestDTO accountDetailRequestDTO, Connection connection)
    {
        String query = """
                SELECT BRANCH_CODE, ACCOUNT_TYPE_ID, CUSTOMER_NO, RUN_NO, CHECK_DIGIT  
                FROM ACCOUNT WHERE IBAN = ?;
                """;

        try(PreparedStatement preparedStatement = connection.prepareStatement(query))
        {
            preparedStatement.setString(1, accountDetailRequestDTO.getAccNo());
            try(ResultSet resultSet = preparedStatement.executeQuery())
            {
                loggerObj.info("Inside account 1");

                if (resultSet.next()) 
                {
                    loggerObj.info("Inside account 2");
                    return CombineAccNo(resultSet.getString("BRANCH_CODE"),resultSet.getString("ACCOUNT_TYPE_ID")
                                        ,resultSet.getString("CUSTOMER_NO"),resultSet.getString("RUN_NO")
                                        ,resultSet.getString("CHECK_DIGIT"));
                }
                
            }
            return "Unexpected error occurred while getting Account Number from IBAN";
        } 
        catch (Exception e) 
        {
            loggerObj.error("Unexpected error occurred while getting Account Number from IBAN" + accountDetailRequestDTO.toString(), e);
            throw new RuntimeException(e);    
        }
    }

    public AccountDetailResponseDTO getDetails(AccountDetailRequestDTO accountDetailRequestDTO, Connection connection, SplitAccNo account,String accountNo)
    {
        String query = """                        
                        SELECT a.ACCOUNT_TITLE AS ACCOUNT_TITLE, a.CURRENCY_CODE AS CURRENCY_CODE, 
                        c.CURRENCY_NAME AS CURRENCY_NAME, a.IBAN AS IBAN, 
                        a.ACCOUNT_TYPE_ID AS ACCOUNT_TYPE_ID, at2.ACCOUNT_TYPE_NAME AS ACCOUNT_TYPE_NAME, 
                        c2.CNIC_EXPIRY AS CNIC_EXPIRY FROM ACCOUNT a
                        INNER JOIN CURRENCY c ON a.CURRENCY_CODE = c.CURRENCY_CODE 
                        INNER JOIN ACCOUNT_TYPE at2 ON a.ACCOUNT_TYPE_ID = AT2.ACCOUNT_TYPE_ID 
                        INNER JOIN CUSTOMER c2 ON c2.CUSTOMER_NO = a.CUSTOMER_NO 
                        WHERE a.BRANCH_CODE = ? AND a.ACCOUNT_TYPE_ID = ? AND a.CUSTOMER_NO = ? AND a.RUN_NO = ? 
                        AND a.CHECK_DIGIT = ? AND a.CURRENCY_CODE = ?;""";
                
        try(PreparedStatement preparedStatement = connection.prepareStatement(query))
        {
            preparedStatement.setString(1, account.getBranchCode());
            preparedStatement.setString(2, account.getAccountType());
            preparedStatement.setString(3, account.getCustomerNo());
            preparedStatement.setString(4, account.getRunNo());
            preparedStatement.setString(5, account.getCheckDigit());
            preparedStatement.setString(6, accountDetailRequestDTO.getCurrencyCode());

            try(ResultSet resultSet = preparedStatement.executeQuery())
            {
                if (resultSet.next()) 
                {
                    return new AccountDetailResponseDTO(AddDashes(accountNo), 
                                                        resultSet.getString("ACCOUNT_TITLE"), 
                                                        (resultSet.getString("CURRENCY_NAME")+"-"+resultSet.getString("CURRENCY_CODE")), 
                                                        resultSet.getString("IBAN"), 
                                                        (resultSet.getString("ACCOUNT_TYPE_NAME")+"-"+resultSet.getString("ACCOUNT_TYPE_ID")), 
                                                        resultSet.getString("CNIC_EXPIRY"),
                                                        "Account Details Fetched");  
                }
                
            }
            return new AccountDetailResponseDTO(null, null, null, null, 
                                                null, null, "Unexpected error occurred while getting Account details");
        } 
        catch (Exception e) 
        {
            loggerObj.error("Unexpected error occurred while getting Account details" + accountDetailRequestDTO.toString(), e);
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

    public AccountNo AccountExists(AccountDetailRequestDTO accountDetailRequestDTO, Connection connection, SplitAccNo account)
    {
        
        String query = """
                    SELECT a.BRANCH_CODE AS BRANCH_CODE, a.ACCOUNT_TYPE_ID AS ACCOUNT_TYPE_ID,
                    a.CUSTOMER_NO AS CUSTOMER_NO, a.RUN_NO AS RUN_NO, a.CHECK_DIGIT AS CHECK_DIGIT, 
                    as2.AS_NAME AS AS_NAME FROM ACCOUNT a 
                    INNER JOIN ACCOUNT_STATUS_MAPPING asm 
                    ON a.BRANCH_CODE = asm.BRANCH_CODE AND a.ACCOUNT_TYPE_ID = asm.ACCOUNT_TYPE_ID 
                    AND a.CUSTOMER_NO = asm.CUSTOMER_NO AND a.RUN_NO = asm.RUN_NO AND a.CHECK_DIGIT = asm.CHECK_DIGIT
                    INNER JOIN ACCOUNT_STATUS as2
                    ON asm.AS_CODE = as2.AS_CODE 
                    WHERE a.BRANCH_CODE = ? AND a.ACCOUNT_TYPE_ID = ? AND a.CUSTOMER_NO = ? AND a.RUN_NO = ? 
                    AND a.CHECK_DIGIT = ? AND a.CURRENCY_CODE = ?;""";
        try(PreparedStatement preparedStatement = connection.prepareStatement(query))        
        {
            preparedStatement.setString(1, account.getBranchCode());
            preparedStatement.setString(2, account.getAccountType());
            preparedStatement.setString(3, account.getCustomerNo());
            preparedStatement.setString(4, account.getRunNo());
            preparedStatement.setString(5, account.getCheckDigit());
            preparedStatement.setString(6, accountDetailRequestDTO.getCurrencyCode());

            try(ResultSet resultSet = preparedStatement.executeQuery())
            {
                if (resultSet.next()) 
                {
                    if ("ACTIVE".equals(resultSet.getString("AS_NAME"))) 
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
}
