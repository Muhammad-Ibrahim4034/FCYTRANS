package org.acme.webclient;

import org.acme.dto.TransactionExceptionReqeustDTO;
import org.acme.dto.TransactionPostingRequestDTO;
import org.acme.dto.TransactionVoucherRequestDTO;
import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;

import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.validation.Valid;


@RegisterRestClient(configKey = "interbranch-fcy-paycash-post-transaction")
@Path("/main")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public interface TransactionPostingClient 
{
    @POST
    @Path("/posttransaction")
    Response PostTransactionResponse(@Valid TransactionPostingRequestDTO transactionPostingRequestDTO);

    @POST
    @Path("/getvoucher")
    Response TransactionVoucherResponse(@Valid TransactionVoucherRequestDTO transactionVoucherRequestDTO);

    @POST
    @Path("/getexception")
    Response TransactionExceptionResponse(@Valid TransactionExceptionReqeustDTO transactionExceptionReqeustDTO);

}
