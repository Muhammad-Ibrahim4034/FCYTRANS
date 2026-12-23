package org.acme.services;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

import org.acme.database.Datasources;
import org.acme.dto.GetUserTransactionsRequestDTO;
import org.acme.dto.GetUserTransactionsResponseDTO;
import org.acme.exceptions.TransactionPostingException;
import org.jboss.logging.Logger;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

@ApplicationScoped 
public class GetUserTransactionsService 
{
    @Inject 
    Datasources datasource;

    @Inject 
    Logger logger;

    @Transactional(rollbackOn = Exception.class)
    public GetUserTransactionsResponseDTO getUserTransactions(GetUserTransactionsRequestDTO getUserTransactionsRequestDTO)
    {
        try(Connection connection = datasource.getConnection()) 
        {
            List<String> refNos = getTransactions(getUserTransactionsRequestDTO, connection);

            if(refNos == null)
            {
                throw new TransactionPostingException("Failed to get transactions");
            }
            return new GetUserTransactionsResponseDTO(refNos, "Success");
        } 
        catch(TransactionPostingException e)
        {
            throw e;
        }
        catch (Exception e) 
        {
            logger.error("Unexpected error while getting GL details", e);
            throw new TransactionPostingException("Unexpected error occurred while Getting Ref No", e);         
        }
    }   
    
    public List<String> getTransactions(GetUserTransactionsRequestDTO getUserTransactionsRequestDTO, Connection connection)
    {
        String query = """
                SELECT UNIQUE(FTR_ID) AS FTR_ID, VOUCHER_YEAR FROM TRANSACTIONS
                WHERE POSTER_ID = ? AND AUTH_ID IS NULL AND AUTH_DATE IS NULL AND TRAN_NO = '-';""";

        List<String> refNos = new ArrayList<>();

        try(PreparedStatement preparedStatement = connection.prepareStatement(query))
        {
            preparedStatement.setString(1, getUserTransactionsRequestDTO.getPosterID());

            try(ResultSet resultSet = preparedStatement.executeQuery())
            {
                while(resultSet.next())
                {
                    refNos.add(resultSet.getString("FTR_ID")+"/"+resultSet.getString("VOUCHER_YEAR"));
                }
                return refNos;
            }
        } 
        catch (Exception e) 
        {
            logger.error("Unexpected error while getting GL details", e);
            throw new TransactionPostingException("Unexpected error occurred while Fetching Ref No", e);          
        }
    }
}
