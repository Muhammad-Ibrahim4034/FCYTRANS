
package org.acme.services;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.util.LinkedHashMap;
import java.util.Map;

import org.acme.QueryStore.LogoutQuery;
import org.acme.database.Datasources;
import org.acme.dto.ApiResponse;
import org.acme.dto.logoutRequestDTO;
import org.acme.utils.RequestUtils;
import org.jboss.logging.Logger;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

@ApplicationScoped
public class LogoutService {

    @Inject
    Logger logger;

    @Inject
    Datasources datasource;

    @Inject
    LogoutQuery logoutQuery;

    //===========================================================
    // LOGOUT START
    //===========================================================

    @Transactional(rollbackOn = Exception.class)
    public ApiResponse Logout(logoutRequestDTO request) {

        try {

            // =========================================
            // 1. VALIDATE REQUEST
            // =========================================

            if (request.getLoggedInBranchCD() == null || request.getLoggedInUserID() == null) {

                return new ApiResponse(
                        null,
                        "Invalid Request",
                        false
                );
            }


            // =========================================
            // 2. VALIDATE REQUIRED PARAMETERS
            // =========================================

            Map<String, String> requiredFields = new LinkedHashMap<>();

            requiredFields.put(
                    "LOGGEDIN USER ID",
                    request.getLoggedInUserID()
            );

            requiredFields.put(
                    "LOGGEDIN BRANCH CODE",
                    request.getLoggedInBranchCD()
            );

            requiredFields.put(
                    "BATCH ID",
                    request.getBatchID()
            );

            // String validationError =
            //         RequestUtils.getMissingField(requiredFields);

            // if (validationError != null) {

            //     return new ApiResponse(
            //             null,
            //             validationError,
            //             false
            //     );
            // }


            // =========================================
            // 3. UPDATE USERS TABLE
            // =========================================

            try (Connection connection = datasource.getConnection()) {

                Map<String, String> userQueryMap =
                        logoutQuery.updateUserLogoutStatus();

                String userQuery = userQueryMap.get("queryString");

                try (PreparedStatement preparedStatement =
                        connection.prepareStatement(userQuery)) {

                    preparedStatement.setString(1, request.getLoggedInUserID());
                    preparedStatement.setString(2, request.getLoggedInBranchCD());

                    int userRowsUpdated = preparedStatement.executeUpdate();

                    if (userRowsUpdated == 0) {

                        logger.warn("No user found for logout: "
                                + request.getLoggedInUserID());

                        return new ApiResponse(
                                null,
                                "User not found",
                                false
                        );
                    }
                }

                logger.info("User logout status updated successfully");


                // =========================================
                // 4. UPDATE BATCH STATUS IF OPEN
                // =========================================
                if(request.getBatchID() != null && !request.getBatchID().trim().isEmpty())
                {
                    Map<String, String> batchQueryMap =
                        logoutQuery.updateBatchStatus();

                    String batchQuery = batchQueryMap.get("queryString");

                    try (PreparedStatement preparedStatement =
                            connection.prepareStatement(batchQuery)) {

                        preparedStatement.setString(1, request.getLoggedInUserID());
                        preparedStatement.setString(2, request.getBatchID());
                        preparedStatement.setString(3, request.getLoggedInBranchCD());

                        int batchRowsUpdated = preparedStatement.executeUpdate();

                        if (batchRowsUpdated > 0) {

                            logger.info("Batch status changed from OPEN to PENDING");

                        } else {

                            logger.info("No OPEN batch found. Batch status remains unchanged.");
                        }
                    }
                }
                
            }


            // =========================================
            // 5. RETURN SUCCESS
            // =========================================

            return new ApiResponse(
                    null,
                    "Logout Successful",
                    true
            );

        } catch (Exception e) {

            logger.error("Error during logout", e);

            throw new RuntimeException("Error during logout", e);
        }
    }
}
