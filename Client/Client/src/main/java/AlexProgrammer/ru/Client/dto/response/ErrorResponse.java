package AlexProgrammer.ru.Client.dto.response;

import lombok.Data;

@Data
public class ErrorResponse {

    private final String error;
    private final String message;

    public ErrorResponse(String message) {
        this.error = "authentication_error";
        this.message = message;
    }
}
