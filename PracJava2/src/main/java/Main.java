import java.util.List;

public class Main {

    private static final String DEFAULT_SOURCE = "https://informer.com.ua/dut/java/pr2.csv";

    public static void main(String[] args) {
        // Джерело даних: URL або шлях до файлу (перший аргумент), інакше — типовий URL
        String source = args.length > 0 ? args[0] : DEFAULT_SOURCE;

        List<Transaction> transactions = TransactionCSVReader.readTransactions(source);
        if (transactions.isEmpty()) {
            System.out.println("Транзакцій не знайдено (джерело: " + source + ")");
            return;
        }

        System.out.println(TransactionReportGenerator.buildBalanceReport(
                TransactionAnalyzer.calculateTotalBalance(transactions)));

        System.out.println();
        System.out.println(TransactionReportGenerator.buildTopExpensesReport(
                TransactionAnalyzer.findTopExpenses(transactions)));

        String startDate = "01-01-2024";
        String endDate = "31-12-2024";
        System.out.println();
        System.out.println(TransactionReportGenerator.buildExtremeExpensesReport(
                TransactionAnalyzer.findLargestExpense(transactions, startDate, endDate),
                TransactionAnalyzer.findSmallestExpense(transactions, startDate, endDate)));

        String monthYear = "01-2024";
        System.out.println();
        System.out.println(TransactionReportGenerator.buildTransactionsCountReport(
                monthYear, TransactionAnalyzer.countTransactionsByMonth(transactions, monthYear)));

        System.out.println();
        System.out.println(TransactionReportGenerator.buildExpensesByCategoryReport(
                TransactionAnalyzer.calculateExpensesByCategory(transactions)));

        System.out.println();
        System.out.println(TransactionReportGenerator.buildExpensesByMonthReport(
                TransactionAnalyzer.calculateExpensesByMonth(transactions)));
    }
}
