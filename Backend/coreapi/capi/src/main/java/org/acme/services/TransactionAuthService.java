package org.acme.services;

import org.acme.dto.ApiResponse;
import org.acme.dto.GetAuthExceptionRequestDTO;
import org.acme.dto.GetPostersRequestDTO;
import org.acme.dto.GetTransactionInfoRequestDTO;
import org.acme.dto.GetUserTransactionsRequestDTO;
import org.acme.dto.ReportRequestDTO;
import org.acme.dto.TransactionPostingRequestDTO;
import org.acme.dto.UpdateTransactionRequestDTO;
import org.acme.webclient.TransactionAuthClient;
import org.eclipse.microprofile.rest.client.inject.RestClient;

import com.fasterxml.jackson.databind.ObjectMapper;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.core.Response;

@RequestScoped 
public class TransactionAuthService 
{
    @Inject 
    @RestClient 
    TransactionAuthClient transactionAuthClient;

    public Response GetTransaction(GetUserTransactionsRequestDTO getUserTransactionsRequestDTO) 
    {
        try (Response downstreamResponse = transactionAuthClient.GetTransactionResponse(getUserTransactionsRequestDTO)) 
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
            throw new RuntimeException("Failed to process get transaction response", e);
        }
    }

    public Response GetPoster(GetPostersRequestDTO getPostersRequestDTO) 
    {
        try (Response downstreamResponse = transactionAuthClient.GetPosterResponse(getPostersRequestDTO)) 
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
            throw new RuntimeException("Failed to process get poster response", e);
        }
    }

    public Response GetAuthException(GetAuthExceptionRequestDTO getAuthExceptionRequestDTO) 
    {
        try (Response downstreamResponse = transactionAuthClient.GetAuthExceptionResponse(getAuthExceptionRequestDTO)) 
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
            throw new RuntimeException("Failed to process get auth exception response", e);
        }
    }

    public Response updateTransaction(UpdateTransactionRequestDTO updateTransactionRequestDTO) 
    {
        try (Response downstreamResponse = transactionAuthClient.UpdateTransactionResponse(updateTransactionRequestDTO)) 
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
            throw new RuntimeException("Failed to process update transaction response", e);
        }
    }

    public Response GetTransactionInfo(GetTransactionInfoRequestDTO getTransactionInfoRequestDTO) 
    {
        try (Response downstreamResponse = transactionAuthClient.GetTransactionResponse(getTransactionInfoRequestDTO)) 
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
            throw new RuntimeException("Failed to process get transaction info response", e);
        }
    }

    public Response GetReport(ReportRequestDTO reportRequestDTO) 
    {
        try (Response downstreamResponse = transactionAuthClient.GetReportResponse(reportRequestDTO)) 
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
            throw new RuntimeException("Failed to process get report response", e);
        }
    }
}
