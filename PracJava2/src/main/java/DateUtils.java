import lombok.NonNull;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

/**
 * Спільна робота з датами (раніше цей код дублювався в аналізаторі та генераторі звітів).
 * Абстрактний клас лише зі статичними членами — створити екземпляр неможливо.
 */
public abstract class DateUtils {

    private static final DateTimeFormatter DAY_FIRST = DateTimeFormatter.ofPattern("dd-MM-yyyy");

    /** Формат місяця, що використовується у звітах та параметрах (наприклад, 01-2024). */
    public static final DateTimeFormatter MONTH_YEAR = DateTimeFormatter.ofPattern("MM-yyyy");

    /**
     * Розпізнає дату у форматах {@code yyyy-MM-dd} або {@code dd-MM-yyyy}.
     *
     * @throws DateTimeParseException якщо рядок не відповідає жодному формату
     */
    public static LocalDate parseDate(@NonNull String date) {
        String value = date.trim();
        try {
            return LocalDate.parse(value, DateTimeFormatter.ISO_LOCAL_DATE);
        } catch (DateTimeParseException e) {
            return LocalDate.parse(value, DAY_FIRST);
        }
    }
}
