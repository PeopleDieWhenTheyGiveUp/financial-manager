package org.example.finance.models;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Класс, представляющий доход
 */
public class Income extends Transaction {
    /**
     * Конструктор дохода
     *
     * @param amount      сумма дохода
     * @param category    категория дохода
     * @param description описание дохода
     */
    public Income(BigDecimal amount, String category, String description) {
        super(amount, category, description);
    }

    /**
     * Конструктор дохода с указанием даты/времени
     *
     * @param dateTime    дата и время дохода
     * @param amount      сумма дохода
     * @param category    категория дохода
     * @param description описание дохода
     */
    public Income(LocalDateTime dateTime, BigDecimal amount, String category, String description) {
        super(dateTime, amount, category, description);
    }

    @Override
    public TransactionType getType() {
        return TransactionType.INCOME;
    }

    @Override
    public String toString() {
        return "Income{" +
                "id='" + id + '\'' +
                ", dateTime=" + dateTime +
                ", amount=" + amount +
                ", category='" + category + '\'' +
                ", description='" + description + '\'' +
                '}';
    }
}