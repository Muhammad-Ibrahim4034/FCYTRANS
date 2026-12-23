package org.acme.services;

import java.sql.Connection;
import java.sql.PreparedStatement;

import org.acme.database.Datasources;
import org.acme.dto.UpdateTransactionRequestDTO;
import org.acme.dto.UpdateTransactionResponseDTO;
import org.acme.exceptions.TransactionPostingException;
import org.jboss.logging.Logger;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

@ApplicationScoped
public class UpdateTransactionService {

    @Inject
    Datasources datasource;

    @Inject
    Logger logger;

    @Transactional(rollbackOn = Exception.class)
    public UpdateTransactionResponseDTO updateTransaction(
            UpdateTransactionRequestDTO request) {

        // 1. Validate request
        if (request == null) {
            throw new TransactionPostingException("Invalid Request");
        }

        // 2. Validate FTR_ID
        String ftrId = request.getFtrID();

        if (ftrId == null || ftrId.trim().isEmpty()) {
            throw new TransactionPostingException("FTR_ID is required");
        }

        // 3. Validate USER_ID
        String userId = request.getLoggedInUserID();

        if (userId == null || userId.trim().isEmpty()) {
            throw new TransactionPostingException("USER_ID is required");
        }


        // 4. Update transaction
        String query = """
                UPDATE TRANSACTIONS
                SET TRAN_NO = TRAN_NO_SEQUENCE.NEXTVAL,
                    AUTH_ID = ?,
                    AUTH_DATE = SYSDATE
                WHERE FTR_ID = ?
                """;

        try (Connection connection = datasource.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(query)) {

            preparedStatement.setString(1, userId.trim());
            preparedStatement.setString(2, ftrId.trim());

            int updatedRecords = preparedStatement.executeUpdate();

            // 5. Check whether record was updated
            if (updatedRecords == 0) {
                throw new TransactionPostingException(
                        "No transaction found for FTR_ID: " + ftrId);
            }

            logger.info("Transaction updated successfully. FTR_ID: " + ftrId);

            return new UpdateTransactionResponseDTO(
                    updatedRecords,
                    "Transaction updated successfully"
            );

        } catch (TransactionPostingException e) {
            throw e;
        } catch (Exception e) {
            logger.error("Unexpected error while updating transaction", e);

            throw new TransactionPostingException(
                    "Unexpected error occurred while updating transaction", e
            );
        }
    }
}