package AlexProgrammer.ru.Client.dto.request;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class TokenExchangeRequest {
    private String code;
    private String id;
    private String redirectUri;
}
