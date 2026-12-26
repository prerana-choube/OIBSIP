import java.math.BigDecimal;
import java.math.RoundingMode;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.spec.InvalidKeySpecException;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/**
 * Manages accounts in memory, hashes/verifies PINs with PBKDF2, and performs safe transfers.
 */
public class Bank {
    public enum TransferResult {
        SUCCESS,
        INVALID_AMOUNT,
        SELF_TRANSFER,
        RECIPIENT_NOT_FOUND,
        INSUFFICIENT_FUNDS
    }

    private static final String ALGORITHM = "PBKDF2WithHmacSHA256";
    private static final int ITERATIONS = 65536;
    private static final int KEY_LENGTH = 256;
    private static final int SALT_BYTES = 16;

    private final SecureRandom random = new SecureRandom();
    private final Map<String, Account> accounts = new HashMap<>();

    public Bank() {
        addDemoAccount("user1", "1234".toCharArray(), new BigDecimal("10000"));
        addDemoAccount("user2", "5678".toCharArray(), new BigDecimal("5000"));
    }

    private void addDemoAccount(String userId, char[] pin, BigDecimal startingBalance) {
        try {
            byte[] salt = generateSalt();
            byte[] hash = hashPin(pin, salt);
            accounts.put(userId, new Account(userId, hash, salt, startingBalance));
        } finally {
            Arrays.fill(pin, '\0');
        }
    }

    /**
     * Verifies a user ID and PIN using constant-time comparison.
     * Clears the provided PIN array before returning.
     */
    public Account authenticate(String userId, char[] pin) {
        try {
            if (userId == null || pin == null || pin.length == 0) {
                return null;
            }
            Account account = accounts.get(userId.trim());
            if (account == null) {
                return null;
            }
            byte[] candidateHash = hashPin(pin, account.getSalt());
            boolean match = MessageDigest.isEqual(account.getPinHash(), candidateHash);
            return match ? account : null;
        } finally {
            if (pin != null) {
                Arrays.fill(pin, '\0');
            }
        }
    }

    /**
     * Completes all validation checks before changing either account balance.
     */
    public TransferResult transfer(Account sender, String recipientId, BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            return TransferResult.INVALID_AMOUNT;
        }
        String cleanRecipient = recipientId == null ? "" : recipientId.trim();
        if (cleanRecipient.isEmpty()) {
            return TransferResult.RECIPIENT_NOT_FOUND;
        }
        if (sender.getUserId().equals(cleanRecipient)) {
            return TransferResult.SELF_TRANSFER;
        }
        Account recipient = accounts.get(cleanRecipient);
        if (recipient == null) {
            return TransferResult.RECIPIENT_NOT_FOUND;
        }

        BigDecimal scaled = amount.setScale(2, RoundingMode.HALF_UP);
        if (sender.getBalance().compareTo(scaled) < 0) {
            return TransferResult.INSUFFICIENT_FUNDS;
        }

        sender.debitForTransfer(scaled, recipient.getUserId());
        recipient.creditFromTransfer(scaled, sender.getUserId());
        return TransferResult.SUCCESS;
    }

    private byte[] generateSalt() {
        byte[] salt = new byte[SALT_BYTES];
        random.nextBytes(salt);
        return salt;
    }

    private byte[] hashPin(char[] pin, byte[] salt) {
        PBEKeySpec spec = new PBEKeySpec(pin, salt, ITERATIONS, KEY_LENGTH);
        try {
            SecretKeyFactory factory = SecretKeyFactory.getInstance(ALGORITHM);
            return factory.generateSecret(spec).getEncoded();
        } catch (NoSuchAlgorithmException | InvalidKeySpecException e) {
            throw new IllegalStateException("PIN hashing failed", e);
        } finally {
            spec.clearPassword();
        }
    }
}
