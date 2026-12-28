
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

        // 4. Validate BRANCH_CODE
        String branchCode = request.getLoggedInBranchCD();

        if (branchCode == null || branchCode.trim().isEmpty()) {
            throw new TransactionPostingException("BRANCH_CODE is required");
        }

        // 5. Update queries

        // Query 1: Matching branch code
        String query = """
                UPDATE TRANSACTIONS
                SET TRAN_NO = TRAN_NO_SEQUENCE.NEXTVAL,
                    STATUS_CODE = 'A40',
                    AUTH_ID = ?,
                    AUTH_DATE = SYSDATE
                WHERE FTR_ID = ?
                  AND BRANCH_CODE = ?
                """;

        // Query 2: Different branch code
        String query2 = """
                UPDATE TRANSACTIONS
                SET TRAN_NO = Tran_No_Sequence_1.NEXTVAL,
                    STATUS_CODE = 'A40',
                    AUTH_ID = ?,
                    AUTH_DATE = SYSDATE
                WHERE FTR_ID = ?
                  AND BRANCH_CODE != ?
                """;

        try (Connection connection = datasource.getConnection()) {

            int updatedRecords = 0;

            // 6. Execute first query
            try (PreparedStatement ps = connection.prepareStatement(query)) {

                ps.setString(1, userId.trim());
                ps.setString(2, ftrId.trim());
                ps.setString(3, branchCode.trim());

                updatedRecords += ps.executeUpdate();
            }

            // 7. Execute second query
            try (PreparedStatement ps = connection.prepareStatement(query2)) {

                ps.setString(1, userId.trim());
                ps.setString(2, ftrId.trim());
                ps.setString(3, branchCode.trim());

                updatedRecords += ps.executeUpdate();
            }

            // 8. Check updated records
            if (updatedRecords == 0) {
                throw new TransactionPostingException(
                        "No transaction found for FTR_ID: " + ftrId);
            }

            logger.info(
                    "Transaction updated successfully. FTR_ID: "
                    + ftrId
                    + ", Total records updated: "
                    + updatedRecords
            );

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
