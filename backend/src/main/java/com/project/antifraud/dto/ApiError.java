package com.project.antifraud.dto;
import java.time.LocalDateTime;


public class ApiError{
    private String message;
     private String details; private LocalDateTime timestamp;
     public ApiError(String message, String details,LocalDateTime timestamp){
        this.details=details;
        this.message=message;
        this.timestamp=timestamp;

     }
      public ApiError(String message, String details){
        this(message,details,LocalDateTime.now());
      }
     public String getDetails(){return details;}
     public String getMessage(){return message;}
     public LocalDateTime getTimestamp(){return timestamp;}

}
   
   

  

   
