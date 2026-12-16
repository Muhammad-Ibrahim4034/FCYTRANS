
package org.acme.services;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Map;

import javax.sql.DataSource;

import org.acme.QueryStore.AccountQuery;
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
    DataSource dataSource;

    public ApiResponse GetAccountDetails(AccountRequestDTO request) {

        try {

            // 1. Validate request
            if (request == null) {
                return new ApiResponse(null, "Invalid Request", false);
            }

            // 2. Validate branch code
            String branchCode = request.getBranchCode();

            if (branchCode == null || branchCode.trim().isEmpty()) {
                return new ApiResponse(null, "Invalid Branch Code", false);
            }

            branchCode = branchCode.trim();

            // 3. Validate currency code
            String currencyCode = request.getCurrencyCode();

            if (currencyCode == null || currencyCode.trim().isEmpty()) {
                return new ApiResponse(null, "Currency Code is required", false);
            }

            currencyCode = currencyCode.trim().toUpperCase();

            // 4. Validate account number
            String accountNumber = request.getAccountNumber();

            if (accountNumber == null || accountNumber.trim().isEmpty()) {
                return new ApiResponse(null, "Account Number is required", false);
            }

            accountNumber = accountNumber.trim();

            // 5. Validate account number format
            String regex = "^\\d{4}-\\d{4}-\\d{6}-\\d{2}-\\d$";

            if (!accountNumber.matches(regex)) {
                return new ApiResponse(
                        null,
                        "Invalid Account Number Format. Expected XXXX-XXXX-XXXXXX-XX-X",
                        false
                );
            }

            // 6. Split account number
            String[] parts = accountNumber.split("-");

            String accountBranchCode = parts[0];
            String accountTypeId = parts[1];
            String customerNo = parts[2];
            String runNo = parts[3];
            String checkDigit = parts[4];

            // 7. Validate branch code against account number
            if (!accountBranchCode.equals(branchCode)) {
                return new ApiResponse(
                        null,
                        "Branch Code does not match Account Number",
                        false
                );
            }

            // 8. Fetch SQL query
            Map<String, String> queryMapObj =
                    accountQuery.GetAccountDetails();

            String query = queryMapObj.get("queryString");

            // 9. Execute database query
            try (Connection con = dataSource.getConnection();
                 PreparedStatement ps = con.prepareStatement(query)) {

                ps.setString(1, accountBranchCode);
                ps.setString(2, accountTypeId);
                ps.setString(3, customerNo);
                ps.setString(4, runNo);
                ps.setString(5, checkDigit);
                ps.setString(6, currencyCode);

                loggerObj.info("Executing Account Details Query");

                try (ResultSet rs = ps.executeQuery()) {

                    if (rs.next()) {

                        AccountDetails account = new AccountDetails();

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

            // 10. Account not found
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
