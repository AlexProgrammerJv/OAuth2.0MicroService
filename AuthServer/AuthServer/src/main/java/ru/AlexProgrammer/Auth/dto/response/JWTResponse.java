package ru.AlexProgrammer.Auth.dto.response;

import lombok.Data;

@Data
public class JWTResponse {
    private String code;

    public JWTResponse(String token) {
        this.code = token;
    }
}
