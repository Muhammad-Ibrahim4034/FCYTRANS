
package org.acme.querystore.update;

import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class UpdateAccountQuery {

    // Update customer account balance
    public final String updateAccountBalance = """
            UPDATE ACCOUNT
            SET BALANCE = BALANCE + ?
            WHERE BRANCH_CODE = ?
              AND ACCOUNT_TYPE_ID = ?
              AND CUSTOMER_NO = ?
              AND RUN_NO = ?
              AND CHECK_DIGIT = ?
            """;
}
