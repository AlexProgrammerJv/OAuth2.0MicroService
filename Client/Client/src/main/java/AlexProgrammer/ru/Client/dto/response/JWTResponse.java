package AlexProgrammer.ru.Client.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class JWTResponse {

    private String code;
    private String id;
}
