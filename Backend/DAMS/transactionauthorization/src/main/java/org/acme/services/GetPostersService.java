package org.acme.services;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

import org.acme.database.Datasources;
import org.acme.dto.GetPostersRequestDTO;
import org.acme.dto.GetPostersResponseDTO;
import org.acme.exceptions.TransactionPostingException;
import org.acme.querystore.select.SelectTransactionQuery;
import org.jboss.logging.Logger;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

@ApplicationScoped 
public class GetPostersService 
{
    @Inject 
    Datasources datasource;

    @Inject
    SelectTransactionQuery selectTransactionQuery;

    @Inject 
    Logger logger;

    public GetPostersResponseDTO getPosterList(GetPostersRequestDTO getPostersRequestDTO)
    {
        try(Connection connection = datasource.getConnection()) 
        {
            List<String> users = getPosters(getPostersRequestDTO, connection);
            if(users.isEmpty())
            {
                return new GetPostersResponseDTO(null, "No poster founds", "INTER BRANCH VOUCHER");
            }
            return new GetPostersResponseDTO(users, "Success", "INTER BRANCH VOUCHER"); 
        } 
        catch (Exception e) 
        {
            logger.error("Unexpected error while getting Poster list", e);
            throw new TransactionPostingException("Unexpected error occurred while Getting Poster list", e);          
        }    
    }

    public List<String> getPosters(GetPostersRequestDTO getPostersRequestDTO, Connection connection)
    {
        
        List<String> users = new ArrayList<>();
        logger.info("Branch Code: " + getPostersRequestDTO.getLoggedInBranchCD());
        try(PreparedStatement preparedStatement = connection.prepareStatement(selectTransactionQuery.getPostersQuery))
        {
            preparedStatement.setString(1, getPostersRequestDTO.getLoggedInBranchCD());

            try(ResultSet resultSet = preparedStatement.executeQuery())
            {
                while(resultSet.next())
                {
                    String posterId = resultSet.getString("POSTER_ID");
                    logger.info(posterId);
                    users.add(posterId);
                }
                return users;
            }
        } 
        catch (Exception e) 
        {
            logger.error("Unexpected error while getting Poster list", e);
            throw new TransactionPostingException("Unexpected error occurred while Getting Poster list", e);         
        }
    }
}
