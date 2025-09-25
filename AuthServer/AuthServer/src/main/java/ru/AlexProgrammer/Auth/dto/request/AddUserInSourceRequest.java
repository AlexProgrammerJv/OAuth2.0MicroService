package ru.AlexProgrammer.Auth.dto.request;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.Set;

@Data
@AllArgsConstructor
public class AddUserInSourceRequest {

    private Long id;
    private String username;
    private String email;
    private Set<String> role;

}
