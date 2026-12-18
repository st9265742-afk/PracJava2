import org.junit.jupiter.api.Test;

import java.time.YearMonth;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TransactionReportGeneratorTest {

    @Test
    void barHasOneStarPerThousand() {
        assertEquals("", TransactionReportGenerator.createBar(0));
        assertEquals("***", TransactionReportGenerator.createBar(3000));
        assertEquals("***", TransactionReportGenerator.createBar(-3000)); // знак не впливає
        assertEquals("****", TransactionReportGenerator.createBar(3600)); // округлення
    }

    @Test
    void categoryReportContainsAmountsAndBars() {
        Map<String, Double> data = new LinkedHashMap<>();
        data.put("Їжа", 2000.0);
        data.put("Транспорт", 500.0);

        String report = TransactionReportGenerator.buildExpensesByCategoryReport(data);
        String[] lines = report.split("\\R");

        assertTrue(lines[0].startsWith("Витрати за категоріями"));
        assertTrue(lines[1].contains("Їжа") && lines[1].contains("2000.00") && lines[1].endsWith("**"));
        assertTrue(lines[2].contains("Транспорт") && lines[2].endsWith("*"));
    }

    @Test
    void monthReportUsesMonthYearLabels() {
        Map<YearMonth, Double> data = new LinkedHashMap<>();
        data.put(YearMonth.of(2024, 1), 1000.0);

        String report = TransactionReportGenerator.buildExpensesByMonthReport(data);

        assertTrue(report.contains("01-2024"));
        assertTrue(report.endsWith("*"));
    }

    @Test
    void emptyChartSaysThereAreNoExpenses() {
        assertTrue(TransactionReportGenerator.buildExpensesByCategoryReport(Map.of()).contains("витрат немає"));
    }

    @Test
    void extremeReportHandlesMissingValues() {
        String report = TransactionReportGenerator.buildExtremeExpensesReport(
                Optional.of(new Transaction("2024-02-15", -1200.0, "Лютий")), Optional.empty());

        assertTrue(report.contains("Лютий") && report.contains("1200.00"));
        assertTrue(report.contains("не знайдено"));
    }
}
