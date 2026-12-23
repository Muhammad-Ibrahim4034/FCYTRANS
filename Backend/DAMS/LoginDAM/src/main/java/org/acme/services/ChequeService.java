package org.acme.services;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

import org.acme.database.Datasources;
import org.acme.dto.AccountDetailRequestDTO;
import org.acme.dto.AccountDetailResponseDTO;
import org.acme.dto.AccountNo;
import org.acme.utils.AccountUtils;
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

    @Inject 
    AccountUtils accountUtils;

    @Transactional(rollbackOn = Exception.class)
    public AccountDetailResponseDTO getAccountDetails(AccountDetailRequestDTO accountDetailRequestDTO)
    {
        
        try(Connection connection = datasource.getConnection())
        {
            SplitAccNo account;
            if(accountDetailRequestDTO.getAccNo().startsWith("PK"))
            {
                if(accountDetailRequestDTO.getAccNo().length() != 24)
                {
                    return new AccountDetailResponseDTO(null, null, null, null, 
                                                    null, null, "Incorrect IBAN",  null, null, null);
                }
                String accNo = getAccNoFromIBAN(accountDetailRequestDTO, connection);
                if (accNo.equals("Incorrect IBAN")) 
                {

                    return new AccountDetailResponseDTO(null, null, null, null, 
                                                    null, null, accNo,  null, null, null);
                }
                else
                {                    
                    account = splitAcc.splitAccNo(accountUtils.AddDashes(accNo));
                }
            }
            else if(accountDetailRequestDTO.getAccNo().length() == 17)
            {
                account = splitAcc.splitAccNo(accountDetailRequestDTO.getAccNo());
            }
            else
            {
                return new AccountDetailResponseDTO(null, null, null, null, 
                                                    null, null, "Incorrect Account number",  null, null, null);
            }

            if (!(accountDetailRequestDTO.getBranchCD().equals(account.getBranchCode()))) 
            {
                return new AccountDetailResponseDTO(null, null, null, null, 
                                                    null, null, "Branch Code miss match",  null, null, null);
            }

            AccountNo accNO = accountUtils.AccountExists(accountDetailRequestDTO, connection, account, accountDetailRequestDTO.getCurrencyCode());
            if (accNO.getAccStatus()) 
            {
                return getDetails(accountDetailRequestDTO, connection, account,accNO.getMessage());
            }
            else if(accNO.getMessage().startsWith("Account is "))
            {
                return new AccountDetailResponseDTO(null, null, null, null, 
                                                    null, null, accNO.getMessage(), null, null, null);
            }
            else
            {
                return new AccountDetailResponseDTO(null, null, null, null, 
                                                    null, null, accNO.getMessage(),
                                                     null, null, null);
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
                    return accountUtils.CombineAccNo(resultSet.getString("BRANCH_CODE"),resultSet.getString("ACCOUNT_TYPE_ID")
                                        ,resultSet.getString("CUSTOMER_NO"),resultSet.getString("RUN_NO")
                                        ,resultSet.getString("CHECK_DIGIT"));
                }
                else
                {
                    return "Incorrect IBAN";
                }
                
            }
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
                        c2.CNIC_EXPIRY AS CNIC_EXPIRY, ex.EXCHANGE_RATE AS EXCHANGE_RATE FROM ACCOUNT a
                        INNER JOIN CURRENCY c ON a.CURRENCY_CODE = c.CURRENCY_CODE 
                        INNER JOIN ACCOUNT_TYPE at2 ON a.ACCOUNT_TYPE_ID = AT2.ACCOUNT_TYPE_ID 
                        INNER JOIN CUSTOMER c2 ON c2.CUSTOMER_NO = a.CUSTOMER_NO 
                        INNER JOIN EXCHANGE_RATE ex on ex.CURRENCY_CODE = c.CURRENCY_CODE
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
                    List<String> purposes = getpurposes(connection);
                    List<String> id_types = getIDtypes(connection);
                    return new AccountDetailResponseDTO(accountUtils.AddDashes(accountNo), 
                                                        resultSet.getString("ACCOUNT_TITLE"), 
                                                        (resultSet.getString("CURRENCY_NAME")+"-"+resultSet.getString("CURRENCY_CODE")), 
                                                        resultSet.getString("IBAN"), 
                                                        (resultSet.getString("ACCOUNT_TYPE_NAME")+"-"+resultSet.getString("ACCOUNT_TYPE_ID")), 
                                                        resultSet.getString("CNIC_EXPIRY"),
                                                        "Account Details Fetched",
                                                        resultSet.getString("EXCHANGE_RATE"),
                                                        purposes,
                                                        id_types);  
                }
                
            }
            return new AccountDetailResponseDTO(null, null, null, null, 
                                                null, null, "Unexpected error occurred while getting Account details",
                                                 null, null, null);
        } 
        catch (Exception e) 
        {
            loggerObj.error("Unexpected error occurred while getting Account details" + accountDetailRequestDTO.toString(), e);
            throw new RuntimeException(e);           
        }
    }
    
    public List<String> getpurposes(Connection connection)
    {
        String query = "SELECT PURPOSE_NAME FROM PURPOSE;";
        List<String> purposes = new ArrayList<>();
        try(PreparedStatement preparedStatement = connection.prepareStatement(query))
        {
            try(ResultSet resultset = preparedStatement.executeQuery())
            {
                while(resultset.next())
                {
                    purposes.add(resultset.getString("PURPOSE_NAME"));
                }
                return purposes;
            }
        } 
        catch (Exception e) 
        {
            throw new RuntimeException(e);             
        }
    }

    public List<String> getIDtypes(Connection connection)
    {
        String query = "SELECT ID_TYPE_NAME FROM ID_TYPES;";
        List<String> ids = new ArrayList<>();
        try(PreparedStatement preparedStatement = connection.prepareStatement(query))
        {
            try(ResultSet resultset = preparedStatement.executeQuery())
            {
                while(resultset.next())
                {
                    ids.add(resultset.getString("ID_TYPE_NAME"));
                }
                return ids;
            }
        } 
        catch (Exception e) 
        {
            throw new RuntimeException(e);             
        }
    }
}
