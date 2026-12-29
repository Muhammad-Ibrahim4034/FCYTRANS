package org.acme;

import org.acme.dto.ApiResponse;
import org.acme.dto.TransactionExceptionReqeustDTO;
import org.acme.dto.TransactionExceptionResponseDTO;
import org.acme.dto.TransactionPostingRequestDTO;
import org.acme.dto.TransactionPostingResponseDTO;
import org.acme.dto.TransactionVoucherRequestDTO;
import org.acme.dto.TransactionVoucherResponseDTO;
import org.acme.services.TransactionExceptionService;
import org.acme.services.TransactionPostingService;
import org.acme.services.TransactionVoucherService;
import org.eclipse.microprofile.jwt.JsonWebToken;

import io.quarkus.security.Authenticated;
import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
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
    TransactionPostingService transactionPostingService;

    @Inject 
    TransactionVoucherService transactionVoucherService;

    @Inject 
    TransactionExceptionService transactionExceptionService;

    @Inject
    JsonWebToken jwt;

    @POST 
    @Path("/posttransaction")
    @Produces(MediaType.APPLICATION_JSON)
    @Consumes (MediaType.APPLICATION_JSON)
    //@Authenticated 
    public Response posttransaction(TransactionPostingRequestDTO transactionPostingRequestDTO)
    {
        try 
        {
            // String tokenUserID = jwt.getSubject();
            // String tokenBranchID = jwt.getClaim("branchID");
            // if(!tokenBranchID.equals(transactionPostingRequestDTO.getBranchCD()) || !tokenUserID.equals(transactionPostingRequestDTO.getUserID()))
            // {
            //     return Response.status(Response.Status.UNAUTHORIZED)
            //     .entity(new ApiResponse(null, "User Unauthorized", false))
            //     .build();
            // }

            TransactionPostingResponseDTO tran = transactionPostingService.postTransaction(transactionPostingRequestDTO);
            if (!"Transaction Successfull".equals(tran.getMessage())) 
            {
                return Response.status(Response.Status.OK)
                .entity(new ApiResponse(null, tran.getMessage(), false))
                .build();
            }
            else
            {
                return Response.ok(new ApiResponse(tran, tran.getMessage(), true)).build();
            }
        } 
        catch (Exception e) 
        {
            System.err.println("Error during Posting Transaction");
            return Response.status(Response.Status.OK)
            .entity(new ApiResponse(null, e.getMessage(), false))
            .build();        
        }
    }

    @POST 
    @Path("/getvoucher")
    @Produces(MediaType.APPLICATION_JSON)
    @Consumes (MediaType.APPLICATION_JSON)
    //@Authenticated 
    public Response getvoucher(TransactionVoucherRequestDTO transactionVoucherRequestDTO)
    {
        try 
        {
            // String tokenUserID = jwt.getSubject();
            // String tokenBranchID = jwt.getClaim("branchID");
            // if(!tokenBranchID.equals(transactionVoucherRequestDTO.getBranchID()) || !tokenUserID.equals(transactionVoucherRequestDTO.getPosterID()))
            // {
            //     return Response.status(Response.Status.UNAUTHORIZED)
            //     .entity(new ApiResponse(null, "User Unauthorized", false))
            //     .build();
            // }

            TransactionVoucherResponseDTO tran = transactionVoucherService.GenerateTransactionVoucher(transactionVoucherRequestDTO);
            if (tran == null) 
            {
                return Response.status(Response.Status.OK)
                .entity(new ApiResponse(null,"Error getting transaction voucher", false))
                .build();
            }
            else
            {
                return Response.ok(new ApiResponse(tran, "voucher got success", true)).build();
            }
        } 
        catch (Exception e) 
        {
            System.err.println("Error during getting Transaction");
            return Response.status(Response.Status.OK)
            .entity(new ApiResponse(null, e.getMessage(), false))
            .build();        
        }
    }


    @POST 
    @Path("/getexception")
    @Produces(MediaType.APPLICATION_JSON)
    @Consumes (MediaType.APPLICATION_JSON)
    //@Authenticated 
    public Response getexception(TransactionExceptionReqeustDTO transactionExceptionReqeustDTO)
    {
        try 
        {
            // String tokenUserID = jwt.getSubject();
            // String tokenBranchID = jwt.getClaim("branchID");
            // if(!tokenBranchID.equals(transactionExceptionReqeustDTO.getBranchCD()) || !tokenUserID.equals(transactionExceptionReqeustDTO.getUserID()))
            // {
            //     return Response.status(Response.Status.UNAUTHORIZED)
            //     .entity(new ApiResponse(null, "User Unauthorized", false))
            //     .build();
            // }

            TransactionExceptionResponseDTO tran = transactionExceptionService.getTransactionException(transactionExceptionReqeustDTO);
            if (!"Transaction Successfull".equals(tran.getMessage())) 
            {
                return Response.status(Response.Status.OK)
                .entity(new ApiResponse(null, tran.getMessage(), false))
                .build();
            }
            else
            {
                return Response.ok(new ApiResponse(tran, tran.getMessage(), true)).build();
            }
        } 
        catch (Exception e) 
        {
            System.err.println("Error during Exception Transaction");
            return Response.status(Response.Status.OK)
            .entity(new ApiResponse(null, e.getMessage(), false))
            .build();        
        }
    }

   
}
