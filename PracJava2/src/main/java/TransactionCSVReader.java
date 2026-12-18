import lombok.NonNull;
import lombok.extern.java.Log;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;

/**
 * Читання транзакцій із CSV (формат: {@code дата,сума,опис}).
 * Абстрактний клас зі статичними методами — екземпляри не створюються.
 */
@Log
public abstract class TransactionCSVReader {

    private static final String BOM = "\uFEFF";

    /**
     * Читає транзакції з URL (http://, file:///...) або зі шляху до локального файлу.
     * У разі помилки вводу/виводу повертає порожній список і пише повідомлення в лог.
     */
    public static List<Transaction> readTransactions(@NonNull String source) {
        try (Reader reader = new InputStreamReader(openStream(source), StandardCharsets.UTF_8)) {
            return readTransactions(reader);
        } catch (IOException | IllegalArgumentException e) {
            log.log(Level.SEVERE, "Не вдалося прочитати джерело: " + source, e);
            return new ArrayList<>();
        }
    }

    /**
     * Читає транзакції з будь-якого {@link Reader}. Заголовок та некоректні рядки пропускаються.
     */
    public static List<Transaction> readTransactions(@NonNull Reader reader) throws IOException {
        List<Transaction> transactions = new ArrayList<>();
        BufferedReader br = new BufferedReader(reader);

        String line;
        boolean first = true;
        while ((line = br.readLine()) != null) {
            if (first) {
                line = line.startsWith(BOM) ? line.substring(1) : line;
                first = false;
            }
            parseLine(line, transactions);
        }
        return transactions;
    }

    private static void parseLine(String line, List<Transaction> target) {
        String[] values = line.split(",", 3);
        if (values.length < 3) {
            return;
        }
        try {
            String date = values[0].trim();
            DateUtils.parseDate(date); // перевірка формату дати
            double amount = Double.parseDouble(values[1].trim());
            target.add(new Transaction(date, amount, values[2].trim()));
        } catch (NumberFormatException | DateTimeParseException e) {
            // заголовок або некоректний рядок — пропускаємо
        }
    }

    private static InputStream openStream(String source) throws IOException {
        // "scheme:..." (щонайменше 2 символи схеми, щоб "C:\file.csv" вважався шляхом)
        if (source.matches("^[a-zA-Z][a-zA-Z0-9+.-]+:.*")) {
            return URI.create(source).toURL().openStream();
        }
        return Files.newInputStream(Path.of(source));
    }
}
