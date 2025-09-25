package ru.AlexProgrammer.ResourceServer.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class AttributeResponse {
    private String username;
    private String email;
    private String role;
}
