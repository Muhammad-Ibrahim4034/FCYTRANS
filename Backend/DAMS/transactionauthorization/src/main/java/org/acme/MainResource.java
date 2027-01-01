package org.acme;

import java.util.List;

import org.acme.dto.ApiResponse;
import org.acme.dto.GetAuthExceptionRequestDTO;
import org.acme.dto.GetAuthExceptionResponseDTO;
import org.acme.dto.GetPostersRequestDTO;
import org.acme.dto.GetUserTransactionsRequestDTO;
import org.acme.dto.GetUserTransactionsResponseDTO;
import org.acme.dto.LoginRequestDto;
import org.acme.dto.Namedto;
import org.acme.dto.ReportRequestDTO;
import org.acme.dto.ReportResponseDTO;
import org.acme.dto.UpdateTransactionRequestDTO;
import org.acme.dto.UpdateTransactionResponseDTO;
import org.acme.exceptions.TransactionPostingException;
import org.acme.dto.GetPostersResponseDTO;
import org.acme.dto.GetTransactionInfoRequestDTO;
import org.acme.dto.GetTransactionInfoResponseDTO;
import org.acme.services.GetAuthExceptionsService;
import org.acme.services.GetPostersService;
import org.acme.services.GetTransactionInfoService;
import org.acme.services.GetUserTransactionsService;
import org.acme.services.ReportService;
import org.acme.services.UpdateTransactionService;

import io.quarkus.security.Authenticated;
import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/main")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class MainResource {

    @Inject 
    GetUserTransactionsService getUserTransactionsService;

    @Inject
    GetPostersService getposters;

    @Inject
    GetAuthExceptionsService getAuthExceptionsService;

    @Inject 
    UpdateTransactionService updateTransactionService;

    @Inject
    GetTransactionInfoService getTransactionInfoService;

    @Inject
    ReportService reportService;

    @POST 
    @Path("/gettransactions")
    @Produces(MediaType.APPLICATION_JSON)
    @Consumes (MediaType.APPLICATION_JSON)
    //@Authenticated 
    public Response gettransactions(GetUserTransactionsRequestDTO getUserTransactionsRequestDTO)
    {
        try 
        {
            
            GetUserTransactionsResponseDTO tran = getUserTransactionsService.getUserTransactions(getUserTransactionsRequestDTO);
            if (tran == null) 
            {
                return Response.status(Response.Status.OK)
                .entity(new ApiResponse(null,"Error getting transaction ref no", false))
                .build();
            }
            else
            {
                return Response.ok(new ApiResponse(tran, "ref no got success", true)).build();
            }
        } 
        catch (Exception e) 
        {
            System.err.println("Error during getting Transaction ref no");
            return Response.status(Response.Status.OK)
            .entity(new ApiResponse(null, e.getMessage(), false))
            .build();        
        }
    }

    @POST 
    @Path("/getposters")
    @Produces(MediaType.APPLICATION_JSON)
    @Consumes (MediaType.APPLICATION_JSON)
    @Authenticated 
    public Response getposters(GetPostersRequestDTO getposterrequestdto)
    {

        try 
        {
            
            GetPostersResponseDTO user = getposters.getPosterList(getposterrequestdto);
            
            if (user.getUsers() == null) 
            {
                return Response.status(Response.Status.CONFLICT)
                .entity(new ApiResponse(null,user.getMessage(), false))
                .build();
            }
            else
            {
                return Response.ok(new ApiResponse(user, user.getMessage(), true)).build();
            }
        } 
        catch (Exception e) 
        {
            System.err.println("Error during getting Transaction ref no");
            return Response.status(Response.Status.OK)
            .entity(new ApiResponse(null, e.getMessage(), false))
            .build();        
        }
    }

    @POST 
    @Path("/getauhtexception")
    @Produces(MediaType.APPLICATION_JSON)
    @Consumes (MediaType.APPLICATION_JSON)
    //@Authenticated 
    public Response getauhtexception(GetAuthExceptionRequestDTO getAuthExceptionRequestDTO)
    {
        try 
        {
            
            GetAuthExceptionResponseDTO exp = getAuthExceptionsService.getAuthException(getAuthExceptionRequestDTO);
            
            if (exp.getMessage().equals("failure to get exceptions")) 
            {
                return Response.status(Response.Status.CONFLICT)
                .entity(new ApiResponse(null,exp.getMessage(), false))
                .build();
            }
            else
            {
                return Response.ok(new ApiResponse(exp, exp.getMessage(), true)).build();
            }
        } 
        catch (Exception e) 
        {
            System.err.println("Error during getting Transaction ref no");
            return Response.status(Response.Status.OK)
            .entity(new ApiResponse(null, e.getMessage(), false))
            .build();        
        }
    }

    @POST
    @Path("/updatetransaction")
    @Produces(MediaType.APPLICATION_JSON)
    @Consumes(MediaType.APPLICATION_JSON)
    //@Authenticated
    public Response updateTransaction(UpdateTransactionRequestDTO request) {

        try {

            UpdateTransactionResponseDTO response =
                    updateTransactionService.updateTransaction(request);

            return Response.ok(
                    new ApiResponse(
                            response,
                            "Transaction updated successfully",
                            true
                    )
            ).build();

        } catch (Exception e) {

            // logger.error("Error during updating transaction", e);

            return Response.status(Response.Status.OK)
                    .entity(new ApiResponse(
                            null,
                            e.getMessage(),
                            false
                    ))
                    .build();
        }
    }

    @POST
    @Path("/gettransactioninfo")
    @Produces(MediaType.APPLICATION_JSON)
    @Consumes(MediaType.APPLICATION_JSON)
    //@Authenticated
    public Response getTransactionInfo(
            GetTransactionInfoRequestDTO request) {

        try {

            GetTransactionInfoResponseDTO response =
                    getTransactionInfoService.getTransactionInfo(request);

            return Response.ok(
                    new ApiResponse(
                            response,
                            "Transaction information fetched successfully",
                            true
                    )
            ).build();

        } catch (Exception e) {

            // logger.error("Error fetching transaction information", e);

            return Response.status(Response.Status.OK)
                    .entity(new ApiResponse(
                            null,
                            e.getMessage(),
                            false
                    ))
                    .build();
        }
    }

    @POST
    @Path("/report")
    @Consumes(MediaType.APPLICATION_JSON)
    public Response getReport(ReportRequestDTO request) 
    {

        try {

            byte[] file = reportService.getReport(request);

            String format = request.getFormat().trim().toUpperCase();

            String contentType;
            String fileName;

            if ("EXCEL".equals(format)) {

                contentType =
                        "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";

                fileName = "TransactionReport.xlsx";

            } else {

                contentType = "application/pdf";

                fileName = "TransactionReport.pdf";
            }

            return Response.ok(file)
                    .type(contentType)
                    .header(
                            "Content-Disposition",
                            "attachment; filename=\"" + fileName + "\"")
                    .header("Content-Length", file.length)
                    .build();

        } catch (TransactionPostingException e) {

            return Response.status(Response.Status.BAD_REQUEST)
                    .type(MediaType.APPLICATION_JSON)
                    .entity(new ApiResponse(
                            null,
                            e.getMessage(),
                            false))
                    .build();
        }
    }
}
