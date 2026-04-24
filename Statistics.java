import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class Statistics {
    private Ledger ledger;

    public Statistics(Ledger ledger) {
        this.ledger = ledger;
    }

    // 计算总支出
    public double getTotalExpense() {
        return ledger.getTransactions().stream()
                .filter(t -> t.getType() == 2)
                .mapToDouble(Transaction::getAmount)
                .sum();
    }

    // 计算总收入
    public double getTotalIncome() {
        return ledger.getTransactions().stream()
                .filter(t -> t.getType() == 1)
                .mapToDouble(Transaction::getAmount)
                .sum();
    }

    // 计算结余
    public double getBalance() {
        return getTotalIncome() - getTotalExpense();
    }

    // 按分类统计支出占比
    public Map<String, Double> getExpenseCategoryStats() {
        return ledger.getTransactions().stream()
                .filter(t -> t.getType() == 2)
                .collect(Collectors.groupingBy(
                        Transaction::getCategory,
                        Collectors.summingDouble(Transaction::getAmount)
                ));
    }

    // 按月份筛选记录
    public List<Transaction> getTransactionsByMonth(int year, int month) {
        return ledger.getTransactions().stream()
                .filter(t -> t.getDate().getYear() == year && t.getDate().getMonthValue() == month)
                .sorted()
                .collect(Collectors.toList());
    }

    // 扩展功能：高级关键字模糊搜索 (支持忽略大小写 + 空格多关键字匹配)
    public List<Transaction> searchByKeyword(String keywordInput) {
        // 1. 预处理：去掉首尾空格，按中间的空格拆分成多个关键字，统一转小写
        String[] keywords = keywordInput.trim().toLowerCase().split("\\s+");

        return ledger.getTransactions().stream()
                .filter(t -> {
                    // 2. 将一条记录的 分类 和 备注 拼接在一起，统一转小写，构成"被搜索文本"
                    String searchableText = (t.getCategory() + " " + t.getNote()).toLowerCase();

                    // 3. 核心逻辑：用户输入的【每一个】关键字，都必须在这个文本里出现，才算匹配成功
                    for (String kw : keywords) {
                        if (!searchableText.contains(kw)) {
                            return false; // 只要有一个词没包含，这条记录就被淘汰
                        }
                    }
                    return true; // 所有词都包含了，保留这条记录
                })
                .sorted()
                .collect(Collectors.toList());
    }
}