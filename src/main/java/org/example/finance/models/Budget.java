package org.example.finance.models;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.Objects;
import java.util.UUID;

/**
 * Класс, представляющий бюджет
 */
public class Budget {
    private String id;
    private String name;
    private YearMonth period;
    private String category;
    private BigDecimal amount;
    private BigDecimal spentAmount;

    /**
     * Конструктор бюджета
     *
     * @param name   название бюджета
     * @param period период бюджета
     * @param category категория бюджета (может быть null для общего бюджета)
     * @param amount сумма бюджета
     */
    public Budget(String name, YearMonth period, String category, BigDecimal amount) {
        this.id = UUID.randomUUID().toString();
        this.name = name;
        this.period = period;
        this.category = category;
        this.amount = amount;
        this.spentAmount = BigDecimal.ZERO;
    }

    /**
     * Получить уникальный идентификатор бюджета
     *
     * @return идентификатор бюджета
     */
    public String getId() {
        return id;
    }

    /**
     * Получить название бюджета
     *
     * @return название бюджета
     */
    public String getName() {
        return name;
    }

    /**
     * Установить название бюджета
     *
     * @param name название бюджета
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * Получить период бюджета
     *
     * @return период бюджета
     */
    public YearMonth getPeriod() {
        return period;
    }

    /**
     * Установить период бюджета
     *
     * @param period период бюджета
     */
    public void setPeriod(YearMonth period) {
        this.period = period;
    }

    /**
     * Получить категорию бюджета
     *
     * @return категория бюджета
     */
    public String getCategory() {
        return category;
    }

    /**
     * Установить категорию бюджета
     *
     * @param category категория бюджета
     */
    public void setCategory(String category) {
        this.category = category;
    }

    /**
     * Получить сумму бюджета
     *
     * @return сумма бюджета
     */
    public BigDecimal getAmount() {
        return amount;
    }

    /**
     * Установить сумму бюджета
     *
     * @param amount сумма бюджета
     */
    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    /**
     * Получить потраченную сумму
     *
     * @return потраченная сумма
     */
    public BigDecimal getSpentAmount() {
        return spentAmount;
    }

    /**
     * Установить потраченную сумму
     *
     * @param spentAmount потраченная сумма
     */
    public void setSpentAmount(BigDecimal spentAmount) {
        this.spentAmount = spentAmount;
    }

    /**
     * Добавить потраченную сумму
     *
     * @param amount сумма расхода
     */
    public void addSpentAmount(BigDecimal amount) {
        this.spentAmount = this.spentAmount.add(amount);
    }

    /**
     * Получить оставшуюся сумму в бюджете
     *
     * @return оставшаяся сумма
     */
    public BigDecimal getRemainingAmount() {
        return this.amount.subtract(this.spentAmount);
    }

    /**
     * Проверить, превышен ли бюджет
     *
     * @return true, если бюджет превышен
     */
    public boolean isOverBudget() {
        return this.spentAmount.compareTo(this.amount) > 0;
    }

    /**
     * Получить процент использования бюджета
     *
     * @return процент использования бюджета
     */
    public double getUsagePercentage() {
        if (amount.compareTo(BigDecimal.ZERO) == 0) {
            return 0;
        }
        return spentAmount.multiply(BigDecimal.valueOf(100))
                .divide(amount, 2, BigDecimal.ROUND_HALF_UP)
                .doubleValue();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Budget budget = (Budget) o;
        return Objects.equals(id, budget.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Budget{" +
                "id='" + id + '\'' +
                ", name='" + name + '\'' +
                ", period=" + period +
                ", category='" + category + '\'' +
                ", amount=" + amount +
                ", spentAmount=" + spentAmount +
                '}';
    }
}