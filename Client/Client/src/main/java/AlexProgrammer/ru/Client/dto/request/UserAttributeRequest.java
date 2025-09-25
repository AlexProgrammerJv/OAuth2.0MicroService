package AlexProgrammer.ru.Client.dto.request;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class UserAttributeRequest {
    private String username;
    private String email;
    private String role;
}
