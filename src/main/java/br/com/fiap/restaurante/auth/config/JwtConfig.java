package br.com.fiap.restaurante.auth.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.jose.jws.SignatureAlgorithm;
import org.springframework.security.oauth2.jwt.*;

import java.time.Instant;
import java.util.List;

@Configuration
public class JwtConfig {

    @Bean
    public JwtEncoder jwtEncoder(RsaKeyProvider keys) {
        return NimbusJwtEncoder.withKeyPair(keys.publicKey(), keys.privateKey()).build();
    }

    @Bean
    public JwtDecoder jwtDecoder(
            RsaKeyProvider keys,
            @Value("${app.jwt.issuer}") String issuer,
            @Value("${app.jwt.audience}") String audience
    ) {

        NimbusJwtDecoder decoder = NimbusJwtDecoder
                .withPublicKey(keys.publicKey())
                .signatureAlgorithm(SignatureAlgorithm.RS256)
                .build();

        decoder.setJwtValidator(
                JwtValidators.createDefaultWithValidators(
                        new JwtIssuerValidator(issuer),
                        new JwtClaimValidator<List<String>>(
                                "aud",
                                values -> values != null
                                        && values.contains(audience)
                        ),
                        new JwtClaimValidator<Instant>(
                                "exp",
                                expiration -> expiration != null && expiration.isAfter(Instant.now())
                        )
                )
        );

        return decoder;
    }
}
