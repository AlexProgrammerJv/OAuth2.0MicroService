package ru.AlexProgrammer.Auth.dto.request;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class GetTokenRequest {

    private String code;
    private String id;
}
