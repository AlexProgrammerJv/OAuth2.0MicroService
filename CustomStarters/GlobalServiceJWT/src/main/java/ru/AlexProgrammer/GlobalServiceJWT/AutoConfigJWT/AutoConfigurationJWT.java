package ru.AlexProgrammer.GlobalServiceJWT.AutoConfigJWT;

import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import ru.AlexProgrammer.GlobalServiceJWT.ServiceJWT.ServiceJWT;
import ru.AlexProgrammer.GlobalServiceJWT.properties.PropertiesJWT;

@Configuration
@EnableConfigurationProperties(PropertiesJWT.class)
@ConditionalOnClass(ServiceJWT.class)
public class AutoConfigurationJWT {

    @Bean
    @ConditionalOnMissingBean
    public ServiceJWT serviceJWT(PropertiesJWT propertiesJWT){
        return new ServiceJWT(propertiesJWT.getSecret(), propertiesJWT.getLifeTimeMs());
    }
}
