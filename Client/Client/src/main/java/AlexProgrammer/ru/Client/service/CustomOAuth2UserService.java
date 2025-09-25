package AlexProgrammer.ru.Client.service;

import AlexProgrammer.ru.Client.model.CustomOAuth2User;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;

import java.util.Map;

@Slf4j
@Service
public class CustomOAuth2UserService extends DefaultOAuth2UserService {

    @Override
    public OAuth2User loadUser(OAuth2UserRequest userRequest) throws OAuth2AuthenticationException {
        String accessToken = userRequest.getAccessToken().getTokenValue();
        log.info("Получаем JWT-токен из запроса: {} ", accessToken);

        log.info("Запрашиваем данные пользователя");
        OAuth2User oauth2User = super.loadUser(userRequest);

        Map<String, Object> attributes = oauth2User.getAttributes();
        String username = (String) attributes.get("preferred_username");
        String email = (String) attributes.get("email");

        log.info("Возвращаем пользователя");
        return new CustomOAuth2User(oauth2User, accessToken);
    }
}
