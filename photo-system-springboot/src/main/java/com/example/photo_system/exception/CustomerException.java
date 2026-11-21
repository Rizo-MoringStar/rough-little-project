package com.example.photo_system.exception;
import lombok.NoArgsConstructor;

@NoArgsConstructor
public class CustomerException extends RuntimeException{
    private String code;
    private String message;
    
    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public CustomerException (String message) {
        this.message=message;
        this.code="500";
    }
    public CustomerException(String code,String message){
        this.code=code;
        this.message=message;
    }
}
