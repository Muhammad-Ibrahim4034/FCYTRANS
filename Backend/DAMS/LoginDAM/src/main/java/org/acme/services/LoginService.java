package org.acme.services;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Map;

import org.acme.QueryStore.LoginQuery;
import org.acme.database.Datasources;
import org.acme.dto.loginRequestDTO;
import org.acme.dto.loginResponseDTO;
import org.acme.querystore.select.UsersSelect;
import org.acme.querystore.update.UsersUpdate;
import org.jboss.logging.Logger;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

@ApplicationScoped 
public class LoginService 
{

    @Inject 
    Logger logger;

    @Inject 
    Datasources datasource;

    @Inject 
    LoginQuery loginQuery;

    @Inject
    JwtService jwtService;

    @Inject 
    UsersUpdate usersUpdate;

    @Inject 
    UsersSelect usersSelect;

    //===========================================================
    //LOGIN DAM START
    //===========================================================

    @Transactional(rollbackOn = Exception.class)
    public loginResponseDTO Login(loginRequestDTO loginRequestDTO)
    {

        try(Connection connection = datasource.getConnection())
        {
            Map<String, String> queryMapObj = null;

            queryMapObj = loginQuery.getLoginDetails(loginRequestDTO);

            String query = queryMapObj.get("queryString");

            if(IsCoolPeriod(loginRequestDTO, connection))
            {
                try(PreparedStatement preparedStatement = connection.prepareStatement(query))
                {
                    preparedStatement.setString(1, loginRequestDTO.getUserID());
                    preparedStatement.setString(2, loginRequestDTO.getBranchID());
                    preparedStatement.setString(3, loginRequestDTO.getPassword());

                    try(ResultSet resultSet = preparedStatement.executeQuery())
                    {
                        if (resultSet.next()) 
                        {

                            if(updateUser(loginRequestDTO, connection).equals("User Updated"))
                            {
                                String token = jwtService.generateToken(resultSet.getString("USER_ID"), resultSet.getString("BRANCH_CODE"));

                                return new loginResponseDTO(resultSet.getString("USER_ID"), 
                                                            resultSet.getString("BRANCH_CODE"), 
                                                            LocalDate.now().toString(), 
                                                            resultSet.getString("MODULE_NAME"), 
                                                            resultSet.getString("GROUP_NAME"), 
                                                            resultSet.getString("RIGHT_NAME"), 
                                                            resultSet.getString("INVALID_ATTEMPTs"), 
                                                            resultSet.getString("LAST_LOGGED_IN"), 
                                                            "Login Success",
                                                            token,
                                                            resultSet.getBoolean("BRANCH_AD"));
                            }
                        }
                        else
                        {
                            if(updateInvalidAttempt(loginRequestDTO, connection))
                            {
                                return new loginResponseDTO(null, null, null, 
                                                            null, null, null, 
                                                            null, null,
                                                            "Invalid Credentials and Invalid login updated",
                                                            null, null);
                            }
                        }
                        
                    }
                }
            }
            else
            {
                return new loginResponseDTO(null, null, null,
                                            null, null, null,
                                            null, null,
                                            "Account temporarily locked. Try again after " +
                                            getRemainingLockTime(loginRequestDTO, connection) + ".",
                                            null, null);                   
            }
            //throw exception
            return null;
        }
        catch (Exception e) 
        {
            logger.error("Unexpected error occurred while retrieving user with loginId " + loginRequestDTO.toString(), e);
            throw new RuntimeException(e);
        }
    }

    public String updateUser(loginRequestDTO loginRequestDTO, Connection connection)
    {
        Map<String, String> queryMapObj = null;

        queryMapObj = loginQuery.updateLastLogin(loginRequestDTO);

        String query = queryMapObj.get("queryString");

        try(PreparedStatement preparedStatement = connection.prepareStatement(query))
        {
            preparedStatement.setString(1, loginRequestDTO.getUserID());
            preparedStatement.setString(2, loginRequestDTO.getPassword());
            preparedStatement.setString(3, loginRequestDTO.getBranchID());

            int rowsUpdated = preparedStatement.executeUpdate();

            if (rowsUpdated > 0) 
            {
                logger.info("User last login and invalid attempts updated successfully");
                return "User Updated";
            } 
            else 
            {
                logger.warn("No user found to update last login");
            }
            }
        
        catch(Exception e)
        {
            logger.error("Unexpected error occurred while updating user " + loginRequestDTO.toString(), e);
            throw new RuntimeException(e);
        }
        return null;
    }

    public Boolean updateInvalidAttempt(loginRequestDTO loginRequestDTO, Connection connection)
    {
        Map<String, String> queryMapObj = null;

        queryMapObj = usersUpdate.updateLastLogin();

        String query = queryMapObj.get("queryString");

        try(PreparedStatement preparedStatement = connection.prepareStatement(query)) 
        {
            preparedStatement.setString(1, loginRequestDTO.getUserID());
            preparedStatement.setString(2, loginRequestDTO.getBranchID());

            int rowsUpdated = preparedStatement.executeUpdate();

            if (rowsUpdated > 0) 
            {
                logger.info("User last invalid login and invalid attempts updated successfully");
                return true;
            } 
            else 
            {
                logger.warn("No user found to update last login");
                return false;
            }

        } 
        catch (Exception e) 
        {
            logger.error("Unexpected error occurred while updating user " + loginRequestDTO.toString(), e);
            throw new RuntimeException(e);        
        }
    }

    public Boolean IsCoolPeriod(loginRequestDTO loginRequestDTO, Connection connection)
    {
        Map<String, String> queryMapObj = null;

        queryMapObj = usersSelect.GetInvalid();

        String query = queryMapObj.get("queryString");

        try(PreparedStatement preparedStatement = connection.prepareStatement(query))
        {
            preparedStatement.setString(1, loginRequestDTO.getUserID());
            preparedStatement.setString(2, loginRequestDTO.getBranchID());

            try(ResultSet resultSet = preparedStatement.executeQuery())
            {
                if(resultSet.next())
                {
                    int invalidAttempts = resultSet.getInt("INVALID_ATTEMPTS");

                    // Allow login if fewer than 3 invalid attempts
                    if(invalidAttempts < 3)
                    {
                        return true;
                    }

                    Timestamp lastInvalidLogin = resultSet.getTimestamp("LAST_INVALID_LOGIN");

                    if(lastInvalidLogin != null)
                    {
                        LocalDateTime lastLogin = lastInvalidLogin.toLocalDateTime();

                        // Allow login if one hour has passed
                        return !lastLogin.plusHours(1).isAfter(LocalDateTime.now());
                    }

                    return false;
                }

                // Let the login query handle nonexistent users
                return true;
            }
        }
        catch(Exception e)
        {
            logger.error("Unexpected error occurred while getting user cool down period", e);
            throw new RuntimeException(e);
        }
    }

    public String getRemainingLockTime(loginRequestDTO loginRequestDTO, Connection connection)
    {
        Map<String, String> queryMapObj = null;

        queryMapObj = usersSelect.GetLastInvalidLogin();

        String query = queryMapObj.get("queryString");

        try(PreparedStatement preparedStatement = connection.prepareStatement(query))
        {
            preparedStatement.setString(1, loginRequestDTO.getUserID());
            preparedStatement.setString(2, loginRequestDTO.getBranchID());

            try(ResultSet resultSet = preparedStatement.executeQuery())
            {
                if(resultSet.next())
                {
                    Timestamp lastInvalidLogin = resultSet.getTimestamp("LAST_INVALID_LOGIN");

                    if(lastInvalidLogin != null)
                    {
                        LocalDateTime unlockTime = lastInvalidLogin.toLocalDateTime().plusHours(1);
                        LocalDateTime currentTime = LocalDateTime.now();

                        if(currentTime.isBefore(unlockTime))
                        {
                            java.time.Duration remaining = java.time.Duration.between(currentTime, unlockTime);

                            long minutes = remaining.toMinutes();
                            long seconds = remaining.toSecondsPart();

                            return minutes + " minutes and " + seconds + " seconds";
                        }
                    }
                }
            }
        }
        catch(Exception e)
        {
            logger.error("Error calculating remaining lock time", e);
            throw new RuntimeException(e);
        }

        return "0 minutes";
    }
}
