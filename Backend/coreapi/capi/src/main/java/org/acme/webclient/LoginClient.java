package org.acme.webclient;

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
import org.acme.dto.logoutRequestDTO;
import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;

import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.validation.Valid;



@RegisterRestClient(configKey = "interbranch-fcy-paycash-login")
@Path("/main")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public interface LoginClient 
{

    @POST
    @Path("/login")
    ApiResponse fetchLoginResponse(@Valid loginRequestDTO loginRequestDTO);

    @POST
    @Path("/batchopen")
    Response fetchBatchOpenResponse(@Valid BatchRequestDTO batchRequestDTO);

    @POST
    @Path("/batchclose")
    Response fetchBatchCloseResponse(@Valid BatchRequestDTO batchRequestDTO);

    @POST
    @Path("/getaccount")
    Response fetchGetAccountResponse(@Valid AccountDetailRequestDTO accountDetailRequestDTO);
    
    @POST
    @Path("/validatecheque")
    Response fetchChequeValidationResponse(@Valid ChequeValidationReqeustDTO chequeValidationReqeustDTO);
    
    @POST
    @Path("/getaccountdetails")
    Response fetchAccountDetailsnResponse(@Valid AccountRequestDTO accountRequestDTO);
    
    @POST
    @Path("/getcustomersignature")
    Response fetchCustomerSignaturenResponse(@Valid SignatureRequestDTO SignatureRequestDTO);

    @POST
    @Path("/getallcurrencies")
    Response fetchCurrencyResponse(@Valid CurrencyRequestDTO currencyRequestDTO);

    @POST
    @Path("/getallbranches")
    Response fetchBranchesResponse(@Valid BranchRequestDTO branchRequestDTO);

    @POST
    @Path("/logout")
    Response LogoutResponse(@Valid logoutRequestDTO logoutRequestDTO);

    @POST
    @Path("/getlocalequivalent")
    Response LocalEquivalentResponse(@Valid LocalEquivalentrequestDTO LocalEquivalentrequestDTO);

}