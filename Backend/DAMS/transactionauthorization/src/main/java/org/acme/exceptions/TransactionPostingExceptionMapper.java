package org.acme.exceptions;


import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

@Provider
public class TransactionPostingExceptionMapper
        implements ExceptionMapper<TransactionPostingException> {

    @Override
    public Response toResponse(TransactionPostingException e) {

        return Response.status(Response.Status.BAD_REQUEST)
                .entity(e.getMessage())
                .build();
    }
}