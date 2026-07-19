import java.sql.Timestamp;

public class Transaction {
    private int id;
    private int fromAccountId;
    private int toAccountId;
    private double amount;
    private Timestamp transactionDate;

    public Transaction(int id, int fromAccountId, int toAccountId, double amount, Timestamp transactionDate) {
        this.id = id;
        this.fromAccountId = fromAccountId;
        this.toAccountId = toAccountId;
        this.amount = amount;
        this.transactionDate = transactionDate;
    }

    public int getId() { return id; }
    public int getFromAccountId() { return fromAccountId; }
    public int getToAccountId() { return toAccountId; }
    public double getAmount() { return amount; }
    public Timestamp getTransactionDate() { return transactionDate; }
}
