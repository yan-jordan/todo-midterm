package todo.model;

import java.security.*;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public record PasswordHash(String salt, String digest) {
    private static final SecureRandom RANDOM = new SecureRandom();

    public static PasswordHash create(String raw) {
        byte[] salt = new byte[16];
        RANDOM.nextBytes(salt);
        return new PasswordHash(Base64.getEncoder().encodeToString(salt),
                Base64.getEncoder().encodeToString(derive(raw, salt)));
    }

    public boolean matches(String raw) {
        return MessageDigest.isEqual(Base64.getDecoder().decode(digest),
                derive(raw, Base64.getDecoder().decode(salt)));
    }

    private static byte[] derive(String raw, byte[] salt) {
        var spec = new PBEKeySpec(raw.toCharArray(), salt, 600000, 256);
        try {
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
                    .generateSecret(spec).getEncoded();
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException(e);
        } finally {
            spec.clearPassword();
        }
    }

    @Override public String toString() { return "[protected]"; }
}
