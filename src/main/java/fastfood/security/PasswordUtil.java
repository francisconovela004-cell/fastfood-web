package fastfood.security;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.logging.Logger;

/**
 * Gere o hashing e verificação de passwords.
 *
 * Reaproveitado 1:1 da versão desktop — esta classe não tinha nenhuma
 * dependência de Swing ou JDBC, por isso a migração foi direta.
 *
 * Usa SHA-256 iterado com salt aleatório.
 * Formato guardado: "saltBase64:hashBase64"
 *
 * Passwords legadas em texto plano (sem separador) são detetadas e
 * migradas automaticamente no próximo login bem-sucedido.
 */
public final class PasswordUtil {

    private static final Logger LOG = Logger.getLogger(PasswordUtil.class.getName());
    private static final int ITERATIONS = 10_000;
    private static final String ALGORITHM = "SHA-256";
    private static final String SEPARATOR = ":";
    private static final int SALT_LENGTH = 16;

    private PasswordUtil() {}

    /** Cria o hash de uma password em texto plano com um novo salt aleatório. */
    public static String hashPassword(String plainText) {
        if (plainText == null || plainText.isBlank()) {
            throw new IllegalArgumentException("Password cannot be empty.");
        }
        byte[] salt = generateSalt();
        byte[] hash = pbkdf2(plainText, salt, ITERATIONS);
        return Base64.getEncoder().encodeToString(salt)
             + SEPARATOR
             + Base64.getEncoder().encodeToString(hash);
    }

    /**
     * Verifica uma password em texto plano contra o valor guardado.
     * Suporta tanto o novo formato "salt:hash" como o legado em texto plano.
     */
    public static boolean verify(String plainText, String stored) {
        if (plainText == null || stored == null) return false;

        if (isLegacyPlainText(stored)) {
            LOG.warning("SECURITY: plain-text password in use — migrate this account.");
            return plainText.equals(stored);
        }

        String[] parts = stored.split(SEPARATOR, 2);
        if (parts.length != 2) return false;

        try {
            byte[] salt = Base64.getDecoder().decode(parts[0]);
            byte[] expected = Base64.getDecoder().decode(parts[1]);
            byte[] actual = pbkdf2(plainText, salt, ITERATIONS);
            return constantTimeEquals(expected, actual);
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    /** Verdadeiro se o valor guardado for texto plano legado (ainda não migrado). */
    public static boolean isLegacyPlainText(String stored) {
        return stored != null && !stored.contains(SEPARATOR);
    }

    // ── Interno ───────────────────────────────────────────────────────────────

    private static byte[] generateSalt() {
        byte[] salt = new byte[SALT_LENGTH];
        new SecureRandom().nextBytes(salt);
        return salt;
    }

    private static byte[] pbkdf2(String password, byte[] salt, int iterations) {
        try {
            MessageDigest md = MessageDigest.getInstance(ALGORITHM);
            byte[] pwBytes = password.getBytes(StandardCharsets.UTF_8);
            md.update(salt);
            byte[] hash = md.digest(pwBytes);
            for (int i = 1; i < iterations; i++) {
                md.update(salt);
                hash = md.digest(hash);
            }
            return hash;
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 not available on this JVM.", e);
        }
    }

    /** Comparação em tempo constante para mitigar ataques de timing. */
    private static boolean constantTimeEquals(byte[] a, byte[] b) {
        if (a.length != b.length) return false;
        int diff = 0;
        for (int i = 0; i < a.length; i++) diff |= a[i] ^ b[i];
        return diff == 0;
    }
}
