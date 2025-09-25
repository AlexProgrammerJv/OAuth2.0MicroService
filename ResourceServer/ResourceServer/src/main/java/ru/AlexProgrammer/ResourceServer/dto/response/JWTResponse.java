package ru.AlexProgrammer.ResourceServer.dto.response;

import lombok.Data;

@Data
public class JWTResponse {
    private String token;

    public JWTResponse(String token) {
        this.token = token;
    }
}
