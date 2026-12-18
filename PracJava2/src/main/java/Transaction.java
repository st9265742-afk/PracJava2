import lombok.Value;

/**
 * Незмінна фінансова транзакція.
 * <p>
 * {@code @Value} генерує: final-поля, конструктор з усіма полями,
 * геттери, equals/hashCode та toString.
 * Від'ємна сума — витрата, додатна — дохід.
 */
@Value
public class Transaction {

    String date;
    double amount;
    String description;

    public boolean isExpense() {
        return amount < 0;
    }
}
