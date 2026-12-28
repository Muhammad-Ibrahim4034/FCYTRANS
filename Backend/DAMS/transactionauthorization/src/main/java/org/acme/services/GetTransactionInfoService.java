
package org.acme.services;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import org.acme.database.Datasources;
import org.acme.dto.GetTransactionInfoRequestDTO;
import org.acme.dto.GetTransactionInfoResponseDTO;
import org.acme.exceptions.TransactionPostingException;
import org.jboss.logging.Logger;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

@ApplicationScoped
public class GetTransactionInfoService {

    @Inject
    Datasources datasource;

    @Inject
    Logger logger;

    public GetTransactionInfoResponseDTO getTransactionInfo(
            GetTransactionInfoRequestDTO request) {

        // 1. Validate request
        if (request == null) {
            throw new TransactionPostingException("Invalid Request");
        }

        String ftrId = request.getFtrID();
        String userId = request.getLoggedInUserID();
        String branchCode = request.getLoggedInBranchCD();

        if (ftrId == null || ftrId.trim().isEmpty()) {
            throw new TransactionPostingException("FTR_ID is required");
        }

        if (userId == null || userId.trim().isEmpty()) {
            throw new TransactionPostingException("USER_ID is required");
        }

        if (branchCode == null || branchCode.trim().isEmpty()) {
            throw new TransactionPostingException(
                    "Logged in branch code is required");
        }

        ftrId = ftrId.trim();
        userId = userId.trim();
        branchCode = branchCode.trim();

        try (Connection connection = datasource.getConnection()) {

            // 2. Check user permission
            String permissionQuery = """
                    SELECT RIGHT_ID
                    FROM USER_PERMISSION_MAPPING
                    WHERE USER_ID = ?
                    """;

            boolean hasPSTPermission = false;
            boolean hasAUTHPermission = false;

            try (PreparedStatement ps =
                         connection.prepareStatement(permissionQuery)) {

                ps.setString(1, userId);

                try (ResultSet rs = ps.executeQuery()) {

                    while (rs.next()) {

                        String rightId = rs.getString("RIGHT_ID");

                        if ("PST".equalsIgnoreCase(rightId)) {
                            hasPSTPermission = true;
                        }

                        if ("AUTH".equalsIgnoreCase(rightId)) {
                            hasAUTHPermission = true;
                        }
                    }
                }
            }

            if (!hasPSTPermission && !hasAUTHPermission) {
                throw new TransactionPostingException(
                        "User does not have PST or AUTH permission");
            }

            // 3. Fetch transactions
            String transactionQuery = """
                    SELECT REF_NO,
                           VOUCHER_NO,
                           VOUCHER_YEAR,
                           FTR_ID,
                           GL_IDEN,
                           BRANCH_CODE,
                           INSTRUMENT_NO,
                           TRAN_NO
                    FROM TRANSACTIONS
                    WHERE FTR_ID = ?
                    """;

            String customerRefNo = null;
            String customerVoucherNo = null;
            String customerVoucherYear = null;
            String customerInstrumentNo = null;
            String customerTransactionNo = null;

            String currentRefNo = null;
            String currentVoucherNo = null;
            String currentVoucherYear = null;
            String currentTransactionNo = null;

            boolean customerFound = false;
            boolean currentFound = false;

            try (PreparedStatement ps =
                         connection.prepareStatement(transactionQuery)) {

                ps.setString(1, ftrId);

                try (ResultSet rs = ps.executeQuery()) {

                    while (rs.next()) {

                        String refNo = rs.getString("REF_NO");
                        String voucherNo = rs.getString("VOUCHER_NO");
                        String voucherYear = rs.getString("VOUCHER_YEAR");
                        String instrumentNo = rs.getString("INSTRUMENT_NO");
                        String tranNo = rs.getString("TRAN_NO");

                        String glIden = rs.getString("GL_IDEN");
                        String transactionBranch =
                                rs.getString("BRANCH_CODE");

                        // 4. Customer transaction
                        // GL_IDEN = M
                        // BRANCH_CODE != loggedInBranchCD

                        if ("M".equalsIgnoreCase(glIden)
                                && transactionBranch != null
                                && !branchCode.equals(
                                        transactionBranch.trim())) {

                            if (customerFound) {
                                throw new TransactionPostingException(
                                        "Multiple customer transactions found");
                            }

                            customerRefNo = refNo;
                            customerVoucherNo = voucherNo;
                            customerVoucherYear = voucherYear;
                            customerInstrumentNo = instrumentNo;
                            customerTransactionNo = tranNo;

                            customerFound = true;
                        }

                        // 5. Current branch transaction
                        // GL_IDEN = A
                        // BRANCH_CODE = loggedInBranchCD

                        if ("A".equalsIgnoreCase(glIden)
                                && transactionBranch != null
                                && branchCode.equals(
                                        transactionBranch.trim())) {

                            if (currentFound) {
                                throw new TransactionPostingException(
                                        "Multiple current branch transactions found");
                            }

                            currentRefNo = refNo;
                            currentVoucherNo = voucherNo;
                            currentVoucherYear = voucherYear;
                            currentTransactionNo = tranNo;

                            currentFound = true;
                        }
                    }
                }
            }

            // 6. Validate transactions
            if (!customerFound) {
                throw new TransactionPostingException(
                        "Customer transaction not found");
            }

            if (!currentFound) {
                throw new TransactionPostingException(
                        "Current branch transaction not found");
            }

            logger.info(
                    "Transaction information fetched successfully. FTR_ID: "
                            + ftrId);

            // 7. Return response according to user permission

            // PST USER
            if (hasPSTPermission && !hasAUTHPermission) {

                return new GetTransactionInfoResponseDTO(

                        customerRefNo,
                        customerVoucherNo,
                        customerVoucherYear,
                        customerInstrumentNo,

                        null, // customerTransactionNo

                        currentRefNo,
                        currentVoucherNo,
                        currentVoucherYear,

                        null  // currentTransactionNo
                );
            }

            // AUTH USER
            if (hasAUTHPermission && !hasPSTPermission) {

                return new GetTransactionInfoResponseDTO(

                        null, // customerRefNo
                        customerVoucherNo,
                        customerVoucherYear,
                        customerInstrumentNo,

                        customerTransactionNo,

                        null, // currentRefNo
                        currentVoucherNo,
                        currentVoucherYear,

                        currentTransactionNo
                );
            }

            // User has both permissions
            throw new TransactionPostingException(
                    "User has both PST and AUTH permissions. "
                    + "Please assign only one permission for this operation.");

        } catch (TransactionPostingException e) {

            throw e;

        } catch (Exception e) {

            logger.error(
                    "Unexpected error while fetching transaction information",
                    e);

            throw new TransactionPostingException(
                    "Unexpected error occurred while fetching transaction information",
                    e
            );
        }
    }
}
