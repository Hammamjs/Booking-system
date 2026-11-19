package com.app.booking.modules.authentication.infrastructure.security.configuration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class PasswordEncoderConfiguration {

    private final int hashingStrength;

    public PasswordEncoderConfiguration(@Value("${HASH_STRENGTH:12}") int hashingStrength) {
        this.hashingStrength = hashingStrength;
    }

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(hashingStrength);
    }

}
