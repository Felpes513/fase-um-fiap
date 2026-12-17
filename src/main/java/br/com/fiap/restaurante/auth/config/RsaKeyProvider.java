package br.com.fiap.restaurante.auth.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.channels.FileChannel;
import java.nio.file.*;
import java.nio.file.attribute.PosixFilePermissions;
import java.security.*;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Arrays;

@Component
public final class RsaKeyProvider {
    private final RSAPublicKey publicKey;
    private final RSAPrivateKey privateKey;

    public RsaKeyProvider(@Value("${app.jwt.key-directory}") String directory)
            throws IOException, GeneralSecurityException {
        Path root = Path.of(directory).toAbsolutePath().normalize();
        if (directory.isBlank() || root.getParent() == null || Files.isSymbolicLink(root)) {
            throw new IOException("Diretório de chaves inválido.");
        }
        var ownerOnly = PosixFilePermissions.fromString("rwx------");
        Files.createDirectories(root, PosixFilePermissions.asFileAttribute(ownerOnly));
        if (!Files.getPosixFilePermissions(root).equals(ownerOnly)) {
            throw new IOException("O diretório de chaves deve ter permissão 0700.");
        }

        Path pair = root.resolve("rsa");
        try (var channel = FileChannel.open(root.resolve(".lock"), StandardOpenOption.CREATE,
                StandardOpenOption.WRITE, LinkOption.NOFOLLOW_LINKS);
             var lock = channel.lock()) {
            if (Files.notExists(pair, LinkOption.NOFOLLOW_LINKS)) {
                generate(root, pair);
            }
            Path secret = pair.resolve("private.der");
            Path pub = pair.resolve("public.der");
            if (!Files.isDirectory(pair, LinkOption.NOFOLLOW_LINKS)
                    || !Files.isRegularFile(secret, LinkOption.NOFOLLOW_LINKS)
                    || !Files.isRegularFile(pub, LinkOption.NOFOLLOW_LINKS)
                    || !Files.getPosixFilePermissions(secret).equals(PosixFilePermissions.fromString("rw-------"))
                    || Files.size(secret) > 8192 || Files.size(pub) > 8192) {
                throw new IOException("Par RSA incompleto ou com permissões inseguras.");
            }
            KeyFactory factory = KeyFactory.getInstance("RSA");
            privateKey = (RSAPrivateKey) factory.generatePrivate(new PKCS8EncodedKeySpec(Files.readAllBytes(secret)));
            publicKey = (RSAPublicKey) factory.generatePublic(new X509EncodedKeySpec(Files.readAllBytes(pub)));
            if (publicKey.getModulus().bitLength() != 2048
                    || !Arrays.equals(privateKey.getEncoded(), Files.readAllBytes(secret))
                    || !Arrays.equals(publicKey.getEncoded(), Files.readAllBytes(pub))) {
                throw new InvalidKeyException("Formato RSA inválido.");
            }
            verifyPair();
        }
    }

    private static void generate(Path root, Path target) throws IOException, GeneralSecurityException {
        KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
        generator.initialize(2048, new SecureRandom());
        KeyPair keys = generator.generateKeyPair();
        // Publica os dois arquivos juntos, sob trava exclusiva no volume.
        Path staging = Files.createTempDirectory(root, ".pending-");
        Path secret = Files.createFile(staging.resolve("private.der"),
                PosixFilePermissions.asFileAttribute(PosixFilePermissions.fromString("rw-------")));
        Path pub = staging.resolve("public.der");
        try {
            Files.write(secret, keys.getPrivate().getEncoded());
            Files.write(pub, keys.getPublic().getEncoded(), StandardOpenOption.CREATE_NEW);
            Files.move(staging, target, StandardCopyOption.ATOMIC_MOVE);
        } finally {
            Files.deleteIfExists(secret);
            Files.deleteIfExists(pub);
            Files.deleteIfExists(staging);
        }
    }

    private void verifyPair() throws GeneralSecurityException {
        Signature signature = Signature.getInstance("SHA256withRSA");
        byte[] challenge = new SecureRandom().generateSeed(32);
        signature.initSign(privateKey);
        signature.update(challenge);
        byte[] signed = signature.sign();
        signature.initVerify(publicKey);
        signature.update(challenge);
        if (!signature.verify(signed)) {
            throw new InvalidKeyException("As chaves RSA não correspondem.");
        }
    }

    RSAPublicKey publicKey() { return publicKey; }
    RSAPrivateKey privateKey() { return privateKey; }
}
