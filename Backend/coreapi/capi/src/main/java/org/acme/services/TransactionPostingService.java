package org.acme.services;

import org.acme.dto.ApiResponse;
import org.acme.dto.BatchRequestDTO;
import org.acme.dto.TransactionExceptionReqeustDTO;
import org.acme.dto.TransactionPostingRequestDTO;
import org.acme.dto.TransactionVoucherRequestDTO;
import org.acme.webclient.TransactionPostingClient;
import org.eclipse.microprofile.rest.client.inject.RestClient;

import com.fasterxml.jackson.databind.ObjectMapper;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.core.Response;

@RequestScoped 
public class TransactionPostingService 
{
    @Inject 
    @RestClient 
    TransactionPostingClient transactionPostingClient;

    public Response PostTransaction(TransactionPostingRequestDTO transactionPostingRequestDTO) 
    {
        try (Response downstreamResponse = transactionPostingClient.PostTransactionResponse(transactionPostingRequestDTO)) 
        {

            String responseBody = downstreamResponse.readEntity(String.class);

            ObjectMapper objectMapper = new ObjectMapper();

            ApiResponse apiResponse = objectMapper.readValue(responseBody,ApiResponse.class);

            return Response.status(downstreamResponse.getStatus())
                    .entity(apiResponse)
                    .build();

        } 
        catch (Exception e) 
        {
            throw new RuntimeException("Failed to process post transaction response", e);
        }
    }

    public Response TransactionVoucher(TransactionVoucherRequestDTO transactionVoucherRequestDTO) 
    {
        try (Response downstreamResponse = transactionPostingClient.TransactionVoucherResponse(transactionVoucherRequestDTO)) 
        {

            String responseBody = downstreamResponse.readEntity(String.class);

            ObjectMapper objectMapper = new ObjectMapper();

            ApiResponse apiResponse = objectMapper.readValue(responseBody,ApiResponse.class);

            return Response.status(downstreamResponse.getStatus())
                    .entity(apiResponse)
                    .build();

        } 
        catch (Exception e) 
        {
            throw new RuntimeException("Failed to process transaction voucher response", e);
        }
    }

    public Response TransactionException(TransactionExceptionReqeustDTO transactionExceptionReqeustDTO) 
    {
        try (Response downstreamResponse = transactionPostingClient.TransactionExceptionResponse(transactionExceptionReqeustDTO)) 
        {

            String responseBody = downstreamResponse.readEntity(String.class);

            ObjectMapper objectMapper = new ObjectMapper();

            ApiResponse apiResponse = objectMapper.readValue(responseBody,ApiResponse.class);

            return Response.status(downstreamResponse.getStatus())
                    .entity(apiResponse)
                    .build();

        } 
        catch (Exception e) 
        {
            throw new RuntimeException("Failed to process transaction exception response", e);
        }
    }
}
