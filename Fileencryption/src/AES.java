import javax.crypto.Cipher;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import javax.crypto.spec.SecretKeySpec;
import javax.crypto.spec.IvParameterSpec;
import java.security.SecureRandom;
import java.io.ByteArrayOutputStream;
import java.util.Arrays;

public class AES {
    private static final int SALT_LENGTH = 16;      // bytes
    private static final int IV_LENGTH = 16;        // bytes (CBC)
    private static final int PBKDF2_ITERATIONS = 65536;
    private static final int KEY_LENGTH = 128;      // bits
    private static final SecureRandom SR = new SecureRandom();

    // generate random salt
    public static byte[] generateSalt() {
        byte[] salt = new byte[SALT_LENGTH];
        SR.nextBytes(salt);
        return salt;
    }

    // generate random IV (16 bytes for AES/CBC)
    public static IvParameterSpec generateIv() {
        byte[] iv = new byte[IV_LENGTH];
        SR.nextBytes(iv);
        return new IvParameterSpec(iv);
    }

    // derive AES key from password + salt (PBKDF2WithHmacSHA256)
    public static SecretKeySpec passwordToKey(String password, byte[] salt) throws Exception {
        PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), salt, PBKDF2_ITERATIONS, KEY_LENGTH);
        SecretKeyFactory factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
        byte[] keyBytes = factory.generateSecret(spec).getEncoded();
        return new SecretKeySpec(keyBytes, "AES");
    }

    /**
     * Encrypts data using password. Returned byte[] layout:
     * [salt (16)] [iv (16)] [ciphertext...]
     */
    public static byte[] encryptWithPassword(byte[] plainData, String password) throws Exception {
        byte[] salt = generateSalt();
        SecretKeySpec key = passwordToKey(password, salt);
        IvParameterSpec iv = generateIv();

        Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
        cipher.init(Cipher.ENCRYPT_MODE, key, iv);
        byte[] ciphertext = cipher.doFinal(plainData);

        // prefix salt and iv to ciphertext
        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            out.write(salt);
            out.write(iv.getIV());
            out.write(ciphertext);
            return out.toByteArray();
        }
    }

    /**
     * Decrypts data previously encrypted with encryptWithPassword.
     * Expects input format: [salt (16)] [iv (16)] [ciphertext...]
     */
    public static byte[] decryptWithPassword(byte[] inputData, String password) throws Exception {
        if (inputData == null || inputData.length < SALT_LENGTH + IV_LENGTH) {
            throw new IllegalArgumentException("Input too short or null");
        }

        byte[] salt = Arrays.copyOfRange(inputData, 0, SALT_LENGTH);
        byte[] ivBytes = Arrays.copyOfRange(inputData, SALT_LENGTH, SALT_LENGTH + IV_LENGTH);
        byte[] ciphertext = Arrays.copyOfRange(inputData, SALT_LENGTH + IV_LENGTH, inputData.length);

        SecretKeySpec key = passwordToKey(password, salt);
        Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
        cipher.init(Cipher.DECRYPT_MODE, key, new IvParameterSpec(ivBytes));
        return cipher.doFinal(ciphertext);
    }
}
