package org.acme.utils;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Map;

import org.acme.querystore.select.AccountSelect;
import org.jboss.logging.Logger;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

@ApplicationScoped 
public class AccountUtils 
{
    @Inject 
    Logger loggerObj;

    @Inject 
    AccountSelect accountSelect;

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

    public Double getAvailableBalance(String cc, Connection connection, SplitAccNo accNo)
    {

        Map<String, String> queryMapObj = null;

        queryMapObj = accountSelect.GetBalance();

        String query = queryMapObj.get("queryString");

        try(PreparedStatement preparedStatement = connection.prepareStatement(query)) 
        {
            preparedStatement.setString(1, accNo.getBranchCode());  
            preparedStatement.setString(2, accNo.getAccountType()); 
            preparedStatement.setString(3, accNo.getCustomerNo());
            preparedStatement.setString(4, accNo.getRunNo());
            preparedStatement.setString(5, accNo.getCheckDigit());
            preparedStatement.setString(6, cc);

            try(ResultSet resultSet = preparedStatement.executeQuery())
            {
                if (resultSet.next()) 
                {
                    return resultSet.getDouble("AVAILABLE_BALANCE");
                }
                else
                {
                    return null;
                }
            }
        } 
        catch (Exception e) 
        {
            loggerObj.error("Unexpected error occurred while cheque validation", e);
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
