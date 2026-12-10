package org.acme.services;

import java.sql.PreparedStatement;
import java.sql.Connection;
import java.sql.ResultSet;
import org.jboss.logging.Logger;

import jakarta.enterprise.context.ApplicationScoped;

import jakarta.inject.Inject;

import org.acme.database.Datasources;
import org.acme.dto.UserInfo;
import org.acme.dto.loginRequestDTO;

@ApplicationScoped 
public class MainService {
    @Inject 
    Logger logger;

    @Inject 
    Datasources datasource;
    
    public UserInfo Login(loginRequestDTO loginRequestDTO){

        try(Connection connection = datasource.getConnection())
        {
            String query = "SELECT USER_ID, NAME, LAST_LOGGED_IN  FROM USERS u WHERE USER_ID = ? AND PASSWORD_HASH = ?";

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

            String query = "UPDATE USERS SET LAST_LOGGED_IN = VARCHAR_FORMAT(CURRENT TIMESTAMP + 5 HOURS , 'YYYY-MM-DD HH24:MI:SS') WHERE USER_ID = ?";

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
}


