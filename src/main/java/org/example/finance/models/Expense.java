package org.example.finance.models;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Класс, представляющий расход
 */
public class Expense extends Transaction {
    /**
     * Конструктор расхода
     *
     * @param amount      сумма расхода
     * @param category    категория расхода
     * @param description описание расхода
     */
    public Expense(BigDecimal amount, String category, String description) {
        super(amount, category, description);
    }

    /**
     * Конструктор расхода с указанием даты/времени
     *
     * @param dateTime    дата и время расхода
     * @param amount      сумма расхода
     * @param category    категория расхода
     * @param description описание расхода
     */
    public Expense(LocalDateTime dateTime, BigDecimal amount, String category, String description) {
        super(dateTime, amount, category, description);
    }

    @Override
    public TransactionType getType() {
        return TransactionType.EXPENSE;
    }

    @Override
    public String toString() {
        return "Expense{" +
                "id='" + id + '\'' +
                ", dateTime=" + dateTime +
                ", amount=" + amount +
                ", category='" + category + '\'' +
                ", description='" + description + '\'' +
                '}';
    }
}