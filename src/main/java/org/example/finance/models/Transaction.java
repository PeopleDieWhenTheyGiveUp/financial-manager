package org.example.finance.models;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

/**
 * Абстрактный класс, представляющий финансовую транзакцию
 */
public abstract class Transaction {
    protected String id;
    protected LocalDateTime dateTime;
    protected BigDecimal amount;
    protected String category;
    protected String description;

    /**
     * Конструктор транзакции
     *
     * @param amount      сумма транзакции
     * @param category    категория транзакции
     * @param description описание транзакции
     */
    public Transaction(BigDecimal amount, String category, String description) {
        this.id = UUID.randomUUID().toString();
        this.dateTime = LocalDateTime.now();
        this.amount = amount;
        this.category = category;
        this.description = description;
    }

    /**
     * Конструктор транзакции с указанием даты/времени
     *
     * @param dateTime    дата и время транзакции
     * @param amount      сумма транзакции
     * @param category    категория транзакции
     * @param description описание транзакции
     */
    public Transaction(LocalDateTime dateTime, BigDecimal amount, String category, String description) {
        this.id = UUID.randomUUID().toString();
        this.dateTime = dateTime;
        this.amount = amount;
        this.category = category;
        this.description = description;
    }

    /**
     * Получить уникальный идентификатор транзакции
     *
     * @return идентификатор транзакции
     */
    public String getId() {
        return id;
    }

    /**
     * Получить дату и время транзакции
     *
     * @return дата и время транзакции
     */
    public LocalDateTime getDateTime() {
        return dateTime;
    }

    /**
     * Установить дату и время транзакции
     *
     * @param dateTime дата и время транзакции
     */
    public void setDateTime(LocalDateTime dateTime) {
        this.dateTime = dateTime;
    }

    /**
     * Получить сумму транзакции
     *
     * @return сумма транзакции
     */
    public BigDecimal getAmount() {
        return amount;
    }

    /**
     * Установить сумму транзакции
     *
     * @param amount сумма транзакции
     */
    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    /**
     * Получить категорию транзакции
     *
     * @return категория транзакции
     */
    public String getCategory() {
        return category;
    }

    /**
     * Установить категорию транзакции
     *
     * @param category категория транзакции
     */
    public void setCategory(String category) {
        this.category = category;
    }

    /**
     * Получить описание транзакции
     *
     * @return описание транзакции
     */
    public String getDescription() {
        return description;
    }

    /**
     * Установить описание транзакции
     *
     * @param description описание транзакции
     */
    public void setDescription(String description) {
        this.description = description;
    }

    /**
     * Получить тип транзакции
     *
     * @return тип транзакции
     */
    public abstract TransactionType getType();

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Transaction that = (Transaction) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Transaction{" +
                "id='" + id + '\'' +
                ", dateTime=" + dateTime +
                ", amount=" + amount +
                ", category='" + category + '\'' +
                ", description='" + description + '\'' +
                ", type=" + getType() +
                '}';
    }

    /**
     * Тип транзакции
     */
    public enum TransactionType {
        INCOME, EXPENSE
    }
}