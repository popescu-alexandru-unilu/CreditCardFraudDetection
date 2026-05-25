package com.project.antifraud.api;
import javax.inject.Inject;
import javax.validation.Valid;
import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;

import com.project.antifraud.dto.TransferRequest;
import com.project.antifraud.dto.TransferResponse;
import com.project.antifraud.dto.TransferStatusResponse;
import com.project.antifraud.service.FraudDetectionService;

@Path("/transactions")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class TransferResources{
    @Inject
    private FraudDetectionService fraudDetectionService;
    @POST
    @Path("/score")
    public Response submitTransfer(@Valid TransferRequest request){
        //all the fraud logic is handled in the service layer to be easier to track
        TransferResponse response =fraudDetectionService.submitTransfer(request);
        return Response.status(Response.Status.CREATED).entity(response).build();
    }
   
     @GET
    @Path("/{id}/status")
    public Response getStatus(@PathParam("id")Long id){
        // here we avoid recalculation of previously scoring result
         TransferStatusResponse status =fraudDetectionService.getTransferStatus(id);
        return Response.ok(status).build();
    }
  
    
}

