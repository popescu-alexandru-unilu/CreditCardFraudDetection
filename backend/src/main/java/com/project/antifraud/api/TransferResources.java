package com.project.antifraud.api;

import java.time.LocalDateTime;

import javax.ws.rs.Produces;
import javax.inject.Inject;
import javax.validation.Valid;
import javax.ws.rs.PathParam;
import javax.ws.rs.BadRequestException;
import javax.ws.rs.Consumes;
import javax.ws.rs.DefaultValue;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.MediaType;
import java.util.List;
import com.project.antifraud.dto.TransferRequest;
import com.project.antifraud.dto.TransferResponse;
import com.project.antifraud.dto.TransferStatusResponse;
import com.project.antifraud.entity.Assessment;
import com.project.antifraud.service.FraudDetectionService;

@Path("/transfer")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class TransferResources{
    @Inject
    private FraudDetectionService fraudDetectionService;
    @POST
    public Response submitTransfer(@Valid TransferRequest request){
        TransferResponse response =fraudDetectionService.submitTransfer(request);
        return Response.status(Response.Status.CREATED).entity(response).build();
    }
    @GET
    @Path("/{id}")
    public TransferResponse getById(@PathParam("id")Long id){
        return fraudDetectionService.getTransfer(id);
    }
     @GET
    @Path("/{id}/status")
    public TransferStatusResponse getStatus(@PathParam("id")Long id){
        return fraudDetectionService.getTransferStatus(id);
    }
    @GET
    public List<TransferResponse> searchTransfer(
        @QueryParam("approval")String decisionParam,
        @QueryParam("riskMinimum")Integer riskMin,
        @QueryParam("riskMaximum")Integer riskMax,
        @QueryParam("from")String from,
        @QueryParam("to")String to,
        @QueryParam("cardToken")String cardToken,
        @QueryParam("vendorId")String vendorId,
       @DefaultValue("0") @QueryParam("page")int page,
       @DefaultValue("20") @QueryParam("size")int size

    )
    {
       SearchParams params = parseSearchParam(decisionParam, from, to);

          return fraudDetectionService.search(
           params.approval,
            riskMin,
            riskMax,
            params.fromDate,
            params.toDate,
            cardToken,
            vendorId,
            page,
            size

          );
    }
    private Assessment parseAssessment(String input){
        if (input == null||input.isBlank()){
            return null;
        }
        try {
            return Assessment.valueOf(input.toUpperCase());
            
        } catch (IllegalArgumentException e) {
            throw new BadRequestException("Invalid value. Use APPROVE or REVIEW or BLOCK");
        }
    }
    private LocalDateTime parseDate(String input, String parameterName){
        if (input == null||input.isBlank()){
            return null;
        }
        try {
            return LocalDateTime.parse(input);
        } catch (Exception e) {
            throw new BadRequestException("Invalid  date-time for parameter" + parameterName);
        }
    }
    private SearchParams parseSearchParam(String decisionParam, String from,String to){
        Assessment approval= parseAssessment(decisionParam);
        LocalDateTime fromDate=parseDate(from,"from");
        LocalDateTime toDate = parseDate(to,"to");
        return new SearchParams(approval,fromDate, toDate);
    }
    private static final class SearchParams{
        final Assessment approval;
        final LocalDateTime fromDate;
        final LocalDateTime toDate;

        SearchParams(Assessment approval, LocalDateTime fromDate, LocalDateTime toDate){
            this.approval =approval;
            this.fromDate= fromDate;
            this.toDate = toDate;
        }
    }
    
}

