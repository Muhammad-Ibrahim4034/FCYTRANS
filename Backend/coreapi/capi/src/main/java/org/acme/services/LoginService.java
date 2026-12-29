package org.acme.services;

import org.acme.dto.AccountDetailRequestDTO;
import org.acme.dto.AccountRequestDTO;
import org.acme.dto.ApiResponse;
import org.acme.dto.BatchRequestDTO;
import org.acme.dto.BranchRequestDTO;
import org.acme.dto.ChequeValidationReqeustDTO;
import org.acme.dto.CurrencyRequestDTO;
import org.acme.dto.LocalEquivalentrequestDTO;
import org.acme.dto.SignatureRequestDTO;
import org.acme.dto.loginRequestDTO;
import org.acme.dto.loginResponseDTO;
import org.acme.dto.logoutRequestDTO;
import org.acme.webclient.LoginClient;
import org.eclipse.microprofile.rest.client.inject.RestClient;
import org.jboss.resteasy.reactive.RestResponse;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.enterprise.context.RequestScoped;
import jakarta.ws.rs.core.Response;
import jakarta.inject.Inject;

@RequestScoped
public class LoginService 
{

    @Inject
    @RestClient
    LoginClient loginClient;
    

    public ApiResponse login(loginRequestDTO loginRequestDTO, String token) 
    {
        ApiResponse response = loginClient.fetchLoginResponse(loginRequestDTO);
        ObjectMapper objectMapper = new ObjectMapper();
        loginResponseDTO loginResponseDTO = objectMapper.convertValue(response.getData(), loginResponseDTO.class);
        loginResponseDTO.setToken(token);
        return new ApiResponse(loginResponseDTO, loginResponseDTO.getMessage(), true);

    }

    public Response BatchOpen(BatchRequestDTO batchRequestDTO) 
    {
        try (Response downstreamResponse = loginClient.fetchBatchOpenResponse(batchRequestDTO)) 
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
            throw new RuntimeException("Failed to process batch response", e);
        }
    }


    public Response BatchClose(BatchRequestDTO batchRequestDTO) 
    {
        try (Response downstreamResponse = loginClient.fetchBatchCloseResponse(batchRequestDTO)) 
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
            throw new RuntimeException("Failed to process batch response", e);
        }
    }

    public Response GetAccount(AccountDetailRequestDTO accountDetailRequestDTO) 
    {
        try (Response downstreamResponse = loginClient.fetchGetAccountResponse(accountDetailRequestDTO)) 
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
            throw new RuntimeException("Failed to process get account response", e);
        }
    }


    public Response ValidateCheque(ChequeValidationReqeustDTO chequeValidationReqeustDTO) 
    {
        try (Response downstreamResponse = loginClient.fetchChequeValidationResponse(chequeValidationReqeustDTO)) 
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
            throw new RuntimeException("Failed to process get cheque validation response", e);
        }
    }

    public Response GetAccountDetails(AccountRequestDTO accountRequestDTO) 
    {
        try (Response downstreamResponse = loginClient.fetchAccountDetailsnResponse(accountRequestDTO)) 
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
            throw new RuntimeException("Failed to process get account details response", e);
        }
    }

    public Response GetSign(SignatureRequestDTO signatureRequestDTO) 
    {
        try (Response downstreamResponse = loginClient.fetchCustomerSignaturenResponse(signatureRequestDTO)) 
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
            throw new RuntimeException("Failed to process get sign response", e);
        }
    }


    public Response GetCurrency(CurrencyRequestDTO currencyRequestDTO) 
    {
        try (Response downstreamResponse = loginClient.fetchCurrencyResponse(currencyRequestDTO)) 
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
            throw new RuntimeException("Failed to process get currency response", e);
        }
    }

    public Response GetBranch(BranchRequestDTO branchRequestDTO) 
    {
        try (Response downstreamResponse = loginClient.fetchBranchesResponse(branchRequestDTO)) 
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
            throw new RuntimeException("Failed to process get branches response", e);
        }
    }

    public Response logout(logoutRequestDTO logoutRequestDTO) 
    {
        try (Response downstreamResponse = loginClient.LogoutResponse(logoutRequestDTO)) 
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
            throw new RuntimeException("Failed to process logout response", e);
        }
    }

    public Response getLocalEquivalent(LocalEquivalentrequestDTO localEquivalentrequestDTO) 
    {
        try (Response downstreamResponse = loginClient.LocalEquivalentResponse(localEquivalentrequestDTO)) 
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
            throw new RuntimeException("Failed to process local equivalent response", e);
        }
    }
}