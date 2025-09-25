package AlexProgrammer.ru.Client.dto.request;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.Set;

@Data
@AllArgsConstructor
public class SignUpRequest {

    private String username;
    private String email;
    private String password;
    private Set<String> role;
}
