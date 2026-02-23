package com.project.antifraud.dto;
import java.time.LocalDateTime;
public class ApiError{
    private String message;
    private String details;
    private LocalDateTime timestamp;
    public ApiError(){

    }
    public ApiError(String message, String details){
        this.message = message;
        this.timestamp=LocalDateTime.now();
        this.details = details;
    }
    public String getMessage(){
         return message;
    }
    public void setMessage(String message){
        this.message = message;
    }
    public String getDetails(){
         return details;
    }
    public void setDetails(String details){
        this.details = details;
    }
    public LocalDateTime getTimestamp(){
         return timestamp;
    }
    public void setTimestamp(LocalDateTime timestamp){
        this.timestamp = timestamp;
    }

   
}