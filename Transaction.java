import java.time.LocalDate;
import java.util.Objects;

public class Transaction implements Comparable<Transaction> {
    private String id;          // 记录ID
    private LocalDate date;     // 日期
    private Short type;         // 类型:1-收入;2-支出
    private String category;    // 分类(餐饮/交通/购物/工资等)
    private Double amount;      // 金额
    private String note;        // 备注

    public Transaction(String id, LocalDate date, Short type, String category, Double amount, String note) {
        this.id = id;
        this.date = date;
        this.type = type;
        this.category = category;
        this.amount = amount;
        this.note = note;
    }

    // --- Getter 和 Setter ---
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }
    public Short getType() { return type; }
    public void setType(Short type) { this.type = type; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public Double getAmount() { return amount; }
    public void setAmount(Double amount) { this.amount = amount; }
    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Transaction that = (Transaction) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        String typeStr = (type == 1) ? "收入" : "支出";
        return String.format("[%s] %s | %s - %s: ¥%.2f (备注: %s)",
                date, id, typeStr, category, amount, note);
    }

    @Override
    public int compareTo(Transaction other) {
        return other.date.compareTo(this.date); // 降序：最近的排前面
    }
}