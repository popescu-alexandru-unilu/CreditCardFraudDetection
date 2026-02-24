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
        Throwable resolved = (e.getCause() != null) ? e.getCause() : e;
        if (resolved instanceof ConstraintViolationException) {
            return badRequest("Validation failed", violationDetails((ConstraintViolationException)resolved));  }

//app excetpions
        if (resolved instanceof ResourceNotFoundException){
            return error(Response.Status.NOT_FOUND,"Not found",resolved.getMessage());
        }
        if (resolved instanceof ConflictException){
            return error(Response.Status.CONFLICT,"Conflict",resolved.getMessage());
        }
        if (resolved instanceof BadRequestException){
            return badRequest("Bad request",resolved.getMessage());
        }
        if ( resolved instanceof  javax.ws.rs.NotFoundException)return error(Response.Status.NOT_FOUND, "Not found", safeMessage(resolved));
 // jax-rs exceptioon that has already a status
        if (resolved instanceof WebApplicationException ){
            WebApplicationException web=(WebApplicationException)resolved;
            int status = web.getResponse().getStatus();
            return error(Response.Status.fromStatusCode(status),"Request failed", safeMessage(web));

        }    
        return error(Response.Status.INTERNAL_SERVER_ERROR,
        "Unexpected server erorr",
        safeMessage(resolved));   
        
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
    return v.getPropertyPath() + " " + v.getMessage();
}
private String safeMessage(Throwable e){
    return (e.getMessage() == null || e.getMessage().isBlank())?"Request failed": e.getMessage();
}
private Throwable rootCause( Throwable e){
    Throwable curr = e;
    int g = 0;
    while (curr!=null && curr.getCause()!= null && curr.getCause()!= curr && g < 20){
        curr = curr.getCause();
        g++;
    }
    return curr == null ? e : curr;
}
}

