import lombok.NonNull;

import java.time.YearMonth;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Формування текстових звітів. Методи статичні й повертають готовий рядок
 * (виведення в консоль — справа викликача), тому їх легко тестувати.
 */
public abstract class TransactionReportGenerator {

    /** Скільки гривень відповідає одному символу діаграми. */
    public static final int AMOUNT_PER_STAR = 1000;

    public static String buildBalanceReport(double totalBalance) {
        return "Загальний баланс: " + money(totalBalance) + " грн";
    }

    public static String buildTransactionsCountReport(@NonNull String monthYear, int count) {
        return "Кількість транзакцій за " + monthYear + ": " + count;
    }

    public static String buildTopExpensesReport(@NonNull List<Transaction> topExpenses) {
        StringBuilder sb = new StringBuilder("Найбільші витрати (" + topExpenses.size() + "):");
        for (Transaction t : topExpenses) {
            sb.append("\n  ").append(t.getDate()).append("  ")
              .append(t.getDescription()).append(": ")
              .append(money(Math.abs(t.getAmount()))).append(" грн");
        }
        return sb.toString();
    }

    public static String buildExtremeExpensesReport(@NonNull Optional<Transaction> largest,
                                                    @NonNull Optional<Transaction> smallest) {
        return "Витрати за вказаний період:\n"
                + "  Найбільша витрата: " + describe(largest, "не знайдено") + "\n"
                + "  Найменша витрата:  " + describe(smallest, "не знайдено");
    }

    /** Діаграма витрат по категоріях. */
    public static String buildExpensesByCategoryReport(@NonNull Map<String, Double> byCategory) {
        return buildChart("Витрати за категоріями", byCategory);
    }

    /** Діаграма витрат по місяцях (ключі мають бути відсортовані, напр. TreeMap). */
    public static String buildExpensesByMonthReport(@NonNull Map<YearMonth, Double> byMonth) {
        Map<String, Double> labeled = byMonth.entrySet().stream().collect(Collectors.toMap(
                e -> e.getKey().format(DateUtils.MONTH_YEAR),
                Map.Entry::getValue,
                Double::sum,
                java.util.LinkedHashMap::new));
        return buildChart("Витрати за місяцями", labeled);
    }

    /** Один символ '*' на кожні {@link #AMOUNT_PER_STAR} грн (округлення до найближчого цілого). */
    public static String createBar(double amount) {
        int stars = (int) Math.round(Math.abs(amount) / AMOUNT_PER_STAR);
        return "*".repeat(stars);
    }

    private static String buildChart(String title, Map<String, Double> data) {
        StringBuilder sb = new StringBuilder(title + " (1 * = " + AMOUNT_PER_STAR + " грн):");
        if (data.isEmpty()) {
            return sb.append("\n  витрат немає").toString();
        }
        int width = data.keySet().stream().mapToInt(String::length).max().orElse(0);
        data.forEach((label, sum) -> sb.append(String.format(
                "%n  %-" + width + "s %12s грн %s", label, money(sum), createBar(sum))));
        return sb.toString();
    }

    private static String describe(Optional<Transaction> transaction, String fallback) {
        return transaction
                .map(t -> t.getDate() + ", " + t.getDescription() + " — " + money(Math.abs(t.getAmount())) + " грн")
                .orElse(fallback);
    }

    private static String money(double value) {
        return String.format(Locale.US, "%.2f", value);
    }
}
