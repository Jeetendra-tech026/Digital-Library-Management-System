package com.digital.library.exception;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ErrorResponse {

    private LocalDateTime timestamp; //When the error occurred
    private int status;   //HTTP status code
    private String error;  //HTTP error description
    private String message;  //Actual error message
    private String path;  //API endpoint that caused the error


}
