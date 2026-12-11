package org.acme.services;

import java.sql.PreparedStatement;
import java.sql.Connection;
import java.sql.ResultSet;
import java.util.Map;

import org.jboss.logging.Logger;

import jakarta.enterprise.context.ApplicationScoped;

import jakarta.inject.Inject;

import org.acme.QueryStore.LoginQuery;
import org.acme.database.Datasources;
import org.acme.dto.BatchOpenResponseDTO;
import org.acme.dto.BatchStatus;
import org.acme.dto.UserInfo;
import org.acme.dto.loginRequestDTO;

@ApplicationScoped 
public class MainService {
    @Inject 
    Logger logger;

    @Inject 
    Datasources datasource;

    @Inject 
    LoginQuery loginQuery;

    //===========================================================
    //LOGIN DAM START
    //===========================================================

    public UserInfo Login(loginRequestDTO loginRequestDTO){

        try(Connection connection = datasource.getConnection())
        {
            Map<String, String> queryMapObj = null;

            queryMapObj = loginQuery.getLoginDetails(loginRequestDTO);

            String query = queryMapObj.get("queryString");
            try(PreparedStatement preparedStatement = connection.prepareStatement(query)){
                preparedStatement.setInt(1, loginRequestDTO.getUserID());
                preparedStatement.setString(2, loginRequestDTO.getPassword());

                try(ResultSet resultSet = preparedStatement.executeQuery())
                {
                    if (resultSet.next()) {
                        UserInfo user = new UserInfo(
                        resultSet.getInt("USER_ID"), 
                        resultSet.getString("NAME"), 
                        resultSet.getString("LAST_LOGGED_IN"));

                        return user;
                    }
                }
            }
        }
        catch (Exception e) {
            logger.error("Unexpected error occurred while retrieving user with loginId " + loginRequestDTO.toString(), e);
        }
        return null;
    }

    public String updateUser(loginRequestDTO loginRequestDTO)
    {

        try(Connection connection = datasource.getConnection())
        {


            Map<String, String> queryMapObj = null;

            queryMapObj = loginQuery.updateLastLogin(loginRequestDTO);

            String query = queryMapObj.get("queryString");

            try(PreparedStatement preparedStatement = connection.prepareStatement(query)){
                preparedStatement.setInt(1, loginRequestDTO.getUserID());
                int rowsUpdated = preparedStatement.executeUpdate();

                if (rowsUpdated > 0) {
                    logger.info("User last login updated successfully");
                    return "User Updated";

                } else {
                    logger.warn("No user found to update last login");
                }
            }
        }
        catch(Exception e){
            logger.error("Unexpected error occurred while updating user " + loginRequestDTO.toString(), e);
        }
        return null;
    }

    //===========================================================
    //BATCH DAM START
    //===========================================================


    public String OpenBatch(BatchOpenResponseDTO batchOpenResponseDTO)
    {
        try(Connection connection = datasource.getConnection())
        {
            if (batchOpenResponseDTO.getBatchID() == -1) 
            {
                String query = "INSERT INTO BATCH (BATCH_ID, USER_ID, BRANCH_CODE, BATCH_DATE, BATCH_STATUS) VALUES(NEXT VALUE FOR FCYTRANSACTION.BATCH_ID_SEQ,\n" + //
                                        " ?, ?, CURRENT DATE, 'OPEN' );";

                PreparedStatement ps = connection.prepareStatement("VALUES CURRENT SCHEMA");
                ResultSet rs = ps.executeQuery();

                if (rs.next()) {
                    logger.info("Current Schema: " + rs.getString(1));
                }
                try(PreparedStatement preparedStatement = connection.prepareStatement(query))
                {
                    preparedStatement.setInt(1, batchOpenResponseDTO.getUserID());
                    preparedStatement.setInt(2, batchOpenResponseDTO.getBranchID());
                    int rowsUpdated = preparedStatement.executeUpdate();
                    
                    if (rowsUpdated > 0) {
                    logger.info("Batch Opened successfully");
                    return "Batch Opened successfully";

                    } else {
                        logger.warn("Error Opening Batch");

                    }
                }
            }
            else
            {
                if(BatchStatus(batchOpenResponseDTO) == "CLOSE")
                {
                    
                    if(CheckUser(batchOpenResponseDTO))
                    {
                        if(BatchOpened(batchOpenResponseDTO))
                        {
                            return "Batch Opened successfully";
                        }
                    }
                }
                else
                {
                    logger.info("Batch Already Opened");
                    return "Batch Already Opened";
                }
            }

            
        }catch(Exception e)
        {
            logger.error("Unexpected error occurred while opening batch" + batchOpenResponseDTO.toString(), e);
        }
        return "Unexpected error occurred while opening batch";
    }

    public Boolean BatchOpened(BatchOpenResponseDTO batchOpenResponseDTO)
    {

        try(Connection connection = datasource.getConnection())
        {
            String query = "UPDATE BATCH  SET BATCH_STATUS = 'OPEN' WHERE BATCH_ID = ?;";

            try(PreparedStatement preparedStatement = connection.prepareStatement(query))
            {
                preparedStatement.setInt(1, batchOpenResponseDTO.getBatchID());
                int rowsUpdated = preparedStatement.executeUpdate();
                if (rowsUpdated > 0) {
                    return true;
                }
            }
        }
        catch(Exception e)
        {
            logger.error("Unexpected error occurred while opening batch" + batchOpenResponseDTO.toString(), e);
        }
        return false;

    }
    public Boolean CheckUser(BatchOpenResponseDTO batchOpenResponseDTO)
    {
        try(Connection connection = datasource.getConnection())
        {
            String query = "SELECT USER_ID FROM USERS u WHERE USER_ID = ? AND PASSWORD_HASH = ?;";
            try(PreparedStatement preparedStatement = connection.prepareStatement(query))
            {
                preparedStatement.setInt(1, batchOpenResponseDTO.getUserID());
                preparedStatement.setString(2, batchOpenResponseDTO.getPassword());
                try(ResultSet resultSet = preparedStatement.executeQuery())
                {
                    if (resultSet.getInt("USER_ID") == batchOpenResponseDTO.getUserID()) {
                        return true;
                    }
                }
            }
        }
        catch(Exception e)
        {
            logger.error("Authentication Failed Wrong Credentials" + batchOpenResponseDTO.toString(), e);
        }
        
        return false;
    }
    public String BatchStatus(BatchOpenResponseDTO batchOpenResponseDTO)
    {
        try(Connection connection = datasource.getConnection())
        {
            String query = "SELECT BATCH_STATUS FROM BATCH WHERE BATCH_ID = ?;";

            try(PreparedStatement preparedStatement = connection.prepareStatement(query))
            {
                preparedStatement.setInt(1, batchOpenResponseDTO.getBatchID());
                
                try(ResultSet resultSet = preparedStatement.executeQuery())
                {
                    if (resultSet.next()) {
                        BatchStatus batch = new BatchStatus(resultSet.getString("BATCH_STATUS"));
                        return batch.getBatchStatus();
                    }
                }

            }

        }
        catch(Exception e)
        {
            logger.error("Unexpected error occurred while checking batch status" + batchOpenResponseDTO.toString(), e);
        }
        return null;
    }

}


