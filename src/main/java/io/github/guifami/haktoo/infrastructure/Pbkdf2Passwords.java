package io.github.guifami.haktoo.infrastructure;

import io.github.guifami.haktoo.application.port.Passwords;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/** Slow on purpose, so nobody can find out the passwords by trying many. The text is "salt:hash". */
public final class Pbkdf2Passwords implements Passwords {

    private static final int ITERATIONS = 600_000;
    private static final int SALT_BYTES = 16;
    private static final int HASH_BITS = 256;

    private final SecureRandom random = new SecureRandom();

    @Override
    public String hash(String password) {
        var salt = new byte[SALT_BYTES];
        random.nextBytes(salt);
        var encoder = Base64.getEncoder();
        return encoder.encodeToString(salt) + ":" + encoder.encodeToString(derive(password, salt));
    }

    @Override
    public boolean matches(String password, String hash) {
        var parts = hash.split(":");
        var decoder = Base64.getDecoder();
        return MessageDigest.isEqual(decoder.decode(parts[1]), derive(password, decoder.decode(parts[0])));
    }

    private static byte[] derive(String password, byte[] salt) {
        return derive("PBKDF2WithHmacSHA256", password, salt);
    }

    static byte[] derive(String algorithm, String password, byte[] salt) {
        try {
            var spec = new PBEKeySpec(password.toCharArray(), salt, ITERATIONS, HASH_BITS);
            return SecretKeyFactory.getInstance(algorithm).generateSecret(spec).getEncoded();
        } catch (GeneralSecurityException exception) {
            throw new IllegalStateException("This Java has no " + algorithm, exception);
        }
    }
}
