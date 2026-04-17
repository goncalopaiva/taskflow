package com.app.taskflow.dto.request;

public record RegisterRequest(

        String name,
        String email,
        String password

) {}