package org.acme.services;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import org.acme.database.Datasources;
import org.acme.dto.GetAuthExceptionRequestDTO;
import org.acme.dto.GetAuthExceptionResponseDTO;
import org.acme.exceptions.TransactionPostingException;
import org.jboss.logging.Logger;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

@ApplicationScoped 
public class GetAuthExceptionsService 
{
    @Inject 
    Datasources datasources;
    
    @Inject 
    Logger logger;

    public GetAuthExceptionResponseDTO getAuthException(GetAuthExceptionRequestDTO GetAuthExceptionRequestDTO)
    {
        try(Connection connection = datasources.getConnection())
        {
            String Exception = getException(GetAuthExceptionRequestDTO, connection);
            if(Exception == null)
            {
                return new GetAuthExceptionResponseDTO(null, "failure to get exceptions");
            }
            return new GetAuthExceptionResponseDTO(Exception, "Successfelly got exceptions");
        } 
        catch (Exception e) 
        {
            logger.error("Unexpected error while getting exceptions list", e);
            throw new TransactionPostingException("Unexpected error occurred while Getting exceptions list", e);          
        }
    }

    public String getException(GetAuthExceptionRequestDTO getAuthExceptionRequestDTO, Connection connection)
    {
        String query = """
                SELECT E_ID, EXCEPTION_MESSAGE  FROM TRANSACTION_EXCEPTION te WHERE TRANSACTION_REF_NO = ?;""";

        try(PreparedStatement preparedStatement = connection.prepareStatement(query))
        {
            preparedStatement.setString(1, getAuthExceptionRequestDTO.getFtr_id());

            try(ResultSet resultSet = preparedStatement.executeQuery())
            {
                if(resultSet.next())
                {
                    return resultSet.getString("EXCEPTION_MESSAGE")+"-"+resultSet.getString("E_ID");
                }
            }
            return null;
        } 
        catch (Exception e) 
        {
            logger.error("Unexpected error while getting exceptions list", e);
            throw new TransactionPostingException("Unexpected error occurred while Getting exceptions list", e);          
        }
    }
}
