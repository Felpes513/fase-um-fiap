package br.com.fiap.restaurante.auth.config;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.security.oauth2.jose.jws.SignatureAlgorithm;
import org.springframework.security.oauth2.jwt.*;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.PosixFilePermissions;
import java.security.GeneralSecurityException;
import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class JwtConfigTest {
    @TempDir Path temp;
    private final JwtConfig config = new JwtConfig();

    private RsaKeyProvider keys(String folder) throws Exception {
        return new RsaKeyProvider(temp.resolve(folder).toString());
    }

    private String sign(RsaKeyProvider keys, String issuer, String audience, int seconds) {
        Instant now = Instant.now();
        var claims = JwtClaimsSet.builder().issuer(issuer).audience(List.of(audience))
                .issuedAt(now.minusSeconds(100)).expiresAt(now.plusSeconds(seconds)).build();
        var header = JwsHeader.with(SignatureAlgorithm.RS256).build();
        return config.jwtEncoder(keys).encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
    }

    @Test
    void reusesKeysAfterRestart() throws Exception {
        var first = keys("a");
        var token = sign(first, "issuer", "api", 60);
        var second = keys("a");
        assertEquals(2048, second.publicKey().getModulus().bitLength());
        assertEquals(PosixFilePermissions.fromString("rw-------"),
                Files.getPosixFilePermissions(temp.resolve("a/rsa/private.der")));
        assertDoesNotThrow(() -> config.jwtDecoder(second, "issuer", "api").decode(token));
    }

    @Test
    void rejectsExpiredWrongIssuerWrongAudienceAndForeignSignature() throws Exception {
        var a = keys("a");
        var decoder = config.jwtDecoder(a, "issuer", "api");
        for (var token : List.of(sign(a, "issuer", "api", -1), sign(a, "other", "api", 60),
                sign(a, "issuer", "other", 60), sign(keys("b"), "issuer", "api", 60))) {
            assertThrows(JwtException.class, () -> decoder.decode(token));
        }
    }

    @Test
    void doesNotReplaceIncompleteCorruptedOrMismatchedKeys() throws Exception {
        keys("a");
        var pub = temp.resolve("a/rsa/public.der");
        var secret = temp.resolve("a/rsa/private.der");
        byte[] original = Files.readAllBytes(secret);
        Files.write(pub, keys("b").publicKey().getEncoded());
        assertThrows(GeneralSecurityException.class, () -> keys("a"));
        Files.write(pub, new byte[]{0});
        assertThrows(GeneralSecurityException.class, () -> keys("a"));
        Files.delete(pub);
        assertThrows(IOException.class, () -> keys("a"));
        assertFalse(Files.exists(pub));
        assertTrue(java.util.Arrays.equals(original, Files.readAllBytes(secret)));
    }
}
