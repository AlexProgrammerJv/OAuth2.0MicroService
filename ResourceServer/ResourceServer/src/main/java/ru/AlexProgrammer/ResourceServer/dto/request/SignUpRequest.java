package ru.AlexProgrammer.ResourceServer.dto.request;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.Set;

@Data
@AllArgsConstructor
public class SignUpRequest {
    private Long id;
    private String username;
    private String email;
    private Set<String> role;

}
