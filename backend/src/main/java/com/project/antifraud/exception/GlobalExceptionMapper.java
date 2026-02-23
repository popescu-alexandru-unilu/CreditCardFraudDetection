package com.project.antifraud.exception;
import java.util.stream.Collectors;

import javax.validation.ConstraintViolation;
import javax.validation.ConstraintViolationException;
import javax.ws.rs.BadRequestException;
import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.Response;
import javax.ws.rs.ext.ExceptionMapper;
import javax.ws.rs.ext.Provider;

import com.project.antifraud.dto.ApiError;

@Provider
public class  GlobalExceptionMapper implements ExceptionMapper<Throwable>{
    @Override
    public Response toResponse(Throwable e){
        //bean validation errors from  annotations
        if (e instanceof ConstraintViolationException) {
            return badRequest("Validation failed", violationDetails((ConstraintViolationException)e));  }

//app excetpions
        if (e instanceof ResourceNotFoundException){
            return error(Response.Status.NOT_FOUND,"Not found",e.getMessage());
        }
        if (e instanceof ConflictException){
            return error(Response.Status.CONFLICT,"Conflict",e.getMessage());
        }
        if (e instanceof BadRequestException){
            return badRequest("Bad request",e.getMessage());
        }
 // jax-rs exceptioon that has already a status
        if (e instanceof WebApplicationException ){
            WebApplicationException web=(WebApplicationException)e;
            int status = web.getResponse().getStatus();
            return error(Response.Status.fromStatusCode(status),"Request failed", safeMessage(web));

        }    
        return error(Response.Status.INTERNAL_SERVER_ERROR,
        "Unexpected server erorr",
        safeMessage(e));   
        
}
private Response badRequest(String title, String details){
    return error( Response.Status.BAD_REQUEST,title,details);
}
private Response error(Response.Status status, String title,String details){
    return  Response.status(status)
    .entity(new ApiError(title,details))
    .build();
}
private String violationDetails(ConstraintViolationException e){
    return e.getConstraintViolations().stream()
    .map(this::formatViolation)
    .collect(Collectors.joining(";"));
}
private String formatViolation(ConstraintViolation<?> v){
    return v.getPropertyPath()+" "+v.getMessage();
}
private String safeMessage(Throwable e){
    return (e.getMessage() == null || e.getMessage().isBlank())?"Request failed":e.getMessage();
}
}

