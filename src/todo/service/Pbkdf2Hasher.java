package todo.service;

import todo.model.*;
import todo.repository.*;
import java.time.*;
import java.util.*;

public class Pbkdf2Hasher implements PasswordHasher {
    public String hash(String password) {
        byte[] salt = new byte[16];
        new java.security.SecureRandom().nextBytes(salt);
        return encode(salt) + ":" + encode(derive(password, salt));
    }
    public boolean matches(String password, String hash) {
        String[] p = hash.split(":");
        byte[] salt = Base64.getDecoder().decode(p[0]);
        return java.security.MessageDigest.isEqual(derive(password, salt), Base64.getDecoder().decode(p[1]));
    }
    private static String encode(byte[] b) { return Base64.getEncoder().encodeToString(b); }
    private static byte[] derive(String password, byte[] salt) {
        try {
            var spec = new javax.crypto.spec.PBEKeySpec(password.toCharArray(), salt, 120_000, 256);
            return javax.crypto.SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
        } catch (java.security.GeneralSecurityException e) { throw new IllegalStateException(e); }
    }
}
