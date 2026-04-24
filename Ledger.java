import java.util.ArrayList;
import java.util.List;

public class Ledger {
    private String name;
    private List<Transaction> transactions;

    public Ledger(String name) {
        this.name = name;
        this.transactions = new ArrayList<>();
    }

    public void addTransaction(Transaction t) {
        transactions.add(t);
    }

    public boolean removeTransaction(String id) {
        return transactions.removeIf(t -> t.getId().equals(id));
    }

    public List<Transaction> getTransactions() {
        return transactions;
    }

    public String getName() {
        return name;
    }
}