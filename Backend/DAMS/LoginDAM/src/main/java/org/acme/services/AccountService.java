
package org.acme.services;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Map;

import javax.sql.DataSource;

import org.acme.QueryStore.AccountQuery;
import org.acme.dto.AccountDetails;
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

    public AccountDetails GetAccountDetails(
            String branchCode,
            String accountTypeId,
            String customerNo,
            String runNo,
            String checkDigit,
            String currencyCode) {

        AccountDetails account = null;

        try {

            // Get SQL query from AccountQuery
            Map<String, String> queryMapObj =
                    accountQuery.GetAccountDetails();

            String query = queryMapObj.get("queryString");

            // Establish database connection and execute SQL
            try (Connection con = dataSource.getConnection();
                 PreparedStatement ps = con.prepareStatement(query)) {

                // Bind query parameters
                ps.setString(1, branchCode);
                ps.setString(2, accountTypeId);
                ps.setString(3, customerNo);
                ps.setString(4, runNo);
                ps.setString(5, checkDigit);
                ps.setString(6, currencyCode);

                loggerObj.info("Executing Account Details Query");

                try (ResultSet rs = ps.executeQuery()) {

                    if (rs.next()) {

                        account = new AccountDetails();

                        account.setAccountNumber(
                                branchCode + "-"
                                + accountTypeId + "-"
                                + customerNo + "-"
                                + runNo + "-"
                                + checkDigit
                        );

                        account.setAccountTitle(
                                rs.getString("ACCOUNT_TITLE")
                        );
                    }
                }
            }

        } catch (Exception ex) {

            loggerObj.error("Error fetching account details", ex);
        }

        return account;
    }
}
