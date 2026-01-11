package com.example.demo.dto;

import java.time.Instant;

public record ApiError(String message,int status,Instant timestamp) {

}
