import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Represents a single deposit, withdrawal, or transfer entry.
 */
public class Transaction {
    private final String type;
    private final BigDecimal amount;
    private final String recipientId;

    public Transaction(String type, BigDecimal amount, String recipientId) {
        this.type = type;
        this.amount = amount.setScale(2, RoundingMode.HALF_UP);
        this.recipientId = recipientId;
    }

    public String getType() {
        return type;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public String getRecipientId() {
        return recipientId;
    }

    @Override
    public String toString() {
        if (recipientId != null && !recipientId.isEmpty()) {
            return type + " | " + amount.toPlainString() + " | Counterparty: " + recipientId;
        }
        return type + " | " + amount.toPlainString();
    }
}
