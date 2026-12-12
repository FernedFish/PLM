package src.auth;

import src.storage.CsvStore;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.*;
import java.util.*;

/** Local accounts protecting access to one shared farm dataset. */
public final class AuthService {
    private static final String HEADER = "email,name,salt,passwordHash";
    private final CsvStore store;
    private String currentName;
    /** Creates an account service backed by the supplied CSV store. */
    public AuthService(CsvStore store) { this.store = Objects.requireNonNull(store); }
    /** Returns the name of the signed-in user, or null when signed out. */
    public String currentName() { return currentName; }
    public void logout() { currentName = null; }
    /** Normalizes and validates an email address before account lookup. */
    private String email(String text) {
        String value = text == null ? "" : text.trim().toLowerCase(Locale.ROOT);
        if (value.length() > 254 || !value.matches("[^\\s@]+@[^\\s@]+\\.[^\\s@]+"))
            throw new IllegalArgumentException("Enter a valid email address.");
        return value;
    }

    /** Validates registration details and stores a new account with a salted password hash. */
    public synchronized void register(String email, String name, String password) {
        String address = email(email);
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Your name is required.");
        if (password == null || password.length() < 8 || password.length() > 256)
            throw new IllegalArgumentException("Use a password between 8 and 256 characters.");
        var users = new ArrayList<>(store.loadTable("users.csv", HEADER, 4));
        if (users.stream().anyMatch(row -> row.get(0).equals(address)))
            throw new IllegalArgumentException("An account already exists for this email.");
        byte[] salt = new byte[16]; new SecureRandom().nextBytes(salt);
        users.add(List.of(address, name.trim(), Base64.getEncoder().encodeToString(salt),
                Base64.getEncoder().encodeToString(hash(password, salt))));
        store.saveTable("users.csv", HEADER, users);
    }
    /** Verifies credentials and records the signed-in user's name. */
    public synchronized void login(String email, String password) {
        logout();
        String address = email(email);
        if (password == null || password.length() > 256) throw new IllegalArgumentException("Incorrect email or password.");
        var user = store.loadTable("users.csv", HEADER, 4).stream().filter(row -> row.get(0).equals(address)).findFirst();
        byte[] salt = user.map(row -> Base64.getDecoder().decode(row.get(2))).orElse(new byte[16]);
        byte[] actual = hash(password, salt);
        if (user.isEmpty() || !MessageDigest.isEqual(actual, Base64.getDecoder().decode(user.get().get(3))))
            throw new IllegalArgumentException("Incorrect email or password.");
        currentName = user.get().get(1);
    }

    /** Derives a salted password hash using
     * PBKDF2-HMAC-SHA256, a hardcoded algorithm*/
    private byte[] hash(String password, byte[] salt) {
        PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), salt, 600000, 256);
        try { return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded(); }
        catch (GeneralSecurityException error) { throw new IllegalStateException("Password hashing is unavailable.", error); }
        finally { spec.clearPassword(); }
    }
}
