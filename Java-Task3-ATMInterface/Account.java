import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Holds private balance, salted PIN hash, and session transaction history.
 */
public class Account {
    private final String userId;
    private final byte[] pinHash;
    private final byte[] salt;
    private BigDecimal balance;
    private final List<Transaction> history = new ArrayList<>();

    public Account(String userId, byte[] pinHash, byte[] salt, BigDecimal initialBalance) {
        this.userId = userId;
        this.pinHash = pinHash.clone();
        this.salt = salt.clone();
        this.balance = initialBalance.setScale(2, RoundingMode.HALF_UP);
    }

    public String getUserId() {
        return userId;
    }

    byte[] getPinHash() {
        return pinHash.clone();
    }

    byte[] getSalt() {
        return salt.clone();
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public List<Transaction> getTransactionHistory() {
        return Collections.unmodifiableList(new ArrayList<>(history));
    }

    public boolean deposit(BigDecimal amount) {
        if (!isPositive(amount)) {
            return false;
        }
        BigDecimal scaled = amount.setScale(2, RoundingMode.HALF_UP);
        balance = balance.add(scaled);
        history.add(new Transaction("Deposit", scaled, null));
        return true;
    }

    public boolean withdraw(BigDecimal amount) {
        if (!isPositive(amount)) {
            return false;
        }
        BigDecimal scaled = amount.setScale(2, RoundingMode.HALF_UP);
        if (balance.compareTo(scaled) < 0) {
            return false;
        }
        balance = balance.subtract(scaled);
        history.add(new Transaction("Withdraw", scaled, null));
        return true;
    }

    void debitForTransfer(BigDecimal scaledAmount, String recipientId) {
        balance = balance.subtract(scaledAmount);
        history.add(new Transaction("Transfer Out", scaledAmount, recipientId));
    }

    void creditFromTransfer(BigDecimal scaledAmount, String senderId) {
        balance = balance.add(scaledAmount);
        history.add(new Transaction("Transfer In", scaledAmount, senderId));
    }

    private boolean isPositive(BigDecimal amount) {
        return amount != null && amount.compareTo(BigDecimal.ZERO) > 0;
    }
}
