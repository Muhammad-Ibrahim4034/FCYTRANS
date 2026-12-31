
package org.acme.services;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import org.acme.database.Datasources;
import org.acme.dto.UpdateTransactionRequestDTO;
import org.acme.dto.UpdateTransactionResponseDTO;
import org.acme.exceptions.TransactionPostingException;
import org.acme.querystore.select.SelectTransactionQuery;
import org.acme.querystore.update.UpdateTransactionQuery;
import org.acme.querystore.update.UpdateAccountQuery;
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

    @Inject
    SelectTransactionQuery selectTransactionQuery;

    @Inject
    UpdateTransactionQuery updateTransactionQuery;

    @Inject
    UpdateAccountQuery updateAccountQuery;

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

        try (Connection connection = datasource.getConnection()) {

            int updatedRecords = 0;
            int updatedAccounts = 0;

            // 5. Update transactions with matching branch code
            try (PreparedStatement ps =
                    connection.prepareStatement(
                            updateTransactionQuery.updateMatchingBranch)) {

                ps.setString(1, userId.trim());
                ps.setString(2, ftrId.trim());
                ps.setString(3, branchCode.trim());

                updatedRecords += ps.executeUpdate();
            }

            // 6. Update transactions with different branch code
            try (PreparedStatement ps =
                    connection.prepareStatement(
                            updateTransactionQuery.updateDifferentBranch)) {

                ps.setString(1, userId.trim());
                ps.setString(2, ftrId.trim());
                ps.setString(3, branchCode.trim());

                updatedRecords += ps.executeUpdate();
            }

            // 7. Check updated records
            if (updatedRecords == 0) {
                throw new TransactionPostingException(
                        "No transaction found for FTR_ID: " + ftrId
                );
            }

            // 8. Select customer transaction details
            try (PreparedStatement selectPS =
                    connection.prepareStatement(
                            selectTransactionQuery.selectCustomerTransaction)) {

                selectPS.setString(1, ftrId.trim());

                try (ResultSet rs = selectPS.executeQuery()) {

                    // 9. Update corresponding account balances
                    try (PreparedStatement accountPS =
                            connection.prepareStatement(
                                    updateAccountQuery.updateAccountBalance)) {

                        while (rs.next()) {

                            BigDecimal amount =
                                    rs.getBigDecimal("AMOUNT");

                            // Throw exception if amount is NULL
                            if (amount == null) {
                                throw new TransactionPostingException(
                                        "AMOUNT is NULL for FTR_ID: " + ftrId
                                );
                            }

                            String transactionBranchCode =
                                    rs.getString("BRANCH_CODE");

                            String accountTypeId =
                                    rs.getString("ACCOUNT_TYPE_ID");

                            String customerNo =
                                    rs.getString("CUSTOMER_NO");

                            String runNo =
                                    rs.getString("RUN_NO");

                            String checkDigit =
                                    rs.getString("CHECK_DIGIT");

                            accountPS.setBigDecimal(1, amount);
                            accountPS.setString(2, transactionBranchCode);
                            accountPS.setString(3, accountTypeId);
                            accountPS.setString(4, customerNo);
                            accountPS.setString(5, runNo);
                            accountPS.setString(6, checkDigit);

                            int accountRowsUpdated =
                                    accountPS.executeUpdate();

                            // Ensure matching account exists
                            if (accountRowsUpdated == 0) {
                                throw new TransactionPostingException(
                                        "Account not found for customer: "
                                        + customerNo
                                );
                            }

                            updatedAccounts += accountRowsUpdated;
                        }
                    }
                }
            }

            // 10. Log successful updates
            logger.info(
                    "Transaction updated successfully. FTR_ID: "
                    + ftrId
                    + ", Transactions updated: "
                    + updatedRecords
                    + ", Accounts updated: "
                    + updatedAccounts
            );

            return new UpdateTransactionResponseDTO(
                    updatedRecords,
                    "Transaction updated successfully"
            );

        } catch (TransactionPostingException e) {

            throw e;

        } catch (Exception e) {

            logger.error(
                    "Unexpected error while updating transaction", e
            );

            throw new TransactionPostingException(
                    "Unexpected error occurred while updating transaction",
                    e
            );
        }
    }
}
