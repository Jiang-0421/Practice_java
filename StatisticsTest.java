import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;

class StatisticsTest {
    private Ledger ledger;
    private Statistics stats;

    @BeforeEach
    void setUp() {
        ledger = new Ledger("测试账本");
        stats = new Statistics(ledger);

        ledger.addTransaction(new Transaction("T1", LocalDate.now(), (short)1, "工资", 1000.0, "收入"));
        ledger.addTransaction(new Transaction("T2", LocalDate.now(), (short)2, "餐饮", 200.0, "支出1"));
        ledger.addTransaction(new Transaction("T3", LocalDate.now(), (short)2, "交通", 300.0, "支出2"));
    }

    @Test
    void testTotalIncome() {
        assertEquals(1000.0, stats.getTotalIncome(), "总收入计算错误");
    }

    @Test
    void testTotalExpense() {
        assertEquals(500.0, stats.getTotalExpense(), "总支出计算错误");
    }

    @Test
    void testBalance() {
        assertEquals(500.0, stats.getBalance(), "结余计算错误");
    }

    @Test
    void testCategoryStats() {
        Map<String, Double> categoryMap = stats.getExpenseCategoryStats();
        assertTrue(categoryMap.containsKey("餐饮"));
        assertEquals(200.0, categoryMap.get("餐饮"));
    }
}