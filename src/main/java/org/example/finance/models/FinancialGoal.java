package org.example.finance.models;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;

/**
 * Класс, представляющий финансовую цель
 */
public class FinancialGoal {
    private String id;
    private String name;
    private String description;
    private BigDecimal targetAmount;
    private BigDecimal currentAmount;
    private LocalDate targetDate;
    private boolean achieved;

    /**
     * Конструктор финансовой цели
     *
     * @param name         название цели
     * @param description  описание цели
     * @param targetAmount целевая сумма
     * @param targetDate   целевая дата достижения
     */
    public FinancialGoal(String name, String description, BigDecimal targetAmount, LocalDate targetDate) {
        this.id = UUID.randomUUID().toString();
        this.name = name;
        this.description = description;
        this.targetAmount = targetAmount;
        this.currentAmount = BigDecimal.ZERO;
        this.targetDate = targetDate;
        this.achieved = false;
    }

    /**
     * Получить уникальный идентификатор цели
     *
     * @return идентификатор цели
     */
    public String getId() {
        return id;
    }

    /**
     * Получить название цели
     *
     * @return название цели
     */
    public String getName() {
        return name;
    }

    /**
     * Установить название цели
     *
     * @param name название цели
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * Получить описание цели
     *
     * @return описание цели
     */
    public String getDescription() {
        return description;
    }

    /**
     * Установить описание цели
     *
     * @param description описание цели
     */
    public void setDescription(String description) {
        this.description = description;
    }

    /**
     * Получить целевую сумму
     *
     * @return целевая сумма
     */
    public BigDecimal getTargetAmount() {
        return targetAmount;
    }

    /**
     * Установить целевую сумму
     *
     * @param targetAmount целевая сумма
     */
    public void setTargetAmount(BigDecimal targetAmount) {
        this.targetAmount = targetAmount;
    }

    /**
     * Получить текущую накопленную сумму
     *
     * @return текущая сумма
     */
    public BigDecimal getCurrentAmount() {
        return currentAmount;
    }

    /**
     * Установить текущую накопленную сумму
     *
     * @param currentAmount текущая сумма
     */
    public void setCurrentAmount(BigDecimal currentAmount) {
        this.currentAmount = currentAmount;
        checkAchievement();
    }

    /**
     * Добавить сумму к текущей накопленной сумме
     *
     * @param amount добавляемая сумма
     */
    public void addAmount(BigDecimal amount) {
        this.currentAmount = this.currentAmount.add(amount);
        checkAchievement();
    }

    /**
     * Получить целевую дату достижения
     *
     * @return целевая дата
     */
    public LocalDate getTargetDate() {
        return targetDate;
    }

    /**
     * Установить целевую дату достижения
     *
     * @param targetDate целевая дата
     */
    public void setTargetDate(LocalDate targetDate) {
        this.targetDate = targetDate;
    }

    /**
     * Проверить, достигнута ли цель
     *
     * @return true, если цель достигнута
     */
    public boolean isAchieved() {
        return achieved;
    }

    /**
     * Установить статус достижения цели
     *
     * @param achieved статус достижения
     */
    public void setAchieved(boolean achieved) {
        this.achieved = achieved;
    }

    /**
     * Получить процент выполнения цели
     *
     * @return процент выполнения
     */
    public double getProgressPercentage() {
        if (targetAmount.compareTo(BigDecimal.ZERO) == 0) {
            return 0;
        }
        return currentAmount.multiply(BigDecimal.valueOf(100))
                .divide(targetAmount, 2, BigDecimal.ROUND_HALF_UP)
                .doubleValue();
    }

    /**
     * Проверить достижение цели и установить соответствующий статус
     */
    private void checkAchievement() {
        if (currentAmount.compareTo(targetAmount) >= 0) {
            this.achieved = true;
        }
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        FinancialGoal that = (FinancialGoal) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "FinancialGoal{" +
                "id='" + id + '\'' +
                ", name='" + name + '\'' +
                ", description='" + description + '\'' +
                ", targetAmount=" + targetAmount +
                ", currentAmount=" + currentAmount +
                ", targetDate=" + targetDate +
                ", achieved=" + achieved +
                '}';
    }
}