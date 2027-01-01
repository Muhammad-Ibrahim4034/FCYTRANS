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
import org.jboss.logging.Logger;

import com.fasterxml.jackson.databind.ObjectMapper;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;


@RequestScoped 
public class TransactionAuthService 
{
    @Inject 
    @RestClient 
    TransactionAuthClient transactionAuthClient;

    @Inject 
    Logger logger;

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

    public Response GetReport(ReportRequestDTO reportRequestDTO) {

    Response downstreamResponse = null;

    try {

        downstreamResponse = transactionAuthClient.GetReportResponse(reportRequestDTO);

        int status = downstreamResponse.getStatus();

        String contentType =
                downstreamResponse.getHeaderString("Content-Type");

        // SUCCESS: Return raw Excel/PDF bytes
        if (status >= 200 && status < 300) {

            byte[] fileBytes =
                    downstreamResponse.readEntity(byte[].class);

            String contentDisposition =
                    downstreamResponse.getHeaderString(
                            "Content-Disposition");

            Response.ResponseBuilder responseBuilder =
                    Response.status(status)
                            .entity(fileBytes)
                            .type(contentType != null
                                    ? contentType
                                    : "application/octet-stream");

            if (contentDisposition != null) {
                responseBuilder.header(
                        "Content-Disposition",
                        contentDisposition);
            }

            return responseBuilder.build();
        }

        // ERROR: Read JSON response
        String responseBody =
                downstreamResponse.readEntity(String.class);

        ObjectMapper objectMapper = new ObjectMapper();

        ApiResponse apiResponse;

        try {
            apiResponse = objectMapper.readValue(
                    responseBody,
                    ApiResponse.class);

        } catch (Exception jsonException) {

            logger.error(
                    "Unable to parse downstream report error: "
                            + responseBody,
                    jsonException);

            apiResponse = new ApiResponse(
                    null,
                    "Report service returned an invalid error response",
                    false);
        }

        return Response.status(status)
                .type(MediaType.APPLICATION_JSON)
                .entity(apiResponse)
                .build();

    } catch (Exception e) {

        logger.error("Failed to process get report response", e);

        return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                .type(MediaType.APPLICATION_JSON)
                .entity(new ApiResponse(
                        null,
                        "Failed to process report response",
                        false))
                .build();

    } finally {

        if (downstreamResponse != null) {
            downstreamResponse.close();
        }
    }
}
}
