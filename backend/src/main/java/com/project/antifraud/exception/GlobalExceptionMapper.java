package com.project.antifraud.exception;
import java.util.ArrayList;
import java.util.List;

import javax.validation.ConstraintViolation;
import javax.validation.ConstraintViolationException;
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
        Throwable resolved = e;
        if (resolved instanceof ConstraintViolationException) {
            return badRequest("Validation failed", violationDetails((ConstraintViolationException)resolved));  }

//app excetpions
        if (resolved instanceof ResourceNotFoundException){
            return error(Response.Status.NOT_FOUND,"Not found",resolved.getMessage());
        }
        
        
      
 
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
   List <String> error= new ArrayList<>();
   for (ConstraintViolation<?> viol : e.getConstraintViolations()){
    error.add(formatViolation(viol));
   }
   return String.join(";",error);
}
private String formatViolation(ConstraintViolation<?> v){
    return v.getPropertyPath() + " " + v.getMessage();
}
private String safeMessage(Throwable e){
    return (e.getMessage() == null || e.getMessage().isBlank())?"Request failed": e.getMessage();
}

}

