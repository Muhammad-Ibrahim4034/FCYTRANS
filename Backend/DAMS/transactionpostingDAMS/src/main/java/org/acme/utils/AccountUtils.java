package org.acme.utils;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

import org.acme.dto.TransactionPostingRequestDTO;
import org.jboss.logging.Logger;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

@ApplicationScoped 
public class AccountUtils 
{
    @Inject 
    Logger loggerObj;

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

    public Integer getAvailableBalance(TransactionPostingRequestDTO transactionPostingRequestDTO, Connection connection, SplitAccNo accNo)
    {
        String query = """
                        SELECT AVAILABLE_BALANCE FROM ACCOUNT
                        WHERE BRANCH_CODE = ? AND ACCOUNT_TYPE_ID = ? AND CUSTOMER_NO = ? AND RUN_NO = ? 
                        AND CHECK_DIGIT = ? AND CURRENCY_CODE = ?;""";

        try(PreparedStatement preparedStatement = connection.prepareStatement(query)) 
        {
            preparedStatement.setString(1, accNo.getBranchCode());  
            preparedStatement.setString(2, accNo.getAccountType()); 
            preparedStatement.setString(3, accNo.getCustomerNo());
            preparedStatement.setString(4, accNo.getRunNo());
            preparedStatement.setString(5, accNo.getCheckDigit());
            preparedStatement.setString(6, transactionPostingRequestDTO.getCc());

            try(ResultSet resultSet = preparedStatement.executeQuery())
            {
                if (resultSet.next()) 
                {
                    return resultSet.getInt("AVAILABLE_BALANCE");
                }
                else
                {
                    return -1;
                }
            }
        } 
        catch (Exception e) 
        {
            loggerObj.error("Unexpected error occurred while cheque validation" + transactionPostingRequestDTO.toString(), e);
            throw new RuntimeException(e);         
        }
    }

    public String extractYear(String date) 
    {

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");

        LocalDate localDate = LocalDate.parse(date, formatter);

        return String.valueOf(localDate.getYear());
    }
}
