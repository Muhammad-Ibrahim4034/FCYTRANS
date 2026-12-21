package org.acme;

import org.acme.dto.ApiResponse;
import org.acme.dto.TransactionPostingRequestDTO;
import org.acme.dto.TransactionPostingResponseDTO;
import org.acme.services.TransactionPostingService;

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
    TransactionPostingService transactionPostingService;


    @POST 
    @Path("/posttransaction")
    @Produces(MediaType.APPLICATION_JSON)
    @Consumes (MediaType.APPLICATION_JSON)
    public Response posttransaction(TransactionPostingRequestDTO transactionPostingRequestDTO)
    {
        try 
        {
            TransactionPostingResponseDTO tran = transactionPostingService.postTransaction(transactionPostingRequestDTO);
            if (!"Transaction Successfull".equals(tran.getMessage())) 
            {
                return Response.status(Response.Status.OK)
                .entity(new ApiResponse(null, tran.getMessage(), false))
                .build();
            }
            else
            {
                return Response.ok(new ApiResponse(tran.getMessage(), tran.getMessage(), true)).build();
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


    
}
