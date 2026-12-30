package org.acme.webclient;
import org.acme.dto.GetAuthExceptionRequestDTO;
import org.acme.dto.GetPostersRequestDTO;
import org.acme.dto.GetTransactionInfoRequestDTO;
import org.acme.dto.GetUserTransactionsRequestDTO;
import org.acme.dto.ReportRequestDTO;
import org.acme.dto.UpdateTransactionRequestDTO;
import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;

import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.validation.Valid;


@RegisterRestClient(configKey = "interbranch-fcy-paycash-auth-transaction")
@Path("/main")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public interface  TransactionAuthClient 
{
    @POST
    @Path("/gettransactions")
    Response GetTransactionResponse(@Valid GetUserTransactionsRequestDTO getUserTransactionsRequestDTO);

    @POST
    @Path("/getposters")
    Response GetPosterResponse(@Valid GetPostersRequestDTO getPostersRequestDTO);

    @POST
    @Path("/getauhtexception")
    Response GetAuthExceptionResponse(@Valid GetAuthExceptionRequestDTO getAuthExceptionRequestDTO);

    @POST
    @Path("/updatetransaction")
    Response UpdateTransactionResponse(@Valid UpdateTransactionRequestDTO updateTransactionRequestDTO);

    @POST
    @Path("/gettransactioninfo")
    Response GetTransactionResponse(@Valid GetTransactionInfoRequestDTO getTransactionInfoRequestDTO);

    @POST
    @Path("/report")
    Response GetReportResponse(@Valid ReportRequestDTO reportRequestDTO);

}
