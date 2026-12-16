package org.acme.services;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

import org.acme.database.Datasources;
import org.acme.dto.ChequeValidationReqeustDTO;
import org.acme.dto.ChequeValidationResponseDTO;
import org.acme.utils.SplitAccNo;
import org.jboss.logging.Logger;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

@ApplicationScoped
public class ChequeValidationService 
{
    @Inject 
    Datasources datasources;

    @Inject 
    Logger logger;

    @Inject 
    SplitAccNo splitAccNo;

    @Transactional(rollbackOn = Exception.class)
    public ChequeValidationResponseDTO ValidateCheque(ChequeValidationReqeustDTO chequeValidationReqeustDTO)
    {
        try(Connection connection = datasources.getConnection())
        {
            SplitAccNo account = splitAccNo.splitAccNo(chequeValidationReqeustDTO.getAccNo());

            
            if(!IsStale(chequeValidationReqeustDTO))
            {
                if(!IsPostDated(chequeValidationReqeustDTO))
                {
                    String chequeStatus = GetChequeStatus(chequeValidationReqeustDTO, connection, account);

                    if(chequeStatus.equals("UNPAID"))
                    {
                        return new ChequeValidationResponseDTO("Cheque is "+chequeStatus);
                    }
                    else if(chequeStatus.equals("PAID") || chequeStatus.equals("STALE") || chequeStatus.equals("CANCEL"))
                    {
                        return new ChequeValidationResponseDTO("Cheque is "+chequeStatus);
                    }
                    else
                    {
                        return new ChequeValidationResponseDTO(chequeStatus);
                    }
                 }
                else
                {
                    // cheque is post dated
                    return new ChequeValidationResponseDTO("Cheque is Post Dated");

                }
            }
            else
            {
                //cheque is stale
                if (setStale(chequeValidationReqeustDTO, connection, account)) 
                {
                    return new ChequeValidationResponseDTO("Cheque is Stale");
                }
                else
                {
                    return new ChequeValidationResponseDTO("Error Updating Cheque Status");
                }

            }
        }
        catch(Exception e)
        {
            logger.error("Unexpected error occurred while cheque validation" + chequeValidationReqeustDTO.toString(), e);
            throw new RuntimeException(e); 
        }
    }

    public Boolean IsStale(ChequeValidationReqeustDTO chequeValidationReqeustDTO)
    {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");

        LocalDate chequeDate = LocalDate.parse(chequeValidationReqeustDTO.getChequeDate(), formatter);

        LocalDate sixMonthsAgo = LocalDate.now().minusMonths(6);

        return !chequeDate.isAfter(sixMonthsAgo);
    }

    public Boolean IsPostDated(ChequeValidationReqeustDTO chequeValidationReqeustDTO)
    {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");

        LocalDate chequeDate = LocalDate.parse(chequeValidationReqeustDTO.getChequeDate(), formatter);

        return chequeDate.isAfter(LocalDate.now());
    }

    public String GetChequeStatus(ChequeValidationReqeustDTO chequeValidationReqeustDTO, Connection connection, SplitAccNo account)
    {
        String chequeNo = chequeValidationReqeustDTO.getChequeNo();
        String chequeBookNo = chequeNo.substring(0, chequeNo.length() - 1);
        String individualChequeNo = chequeNo.substring(chequeNo.length() - 1);

        //System.out.println(chequeBookNo);       // 10000
        //System.out.println(individualChequeNo); // 7
        

        String query = "SELECT CHEQUE_"+individualChequeNo+" FROM CHEQUE_BOOK WHERE CB_NO = ? AND BRANCH_CODE  = ? AND ACCOUNT_TYPE_ID  = ? AND CUSTOMER_NO = ? AND RUN_NO = ? AND CHECK_DIGIT = ?;";

        try(PreparedStatement preparedStatement = connection.prepareStatement(query))
        {
            preparedStatement.setString(1, chequeBookNo);
            preparedStatement.setString(2, account.getBranchCode());
            preparedStatement.setString(3, account.getAccountType());
            preparedStatement.setString(4, account.getCustomerNo());
            preparedStatement.setString(5, account.getRunNo());
            preparedStatement.setString(6, account.getCheckDigit());

            try(ResultSet resultSet = preparedStatement.executeQuery())
            {
                if (resultSet.next()) 
                {
                    return (resultSet.getString(("CHEQUE_"+individualChequeNo+"")));   
                }
            }
            return "Unexpected error occurred while getting cheque status";
        } 
        catch (Exception e) 
        {
            logger.error("Unexpected error occurred while getting cheque status" + chequeValidationReqeustDTO.toString(), e);
            throw new RuntimeException(e);    
        }
    }

    public Boolean setStale(ChequeValidationReqeustDTO chequeValidationReqeustDTO, Connection connection, SplitAccNo account)
    {

        String chequeNo = chequeValidationReqeustDTO.getChequeNo();
        String chequeBookNo = chequeNo.substring(0, chequeNo.length() - 1);
        String individualChequeNo = chequeNo.substring(chequeNo.length() - 1);

        //System.out.println(chequeBookNo);       // 10000
        //System.out.println(individualChequeNo); // 7

        String query = "UPDATE CHEQUE_BOOK SET CHEQUE_"+individualChequeNo+" = 'STALE' WHERE CB_NO = ? AND BRANCH_CODE  = ? AND ACCOUNT_TYPE_ID  = ? AND CUSTOMER_NO = ? AND RUN_NO = ? AND CHECK_DIGIT = ?;";
        try(PreparedStatement preparedStatement = connection.prepareStatement(query))
        {
            preparedStatement.setString(1, chequeBookNo);
            preparedStatement.setString(2, account.getBranchCode());
            preparedStatement.setString(3, account.getAccountType());
            preparedStatement.setString(4, account.getCustomerNo());
            preparedStatement.setString(5, account.getRunNo());
            preparedStatement.setString(6, account.getCheckDigit());

            int rowsUpdated = preparedStatement.executeUpdate();
            if (rowsUpdated > 0) 
            {
                return true;
            }
            return false;
        } 
        catch (Exception e) 
        {
            logger.error("Unexpected error occurred while updating cheque status" + chequeValidationReqeustDTO.toString(), e);
            throw new RuntimeException(e);           
        }
    }
}
