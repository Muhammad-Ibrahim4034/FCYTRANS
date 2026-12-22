
package org.acme.services;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Map;

import javax.sql.DataSource;

import org.acme.QueryStore.AccountQuery;
import org.acme.QueryStore.BranchQuery;
import org.acme.dto.AccountDetails;
import org.acme.dto.AccountRequestDTO;
import org.acme.dto.ApiResponse;
import org.jboss.logging.Logger;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

@ApplicationScoped
public class AccountService {

    @Inject
    Logger loggerObj;

    @Inject
    AccountQuery accountQuery;

    @Inject
    BranchQuery branchQuery;

    @Inject
    DataSource dataSource;

    public ApiResponse GetAccountDetails(AccountRequestDTO request) {

        try {

            // 1. Validate request
            if (request == null) {
                return new ApiResponse(
                        null,
                        "Invalid Request",
                        false
                );
            }

            // 2. Validate branch code
            String branchCode = request.getBranchCode();

            if (branchCode == null || branchCode.trim().isEmpty()) {
                return new ApiResponse(
                        null,
                        "Invalid Branch Code",
                        false
                );
            }

            branchCode = branchCode.trim();

            // 3. Validate currency code
            String currencyCode = request.getCurrencyCode();

            if (currencyCode == null || currencyCode.trim().isEmpty()) {
                return new ApiResponse(
                        null,
                        "Currency Code is required",
                        false
                );
            }

            currencyCode = currencyCode.trim().toUpperCase();

            // 4. Validate account number
            String accountNumber = request.getAccountNumber();

            if (accountNumber == null || accountNumber.trim().isEmpty()) {
                return new ApiResponse(
                        null,
                        "Account Number is required",
                        false
                );
            }

            accountNumber = accountNumber.trim().toUpperCase();

            // 5. Validate account identifier type
            String identifierType = request.getAccountIdentifierType();

            if (identifierType == null || identifierType.trim().isEmpty()) {
                return new ApiResponse(
                        null,
                        "Account Identifier Type is required",
                        false
                );
            }

            identifierType = identifierType.trim().toUpperCase();

            // 6. Validate branch FCY authorization
            Map<String, String> branchQueryMap =
                    branchQuery.GetBranchAuthorization();

            String branchSql = branchQueryMap.get("queryString");

            if (branchSql == null || branchSql.trim().isEmpty()) {
                loggerObj.error("Branch authorization query is missing");

                return new ApiResponse(
                        null,
                        "Internal Server Error",
                        false
                );
            }

            try (Connection con = dataSource.getConnection();
                 PreparedStatement ps = con.prepareStatement(branchSql)) {

                ps.setString(1, branchCode);

                try (ResultSet rs = ps.executeQuery()) {

                    if (!rs.next()) {
                        return new ApiResponse(
                                null,
                                "Branch Not Found",
                                false
                        );
                    }

                    boolean branchAuthorized =
                            rs.getBoolean("BRANCH_AD");

                    if (rs.wasNull() || !branchAuthorized) {
                        return new ApiResponse(
                                null,
                                "Branch is not authorized to do FCY transaction",
                                false
                        );
                    }
                }
            }

            // 7. Fetch account details based on identifier type
            AccountDetails account = new AccountDetails();

            switch (identifierType) {

                // =========================================
                // FORMAT 1: IBAN
                // =========================================

                case "IBAN":

                    String ibanRegex = "^PK\\d{2}[A-Z]{4}\\d{16}$";

                    if (!accountNumber.matches(ibanRegex)) {
                        return new ApiResponse(
                                null,
                                "Invalid IBAN Format. Expected PKXXBBBBXXXXXXXXXXXXXXXX",
                                false
                        );
                    }

                    Map<String, String> ibanQueryMap =
                            accountQuery.GetAccountDetailsByIBAN();

                    String ibanQuery = ibanQueryMap.get("queryString");

                    if (ibanQuery == null || ibanQuery.trim().isEmpty()) {
                        loggerObj.error("IBAN account query is missing");

                        return new ApiResponse(
                                null,
                                "Internal Server Error",
                                false
                        );
                    }

                    try (Connection con = dataSource.getConnection();
                         PreparedStatement ps = con.prepareStatement(ibanQuery)) {

                        ps.setString(1, accountNumber);
                        ps.setString(2, currencyCode);

                        loggerObj.info("Executing IBAN Account Details Query");

                        try (ResultSet rs = ps.executeQuery()) {

                            if (rs.next()) {

                                account.setAccountNumber(accountNumber);

                                account.setAccountTitle(
                                        rs.getString("ACCOUNT_TITLE")
                                );

                                return new ApiResponse(
                                        account,
                                        "Account Details Fetched Successfully",
                                        true
                                );
                            }
                        }
                    }

                    break;

                // =========================================
                // FORMAT 2: EXISTING ACCOUNT NUMBER
                // =========================================

                case "ACCOUNT_NUMBER":

                    String accountRegex =
                            "^\\d{4}-\\d{4}-\\d{6}-\\d{2}-\\d$";

                    if (!accountNumber.matches(accountRegex)) {
                        return new ApiResponse(
                                null,
                                "Invalid Account Number Format. Expected XXXX-XXXX-XXXXXX-XX-X",
                                false
                        );
                    }

                    // Split account number
                    String[] parts = accountNumber.split("-");

                    String accountBranchCode = parts[0];
                    String accountTypeId = parts[1];
                    String customerNo = parts[2];
                    String runNo = parts[3];
                    String checkDigit = parts[4];

                    // Validate account branch code
                    if (!accountBranchCode.equals(branchCode)) {
                        return new ApiResponse(
                                null,
                                "Branch Code does not match Account Number",
                                false
                        );
                    }

                    Map<String, String> accountQueryMap =
                            accountQuery.GetAccountDetails();

                    String accountQuerySql =
                            accountQueryMap.get("queryString");

                    if (accountQuerySql == null ||
                            accountQuerySql.trim().isEmpty()) {

                        loggerObj.error("Account details query is missing");

                        return new ApiResponse(
                                null,
                                "Internal Server Error",
                                false
                        );
                    }

                    try (Connection con = dataSource.getConnection();
                         PreparedStatement ps = con.prepareStatement(accountQuerySql)) {

                        ps.setString(1, accountBranchCode);
                        ps.setString(2, accountTypeId);
                        ps.setString(3, customerNo);
                        ps.setString(4, runNo);
                        ps.setString(5, checkDigit);
                        ps.setString(6, currencyCode);

                        loggerObj.info("Executing Account Details Query");

                        try (ResultSet rs = ps.executeQuery()) {

                            if (rs.next()) {

                                account.setAccountNumber(accountNumber);

                                account.setAccountTitle(
                                        rs.getString("ACCOUNT_TITLE")
                                );

                                return new ApiResponse(
                                        account,
                                        "Account Details Fetched Successfully",
                                        true
                                );
                            }
                        }
                    }

                    break;

                // =========================================
                // INVALID IDENTIFIER TYPE
                // =========================================

                default:

                    return new ApiResponse(
                            null,
                            "Invalid Account Identifier Type. Allowed values: IBAN, ACCOUNT_NUMBER",
                            false
                    );
            }

            // 8. Account not found
            return new ApiResponse(
                    null,
                    "Account Not Found",
                    false
            );

        } catch (Exception ex) {

            loggerObj.error("Error fetching account details", ex);

            return new ApiResponse(
                    null,
                    "Internal Server Error",
                    false
            );
        }
    }
}
