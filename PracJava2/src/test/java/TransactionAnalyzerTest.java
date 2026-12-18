import org.junit.jupiter.api.Test;

import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TransactionAnalyzerTest {

    private static Transaction tx(String date, double amount, String description) {
        return new Transaction(date, amount, description);
    }

    @Test
    void calculatesTotalBalance() {
        List<Transaction> list = Arrays.asList(
                tx("2023-01-01", 100.0, "Дохід"),
                tx("2023-01-02", -50.0, "Витрата"),
                tx("2023-01-03", 150.0, "Дохід"));

        assertEquals(200.0, TransactionAnalyzer.calculateTotalBalance(list), 0.001);
    }

    @Test
    void countsTransactionsByMonth() {
        List<Transaction> list = Arrays.asList(
                tx("01-02-2023", 50.0, "Дохід"),
                tx("15-02-2023", -20.0, "Витрата"),
                tx("05-03-2023", 100.0, "Дохід"),
                tx("10-02-2024", -1.0, "Інший рік"));

        assertEquals(2, TransactionAnalyzer.countTransactionsByMonth(list, "02-2023"));
        assertEquals(1, TransactionAnalyzer.countTransactionsByMonth(list, "03-2023"));
    }

    // ---- 10 найбільших витрат ----

    @Test
    void findsTenLargestExpenses() {
        List<Transaction> list = new ArrayList<>();
        for (int i = 1; i <= 15; i++) {
            list.add(tx("2023-01-01", -i * 1000.0, "Витрата " + i));
        }
        list.add(tx("2023-01-02", 50000.0, "Дохід")); // не є витратою

        List<Transaction> top = TransactionAnalyzer.findTopExpenses(list);

        assertEquals(10, top.size());
        assertEquals(-15000.0, top.get(0).getAmount(), 0.001);
        assertEquals(-6000.0, top.get(9).getAmount(), 0.001);
        assertTrue(top.stream().allMatch(Transaction::isExpense));
    }

    @Test
    void topExpensesReturnsAllWhenFewerThanTen() {
        List<Transaction> list = Arrays.asList(
                tx("2023-01-01", -5.0, "A"),
                tx("2023-01-02", 10.0, "Дохід"),
                tx("2023-01-03", -7.0, "B"));

        List<Transaction> top = TransactionAnalyzer.findTopExpenses(list);

        assertEquals(2, top.size());
        assertEquals("B", top.get(0).getDescription());
    }

    // ---- найбільша / найменша витрата за період ----

    private final List<Transaction> yearData = Arrays.asList(
            tx("2024-01-10", -300.0, "Січень"),
            tx("15-02-2024", -1200.0, "Лютий"),
            tx("2024-03-20", -50.0, "Березень"),
            tx("2024-03-21", 999.0, "Дохід"),
            tx("2025-01-01", -9999.0, "Інший рік"));

    @Test
    void findsLargestAndSmallestExpenseInPeriod() {
        Optional<Transaction> largest =
                TransactionAnalyzer.findLargestExpense(yearData, "01-01-2024", "31-12-2024");
        Optional<Transaction> smallest =
                TransactionAnalyzer.findSmallestExpense(yearData, "2024-01-01", "2024-12-31");

        assertEquals("Лютий", largest.orElseThrow().getDescription());
        assertEquals("Березень", smallest.orElseThrow().getDescription());
    }

    @Test
    void periodBoundsAreInclusive() {
        Optional<Transaction> largest =
                TransactionAnalyzer.findLargestExpense(yearData, "2024-01-10", "2024-01-10");

        assertEquals("Січень", largest.orElseThrow().getDescription());
    }

    @Test
    void returnsEmptyWhenNoExpensesInPeriod() {
        assertTrue(TransactionAnalyzer.findLargestExpense(yearData, "2023-01-01", "2023-12-31").isEmpty());
        assertTrue(TransactionAnalyzer.findSmallestExpense(yearData, "2023-01-01", "2023-12-31").isEmpty());
    }

    @Test
    void rejectsReversedPeriod() {
        assertThrows(IllegalArgumentException.class,
                () -> TransactionAnalyzer.findLargestExpense(yearData, "2024-12-31", "2024-01-01"));
    }

    // ---- агрегація для звітів ----

    @Test
    void sumsExpensesByCategory() {
        List<Transaction> list = Arrays.asList(
                tx("2024-01-01", -100.0, "Їжа"),
                tx("2024-01-02", -250.0, "Їжа"),
                tx("2024-01-03", -40.0, "Транспорт"),
                tx("2024-01-04", 5000.0, "Зарплата"));

        Map<String, Double> result = TransactionAnalyzer.calculateExpensesByCategory(list);

        assertEquals(2, result.size());
        assertEquals(350.0, result.get("Їжа"), 0.001);
        assertEquals(40.0, result.get("Транспорт"), 0.001);
    }

    @Test
    void sumsExpensesByMonthInChronologicalOrder() {
        List<Transaction> list = Arrays.asList(
                tx("2024-01-05", -100.0, "A"),
                tx("2023-12-31", -200.0, "B"),
                tx("15-01-2024", -50.0, "C"));

        Map<YearMonth, Double> result = TransactionAnalyzer.calculateExpensesByMonth(list);

        assertEquals(List.of(YearMonth.of(2023, 12), YearMonth.of(2024, 1)),
                new ArrayList<>(result.keySet()));
        assertEquals(200.0, result.get(YearMonth.of(2023, 12)), 0.001);
        assertEquals(150.0, result.get(YearMonth.of(2024, 1)), 0.001);
    }
}
