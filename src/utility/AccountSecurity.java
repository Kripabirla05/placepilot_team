package utility;

import exception.AppException;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public class AccountSecurity {

    private static final int MAX_ATTEMPTS = 3;
    private static final long LOCK_MILLIS = 60_000;
    private static final Map<String, Integer> failures = new HashMap<>();
    private static final Map<String, Long> lockedUntil = new HashMap<>();

    public static String hash(String password) {
        byte[] salt = new byte[16];
        new SecureRandom().nextBytes(salt);
        return Base64.getEncoder().encodeToString(salt) + ":" + derive(password, salt);
    }

    public static boolean matches(String password, String stored) {
        if (!isHashed(stored)) {
            return stored.equals(password);
        }
        String[] parts = stored.split(":");
        String actual = derive(password, Base64.getDecoder().decode(parts[0]));
        return MessageDigest.isEqual(actual.getBytes(), parts[1].getBytes());
    }

    public static boolean isHashed(String stored) {
        return stored.matches("[A-Za-z0-9+/]{22}==:[A-Za-z0-9+/]{43}=");
    }

    private static String derive(String password, byte[] salt) {
        try {
            PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), salt, 65536, 256);
            SecretKeyFactory factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
            return Base64.getEncoder().encodeToString(factory.generateSecret(spec).getEncoded());
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("Hashing is not available", e);
        }
    }

    public static synchronized void checkLock(String email) throws AppException {
        long left = lockedUntil.getOrDefault(email, 0L) - System.currentTimeMillis();
        if (left > 0) {
            throw new AppException("Account locked. Try again in " + (left / 1000 + 1) + " seconds.");
        }
    }

    public static synchronized void recordFailure(String email) {
        int count = failures.merge(email, 1, Integer::sum);
        if (count >= MAX_ATTEMPTS) {
            lockedUntil.put(email, System.currentTimeMillis() + LOCK_MILLIS);
            failures.remove(email);
        }
    }

    public static synchronized void recordSuccess(String email) {
        failures.remove(email);
    }
}
