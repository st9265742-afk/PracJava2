import lombok.NonNull;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Аналіз списку транзакцій. Усі методи статичні, список передається параметром,
 * тому стан не зберігається і створювати об'єкти не потрібно.
 */
public abstract class TransactionAnalyzer {

    public static final int TOP_EXPENSES_LIMIT = 10;

    private static final Comparator<Transaction> BY_AMOUNT = Comparator.comparingDouble(Transaction::getAmount);

    /** Загальний баланс (доходи + витрати). */
    public static double calculateTotalBalance(@NonNull List<Transaction> transactions) {
        return transactions.stream().mapToDouble(Transaction::getAmount).sum();
    }

    /** Кількість транзакцій за місяць у форматі MM-yyyy. */
    public static int countTransactionsByMonth(@NonNull List<Transaction> transactions,
                                               @NonNull String monthYear) {
        return (int) transactions.stream()
                .filter(t -> YearMonth.from(DateUtils.parseDate(t.getDate()))
                        .format(DateUtils.MONTH_YEAR).equals(monthYear))
                .count();
    }

    /** 10 найбільших витрат (від найбільшої). */
    public static List<Transaction> findTopExpenses(@NonNull List<Transaction> transactions) {
        return findTopExpenses(transactions, TOP_EXPENSES_LIMIT);
    }

    public static List<Transaction> findTopExpenses(@NonNull List<Transaction> transactions, int limit) {
        return transactions.stream()
                .filter(Transaction::isExpense)
                .sorted(BY_AMOUNT) // найбільша витрата = найменше (найбільш від'ємне) число
                .limit(limit)
                .collect(Collectors.toList());
    }

    /** Найбільша витрата у періоді [startDate; endDate] (межі включно). */
    public static Optional<Transaction> findLargestExpense(@NonNull List<Transaction> transactions,
                                                           @NonNull String startDate,
                                                           @NonNull String endDate) {
        return expensesInPeriod(transactions, startDate, endDate).min(BY_AMOUNT);
    }

    /** Найменша витрата у періоді [startDate; endDate] (межі включно). */
    public static Optional<Transaction> findSmallestExpense(@NonNull List<Transaction> transactions,
                                                            @NonNull String startDate,
                                                            @NonNull String endDate) {
        return expensesInPeriod(transactions, startDate, endDate).max(BY_AMOUNT);
    }

    /** Сумарні витрати (у додатних числах) по категоріях; категорія = опис транзакції. */
    public static Map<String, Double> calculateExpensesByCategory(@NonNull List<Transaction> transactions) {
        return transactions.stream()
                .filter(Transaction::isExpense)
                .collect(Collectors.groupingBy(
                        Transaction::getDescription,
                        TreeMap::new,
                        Collectors.summingDouble(t -> Math.abs(t.getAmount()))));
    }

    /** Сумарні витрати по місяцях, відсортовані хронологічно (з урахуванням року). */
    public static Map<YearMonth, Double> calculateExpensesByMonth(@NonNull List<Transaction> transactions) {
        return transactions.stream()
                .filter(Transaction::isExpense)
                .collect(Collectors.groupingBy(
                        t -> YearMonth.from(DateUtils.parseDate(t.getDate())),
                        TreeMap::new,
                        Collectors.summingDouble(t -> Math.abs(t.getAmount()))));
    }

    private static Stream<Transaction> expensesInPeriod(List<Transaction> transactions,
                                                        String startDate, String endDate) {
        LocalDate start = DateUtils.parseDate(startDate);
        LocalDate end = DateUtils.parseDate(endDate);
        if (start.isAfter(end)) {
            throw new IllegalArgumentException(
                    "Початок періоду (" + startDate + ") пізніше за його кінець (" + endDate + ")");
        }
        return transactions.stream()
                .filter(Transaction::isExpense)
                .filter(t -> {
                    LocalDate d = DateUtils.parseDate(t.getDate());
                    return !d.isBefore(start) && !d.isAfter(end);
                });
    }
}
