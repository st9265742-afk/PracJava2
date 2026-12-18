import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.StringReader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TransactionCSVReaderTest {

    private static final String CSV =
            "2023-01-01,-1000,Продукти\n" +
            "2023-01-02,-500,Транспорт\n" +
            "2023-01-03,2000,Дохід\n";

    @Test
    void readsTransactionsFromFileUri(@TempDir Path dir) throws Exception {
        Path file = dir.resolve("transactions.csv");
        Files.writeString(file, CSV);

        List<Transaction> result = TransactionCSVReader.readTransactions(file.toUri().toString());

        assertEquals(3, result.size());
        assertEquals("Продукти", result.get(0).getDescription());
        assertEquals(-1000.0, result.get(0).getAmount(), 0.001);
        assertEquals("2023-01-03", result.get(2).getDate());
    }

    @Test
    void readsTransactionsFromLocalPath(@TempDir Path dir) throws Exception {
        Path file = dir.resolve("transactions.csv");
        Files.writeString(file, CSV);

        assertEquals(3, TransactionCSVReader.readTransactions(file.toString()).size());
    }

    @Test
    void skipsHeaderAndInvalidRows() throws Exception {
        String csv = "\uFEFFdate,amount,description\n" +
                "2023-01-01,-100,Кава\n" +
                "broken line\n" +
                "2023-01-02,abc,Погана сума\n" +
                "not-a-date,-5,Погана дата\n" +
                "02-01-2023,-200,Обід\n";

        List<Transaction> result = TransactionCSVReader.readTransactions(new StringReader(csv));

        assertEquals(2, result.size());
        assertEquals("Кава", result.get(0).getDescription());
        assertEquals("Обід", result.get(1).getDescription());
    }

    @Test
    void keepsCommasInDescription() throws Exception {
        List<Transaction> result =
                TransactionCSVReader.readTransactions(new StringReader("2023-01-01,-10,Хліб, молоко\n"));

        assertEquals("Хліб, молоко", result.get(0).getDescription());
    }

    @Test
    void returnsEmptyListForMissingFile(@TempDir Path dir) {
        assertTrue(TransactionCSVReader.readTransactions(dir.resolve("missing.csv").toString()).isEmpty());
    }
}
