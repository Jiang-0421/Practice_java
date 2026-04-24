import java.io.File;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner;

public class Main {
    private static Scanner sc = new Scanner(System.in);
    private static Ledger myLedger = new Ledger("我的个人账本");
    private static Statistics stats = new Statistics(myLedger);

    public static void main(String[] args) {
        System.out.println("欢迎使用个人记账工具 (ZJUT 期中满分版)");
        while (true) {
            showMenu();
            int choice = -1;
            try {
                choice = Integer.parseInt(sc.nextLine());
            } catch (NumberFormatException e) {
                System.out.println("请输入正确的数字编号！");
                continue;
            }

            switch (choice) {
                case 1 -> addRecord();
                case 2 -> viewAllRecords();
                case 3 -> deleteRecord();
                case 4 -> showStatistics();
                case 5 -> filterByMonth();
                case 6 -> exportToCSV();
                case 7 -> searchRecord();
                case 0 -> {
                    System.out.println("谢谢使用，祝答辩顺利！");
                    return;
                }
                default -> System.out.println("无效输入，请重试。");
            }
        }
    }

    private static void showMenu() {
        System.out.println("\n========= 记账系统菜单 =========");
        System.out.println("1. 添加收支记录");
        System.out.println("2. 查看所有记录 (日期排序)");
        System.out.println("3. 删除指定记录");
        System.out.println("4. 查看统计报表");
        System.out.println("5. 按月份筛选记录");
        System.out.println("6. [高级] 导出账单为 CSV");
        System.out.println("7. [高级] 关键字模糊搜索");
        System.out.println("0. 退出系统");
        System.out.print("请选择操作编号：");
    }

    private static void addRecord() {
        try {
            System.out.print("请输入日期 (格式 YYYY-MM-DD，直接回车为今天): ");
            String dateStr = sc.nextLine();
            LocalDate date = dateStr.isEmpty() ? LocalDate.now() : LocalDate.parse(dateStr);

            System.out.print("类型 (1-收入, 2-支出): ");
            short type = Short.parseShort(sc.nextLine());

            System.out.print("金额: ");
            double amount = Double.parseDouble(sc.nextLine());

            System.out.print("分类 (如: 餐饮/工资/交通): ");
            String category = sc.nextLine();

            System.out.print("备注: ");
            String note = sc.nextLine();

            String id = "T" + System.currentTimeMillis() % 10000;
            myLedger.addTransaction(new Transaction(id, date, type, category, amount, note));
            System.out.println("✅ 添加成功！记录 ID 为: " + id);
        } catch (DateTimeParseException e) {
            System.out.println("❌ 日期格式错误，添加失败。");
        } catch (Exception e) {
            System.out.println("❌ 输入数据有误，请重新操作。");
        }
    }

    private static void viewAllRecords() {
        System.out.println("\n--- 所有记录 ---");
        List<Transaction> list = myLedger.getTransactions();
        if (list.isEmpty()) {
            System.out.println("当前账本为空。");
        } else {
            list.stream().sorted().forEach(System.out::println);
        }
    }

    private static void deleteRecord() {
        System.out.print("请输入要删除的记录 ID: ");
        String id = sc.nextLine();
        if (myLedger.removeTransaction(id)) {
            System.out.println("✅ 删除成功。");
        } else {
            System.out.println("❌ 未找到该 ID。");
        }
    }

    private static void showStatistics() {
        System.out.println("\n--- 财务汇总 ---");
        System.out.printf("总收入: %.2f | 总支出: %.2f | 结余: %.2f\n",
                stats.getTotalIncome(), stats.getTotalExpense(), stats.getBalance());
        System.out.println("--- 分类支出占比 ---");
        stats.getExpenseCategoryStats().forEach((k, v) -> System.out.printf("%s: %.2f\n", k, v));
    }

    private static void filterByMonth() {
        try {
            System.out.print("请输入年份 (如 2026): ");
            int year = Integer.parseInt(sc.nextLine());
            System.out.print("请输入月份 (1-12): ");
            int month = Integer.parseInt(sc.nextLine());
            System.out.printf("\n--- %d年%d月 账目清单 ---\n", year, month);
            List<Transaction> res = stats.getTransactionsByMonth(year, month);
            if(res.isEmpty()) System.out.println("该月无记录。");
            else res.forEach(System.out::println);
        } catch (Exception e) {
            System.out.println("❌ 输入格式错误。");
        }
    }

    private static void searchRecord() {
        System.out.print("请输入要搜索的关键字 (分类或备注): ");
        String keyword = sc.nextLine();
        List<Transaction> results = stats.searchByKeyword(keyword);
        if (results.isEmpty()) {
            System.out.println("未找到与 '" + keyword + "' 相关的记录。");
        } else {
            System.out.println("\n--- 搜索结果 ---");
            results.forEach(System.out::println);
        }
    }

    private static void exportToCSV() {
        System.out.println("\n--- 正在导出账单 ---");
        File file = new File("2026_Ledger_Export.csv");
        try (PrintWriter writer = new PrintWriter(file, StandardCharsets.UTF_8)) {
            writer.println("交易ID,日期,收支类型,分类,金额(元),备注");
            myLedger.getTransactions().forEach(t -> {
                String typeStr = (t.getType() == 1) ? "收入" : "支出";
                writer.printf("%s,%s,%s,%s,%.2f,%s\n",
                        t.getId(), t.getDate(), typeStr, t.getCategory(), t.getAmount(), t.getNote());
            });
            System.out.println("✅ 导出成功！文件已保存至: " + file.getAbsolutePath());
        } catch (Exception e) {
            System.out.println("❌ 导出失败: " + e.getMessage());
        }
    }
}