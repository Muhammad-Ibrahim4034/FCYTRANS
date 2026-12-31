package org.acme.querystore.select;



import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class SelectTransactionExceptionQuery {

    public final String getAuthExceptionsQuery = """
            SELECT E_ID, EXCEPTION_MESSAGE
            FROM TRANSACTION_EXCEPTION te
            WHERE TRANSACTION_REF_NO = ?
            """;
}