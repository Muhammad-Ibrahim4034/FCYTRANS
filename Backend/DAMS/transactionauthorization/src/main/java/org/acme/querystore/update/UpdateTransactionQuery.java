
package org.acme.querystore.update;

import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class UpdateTransactionQuery {

    // Query 1: Matching branch code
    public final String updateMatchingBranch = """
            UPDATE TRANSACTIONS
            SET TRAN_NO = TRAN_NO_SEQUENCE.NEXTVAL,
                STATUS_CODE = 'A40',
                AUTH_ID = ?,
                AUTH_DATE = SYSDATE
            WHERE FTR_ID = ?
              AND BRANCH_CODE = ?
              AND (TRAN_NO = '-' OR TRAN_NO IS NULL)
            """;

    // Query 2: Different branch code
    public final String updateDifferentBranch = """
            UPDATE TRANSACTIONS
            SET TRAN_NO = Tran_No_Sequence_1.NEXTVAL,
                STATUS_CODE = 'A40',
                AUTH_ID = ?,
                AUTH_DATE = SYSDATE
            WHERE FTR_ID = ?
              AND BRANCH_CODE <> ?
              AND (TRAN_NO = '-' OR TRAN_NO IS NULL)
            """;
}
