
package org.acme.services;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Map;
import java.util.LinkedHashMap;

import javax.sql.DataSource;

import org.acme.QueryStore.AccountQuery;
import org.acme.QueryStore.BranchQuery;
import org.acme.dto.AccountDetails;
import org.acme.dto.AccountRequestDTO;
import org.acme.dto.ApiResponse;
import org.acme.utils.RequestUtils;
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

            // =========================================
            // 1. VALIDATE REQUEST
            // =========================================

            if (RequestUtils.isNull(request)) {

                return new ApiResponse(
                        null,
                        "Invalid Request",
                        false
                );
            }


            // =========================================
            // 2. VALIDATE REQUIRED PARAMETERS
            // =========================================

            Map<String, String> requiredFields =
                    new LinkedHashMap<>();

            requiredFields.put(
                    "Branch Code",
                    request.getBranchCode()
            );

            requiredFields.put(
                    "Currency Code",
                    request.getCurrencyCode()
            );

            requiredFields.put(
                    "Account Number",
                    request.getAccountNumber()
            );

            requiredFields.put(
                    "Account Identifier Type",
                    request.getAccountIdentifierType()
            );

            String validationError =
                    RequestUtils.getMissingField(requiredFields);

            if (validationError != null) {

                return new ApiResponse(
                        null,
                        validationError,
                        false
                );
            }


            // =========================================
            // 3. NORMALIZE PARAMETERS
            // =========================================

            String branchCode =
                    RequestUtils.trim(request.getBranchCode());

            String currencyCode =
                    RequestUtils.normalizeUpperCase(
                            request.getCurrencyCode()
                    );

            String accountNumber =
                    RequestUtils.normalizeUpperCase(
                            request.getAccountNumber()
                    );

            String identifierType =
                    RequestUtils.normalizeUpperCase(
                            request.getAccountIdentifierType()
                    );


            // =========================================
            // 4. VALIDATE BRANCH AUTHORIZATION
            // =========================================

            Map<String, String> branchQueryMap =
                    branchQuery.GetBranchAuthorization();

            String branchSql =
                    branchQueryMap.get("queryString");

            if (RequestUtils.isEmpty(branchSql)) {

                loggerObj.error(
                        "Branch authorization query is missing"
                );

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


            // =========================================
            // 5. FETCH ACCOUNT DETAILS
            // =========================================

            AccountDetails account = new AccountDetails();

            switch (identifierType) {


                // =========================================
                // FORMAT 1: IBAN
                // =========================================

                case "IBAN":

                    // Validate IBAN format
                    if (!RequestUtils.isValidIBAN(accountNumber)) {

                        return new ApiResponse(
                                null,
                                "Invalid IBAN Format. Expected PKXXBBBBXXXXXXXXXXXXXXXX",
                                false
                        );
                    }

                    // Get IBAN query
                    Map<String, String> ibanQueryMap =
                            accountQuery.GetAccountDetailsByIBAN();

                    String ibanQuery =
                            ibanQueryMap.get("queryString");

                    if (RequestUtils.isEmpty(ibanQuery)) {

                        loggerObj.error(
                                "IBAN account query is missing"
                        );

                        return new ApiResponse(
                                null,
                                "Internal Server Error",
                                false
                        );
                    }


                    // Execute IBAN query
                    try (Connection con = dataSource.getConnection();
                         PreparedStatement ps =
                                 con.prepareStatement(ibanQuery)) {

                        ps.setString(1, accountNumber);
                        ps.setString(2, currencyCode);

                        loggerObj.info(
                                "Executing IBAN Account Details Query"
                        );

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

                    // Validate account number format
                    if (!RequestUtils.isValidAccountNumber(
                            accountNumber)) {

                        return new ApiResponse(
                                null,
                                "Invalid Account Number Format. Expected XXXX-XXXX-XXXXXX-XX-X",
                                false
                        );
                    }


                    // Split account number
                    Map<String, String> accountParts =
                            RequestUtils.getAccountNumberParts(
                                    accountNumber
                            );

                    String accountBranchCode =
                            accountParts.get("branchCode");

                    String accountTypeId =
                            accountParts.get("accountTypeId");

                    String customerNo =
                            accountParts.get("customerNo");

                    String runNo =
                            accountParts.get("runNo");

                    String checkDigit =
                            accountParts.get("checkDigit");


                    // Validate branch code
                    if (!accountBranchCode.equals(branchCode)) {

                        return new ApiResponse(
                                null,
                                "Branch Code does not match Account Number",
                                false
                        );
                    }


                    // Get account details query
                    Map<String, String> accountQueryMap =
                            accountQuery.GetAccountDetails();

                    String accountQuerySql =
                            accountQueryMap.get("queryString");

                    if (RequestUtils.isEmpty(accountQuerySql)) {

                        loggerObj.error(
                                "Account details query is missing"
                        );

                        return new ApiResponse(
                                null,
                                "Internal Server Error",
                                false
                        );
                    }


                    // Execute account query
                    try (Connection con = dataSource.getConnection();
                         PreparedStatement ps =
                                 con.prepareStatement(accountQuerySql)) {

                        ps.setString(1, accountBranchCode);
                        ps.setString(2, accountTypeId);
                        ps.setString(3, customerNo);
                        ps.setString(4, runNo);
                        ps.setString(5, checkDigit);
                        ps.setString(6, currencyCode);

                        loggerObj.info(
                                "Executing Account Details Query"
                        );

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


            // =========================================
            // 6. ACCOUNT NOT FOUND
            // =========================================

            return new ApiResponse(
                    null,
                    "Account Not Found",
                    false
            );


        } catch (Exception ex) {

            loggerObj.error(
                    "Error fetching account details",
                    ex
            );

            return new ApiResponse(
                    null,
                    "Internal Server Error",
                    false
            );
        }
    }
}
