package org.acme.services;

import java.sql.PreparedStatement;
import java.sql.Connection;
import java.sql.ResultSet;
import java.util.Map;

import org.jboss.logging.Logger;

import com.ibm.db2.jcc.am.lo;

import jakarta.enterprise.context.ApplicationScoped;

import jakarta.inject.Inject;
import jakarta.transaction.TransactionScoped;
import jakarta.transaction.Transactional;

import org.acme.QueryStore.BatchQuery;
import org.acme.QueryStore.LoginQuery;
import org.acme.QueryStore.UserQuery;
import org.acme.database.Datasources;
import org.acme.dto.BatchRequestDTO;
import org.acme.dto.BatchResponseDTO;
import org.acme.dto.BatchStatus;
import org.acme.dto.UserInfo;
import org.acme.dto.loginRequestDTO;
import org.acme.exceptions.BatchExceptions;

@ApplicationScoped 
public class MainService {
    @Inject 
    Logger logger;

    @Inject 
    Datasources datasource;

    @Inject 
    LoginQuery loginQuery;

    @Inject 
    BatchQuery batchQuery;

    @Inject 
    UserQuery userQuery;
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
                preparedStatement.setString(1, loginRequestDTO.getUserID());
                preparedStatement.setString(2, loginRequestDTO.getPassword());
                preparedStatement.setString(3, loginRequestDTO.getBranchID());

                try(ResultSet resultSet = preparedStatement.executeQuery())
                {
                    if (resultSet.next()) {
                        UserInfo user = new UserInfo(
                        resultSet.getString("USER_ID"), 
                        resultSet.getString("NAME"), 
                        resultSet.getString("LAST_LOGGED_IN"));

                        return user;
                    }
                }
            }
        }
        catch (Exception e) {
            logger.error("Unexpected error occurred while retrieving user with loginId " + loginRequestDTO.toString(), e);
            throw new RuntimeException(e);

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
                preparedStatement.setString(1, loginRequestDTO.getUserID());
                preparedStatement.setString(2, loginRequestDTO.getPassword());
                preparedStatement.setString(3, loginRequestDTO.getBranchID());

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
            throw new RuntimeException(e);

        }
        return null;
    }

    //===========================================================
    //BATCH OPEN DAM START
    //===========================================================


    @Transactional(rollbackOn = Exception.class)
    public BatchResponseDTO OpenBatch(BatchRequestDTO batchOpenRequestDTO)
    {
        try(Connection connection = datasource.getConnection())
        {
            logger.info("Outside pending");

            if("PENDING".equals(BatchStatus(batchOpenRequestDTO, connection)))
            {
                logger.info("Inside pending");
                    if(CheckUser(batchOpenRequestDTO, connection))
                    {
                                        logger.info("Inside check User");

                        if(BatchOpenedORCLOSED("OPEN", "PENDING", "PENDING",batchOpenRequestDTO, connection))
                        {
                                            logger.info("Inside Batch closed");

                            return new BatchResponseDTO(GetBatchID(batchOpenRequestDTO, connection, "OPEN"), 
                            "Batch Opened successfully");
                        }
                    }
            }
            else if (!UserExists(batchOpenRequestDTO, connection)) 
            {
                    logger.info("User Does Not Exists");
                    throw new BatchExceptions("User Does Not Exists");
                    //return new BatchResponseDTO(null, "User Does Not Exists");
            }
                
            else if (!UserBatchAlreadyOpen(batchOpenRequestDTO, connection)) 
                {
                    Map<String, String> queryMapObj = null;

                    queryMapObj = batchQuery.InsertBatch(batchOpenRequestDTO);

                    String query = queryMapObj.get("queryString");

                    PreparedStatement ps = connection.prepareStatement("VALUES CURRENT SCHEMA");
                    ResultSet rs = ps.executeQuery();

                    if (rs.next()) {
                        logger.info("Current Schema: " + rs.getString(1));
                    }
                    try(PreparedStatement preparedStatement = connection.prepareStatement(query))
                    {
                        preparedStatement.setString(1, batchOpenRequestDTO.getUserID());
                        preparedStatement.setString(2, batchOpenRequestDTO.getBranchID());
                        int rowsUpdated = preparedStatement.executeUpdate();
                        
                        if (rowsUpdated > 0) {
                        logger.info("Batch Opened successfully");
                        return new BatchResponseDTO(GetBatchID(batchOpenRequestDTO, connection, "OPEN"), 
                        "Batch Opened successfully");

                        } else {
                            throw new BatchExceptions("Error Opening Batch");
                            //logger.warn("Error Opening Batch");

                        }
                    }
                }
                else
                {
                    throw new BatchExceptions("User Already have an Open Batch");
                    //return new BatchResponseDTO(null, "User Already have an Open Batch");
                }
            
                // else
                // {
                //     logger.info("Batch Already Opened");
                //     return "Batch Already Opened";
                // }

            
        }
        catch(Exception e)
        {
            throw new BatchExceptions(e.getMessage());
        }
        throw new BatchExceptions("Unexpected error occurred while opening batch");
        //return new BatchResponseDTO(null, "Unexpected error occurred while opening batch");
    }


    
    public String GetBatchID(BatchRequestDTO batchOpenRequestDTO, Connection connection, String status)
    {
        String selectQuery = """
            SELECT BATCH_ID
            FROM FCYTRANSACTION.BATCH
            WHERE USER_ID = ?
            AND BRANCH_CODE = ?
            AND BATCH_DATE = CURRENT DATE
            AND BATCH_STATUS = ?
            """;

        try (PreparedStatement ps = connection.prepareStatement(selectQuery)) {

            ps.setString(1, batchOpenRequestDTO.getUserID());
            ps.setString(2, batchOpenRequestDTO.getBranchID());
            ps.setString(3, status);
            try (ResultSet rs = ps.executeQuery()) {
                logger.info("Inside RS");
                logger.info(rs);

                if (rs.next()) 
                {
                                    logger.info("Inside RS Next");

                    String batchID = rs.getString("BATCH_ID");
                    logger.info(batchID);
                    return batchID;   
                }
            }
        }catch(Exception e)
        {

            logger.error("Error Getting Batch ID" + batchOpenRequestDTO.toString(), e);
            throw new RuntimeException(e);
        }
        logger.info("test");

        return null;
    }
    // public Boolean CheckPending(batchOpenRequestDTO batchOpenRequestDTO)
    // {
    //     try(Connection connection = datasource.getConnection())
    //     {
    //         String query = ""
    //     } 
    //     catch (Exception e) 
    //     {
    //         // TODO: handle exception
    //     }
    //     return false;
    // }

    public Boolean UserExists(BatchRequestDTO batchOpenRequestDTO, Connection connection)
    {
        try
        {
            Map<String, String> queryMapObj = null;

            queryMapObj = userQuery.CheckUser();

            String query = queryMapObj.get("queryString");
            

            try(PreparedStatement preparedStatement = connection.prepareStatement(query))
            {
                preparedStatement.setString(1, batchOpenRequestDTO.getUserID());
                preparedStatement.setString(2, batchOpenRequestDTO.getPassword());
                preparedStatement.setString(3, batchOpenRequestDTO.getBranchID());

                try(ResultSet resultSet = preparedStatement.executeQuery())
                {
                    if(resultSet.next())
                    {
                        return true;
                    }
                }
            }
        } 
        catch (Exception e) 
        {
            logger.error("User Does Not Exists" + batchOpenRequestDTO.toString(), e);
            throw new BatchExceptions(e.getMessage());
        }
        return false;
    }

    public Boolean UserBatchAlreadyOpen(BatchRequestDTO batchOpenRequestDTO, Connection connection)
    {
        try 
        {
            Map<String, String> queryMapObj = null;

            queryMapObj = batchQuery.CheckStatus(batchOpenRequestDTO);

            String query = queryMapObj.get("queryString");

            try(PreparedStatement preparedStatement = connection.prepareStatement(query))
            {
                preparedStatement.setString(1, batchOpenRequestDTO.getUserID());
                preparedStatement.setString(2, "OPEN");
                try(ResultSet resultSet = preparedStatement.executeQuery())
                {
                    if (resultSet.next()) {
                        return true;
                    }
                }
            }

        } 
        catch (Exception e) 
        {
            logger.error("This user already have an open batch" + batchOpenRequestDTO.toString(), e);
            throw new RuntimeException(e);

        }
        return false;
    }


    public Boolean BatchOpenedORCLOSED(String setStatus, String s2, String s3,BatchRequestDTO batchOpenRequestDTO, Connection connection)
    {
        try
        {
            Map<String, String> queryMapObj = null;

            queryMapObj = batchQuery.UpdateStatus(batchOpenRequestDTO);

            String query = queryMapObj.get("queryString");
            
            try(PreparedStatement preparedStatement = connection.prepareStatement(query))
            {
                preparedStatement.setString(1, setStatus);
                preparedStatement.setString(2, batchOpenRequestDTO.getUserID());
                preparedStatement.setString(3, s2);
                preparedStatement.setString(4, s3);
                int rowsUpdated = preparedStatement.executeUpdate();
                if (rowsUpdated > 0) {
                    return true;
                }
            }
        }
        catch(Exception e)
        {
            logger.error("Unexpected error occurred while opening batch" + batchOpenRequestDTO.toString(), e);
            throw new RuntimeException(e);

        }
        return false;

    }


    public Boolean CheckUser(BatchRequestDTO batchOpenRequestDTO, Connection connection)
    {
        try
        {

            Map<String, String> queryMapObj = null;

            queryMapObj = userQuery.CheckUser();

            String query = queryMapObj.get("queryString");

            try(PreparedStatement preparedStatement = connection.prepareStatement(query))
            {
                preparedStatement.setString(1, batchOpenRequestDTO.getUserID());
                preparedStatement.setString(2, batchOpenRequestDTO.getPassword());
                preparedStatement.setString(3, batchOpenRequestDTO.getBranchID());
                try(ResultSet resultSet = preparedStatement.executeQuery())
                {
                    if (resultSet.next()) {
                        return true;
                    }
                }
            }
        }
        catch(Exception e)
        {
            logger.error("Authentication Failed Wrong Credentials" + batchOpenRequestDTO.toString(), e);
            throw new RuntimeException(e);

        }
        
        return false;
    }

    
    public String BatchStatus(BatchRequestDTO batchOpenRequestDTO, Connection connection)
    {
        try
        {

            Map<String, String> queryMapObj = null;

            queryMapObj = batchQuery.GetStatus(batchOpenRequestDTO);

            String query = queryMapObj.get("queryString");

            try(PreparedStatement preparedStatement = connection.prepareStatement(query))
            {
                preparedStatement.setString(1, batchOpenRequestDTO.getUserID());
                
                try(ResultSet resultSet = preparedStatement.executeQuery())
                {
                    logger.info("Inside RS 2");
                    if (resultSet.next()) {
                                            logger.info("Inside RS 3");

                        BatchStatus batch = new BatchStatus(resultSet.getString("BATCH_STATUS"));
                        logger.info(batch.getBatchStatus());
                        return batch.getBatchStatus();
                    }
                }

            }

        }
        catch(Exception e)
        {
            logger.error("Unexpected error occurred while checking batch status" + batchOpenRequestDTO.toString(), e);
            throw new RuntimeException(e);
        }
        return null;
    }


    //=================================================================
    //BATCH CLOSE STATE 
    //=================================================================

    public Boolean IsBatchBalanced(BatchRequestDTO batchRequestDTO, Connection connection)
    {
        try
        {
            String query = "SELECT DR_AMOUNT, CR_AMOUNT  FROM BATCH WHERE USER_ID = ? AND BATCH_DATE = CURRENT DATE AND BATCH_STATUS = 'OPEN' ORDER BY BATCH_ID DESC FETCH FIRST 1 ROW ONLY;";
            try(PreparedStatement preparedStatement = connection.prepareStatement(query))  
            {
                preparedStatement.setString(1, batchRequestDTO.getUserID());
                try(ResultSet resultSet = preparedStatement.executeQuery())
                {
                    if(resultSet.next())
                    {
                        double dr = resultSet.getDouble("DR_AMOUNT");
                        double cr = resultSet.getDouble("CR_AMOUNT");

                        double sum = cr + dr;
                        
                        if (sum == 0) {
                            return true;
                        }
                    }
                }
            }
        } catch (Exception e) {

            logger.error("Unexpected error occurred while checking batch balance" + batchRequestDTO.toString(), e);
            throw new RuntimeException(e);        
        }
        return false;
    }


    @Transactional(rollbackOn = Exception.class)
    public BatchResponseDTO CloseBatch(BatchRequestDTO batchRequestDTO)
    {
        try(Connection connection = datasource.getConnection()) 
        { 
            
            if(("OPEN".equals(BatchStatus(batchRequestDTO, connection))) && (UserExists(batchRequestDTO, connection)))
            {
                if (IsBatchBalanced(batchRequestDTO, connection)) 
                {
                    String batchID = GetBatchID(batchRequestDTO, connection, "OPEN");
                    if(BatchOpenedORCLOSED("CLOSE", "OPEN", "OPEN", batchRequestDTO, connection))
                    {
                        return new BatchResponseDTO(batchID, "Batch Closed Successfully");
                    }
                }
                else
                {
                    return new BatchResponseDTO(null, "Batch is not balance");
                }
                
            }
            else if(("CLOSE".equals(BatchStatus(batchRequestDTO, connection))) && (UserExists(batchRequestDTO, connection)))
            {
                return new BatchResponseDTO(null, "User does not have any open batch");
            }
            else if(!UserExists(batchRequestDTO, connection))
            {
                return new BatchResponseDTO(null, "User does not exists");

            }
            return new BatchResponseDTO(null, "Error Closing Batch");
        } catch (Exception e) {
            
            logger.error("Unexpected error occurred while checking batch balance" + batchRequestDTO.toString(), e);
            throw new RuntimeException(e);    
        }
    }

}


