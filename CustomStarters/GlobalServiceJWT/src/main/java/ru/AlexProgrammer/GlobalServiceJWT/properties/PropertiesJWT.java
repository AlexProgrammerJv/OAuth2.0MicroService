package ru.AlexProgrammer.GlobalServiceJWT.properties;

import lombok.Getter;
import lombok.NoArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Getter
@NoArgsConstructor
@ConfigurationProperties
public class PropertiesJWT {

    @Value("${jwt.secret}")
    private String secret;

    @Value("${jwt.lifeTimeMs}")
    private int lifeTimeMs;

}
