package org.example.finance.services;

import org.example.finance.models.Budget;
import org.example.finance.models.Transaction;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Сервис для управления бюджетами
 */
public class BudgetService {
    private final List<Budget> budgets;
    private final TransactionService transactionService;

    public BudgetService(TransactionService transactionService) {
        this.budgets = new ArrayList<>();
        this.transactionService = transactionService;
    }

    /**
     * Создать новый бюджет
     *
     * @param name     название бюджета
     * @param period   период бюджета
     * @param category категория бюджета (может быть null для общего бюджета)
     * @param amount   сумма бюджета
     * @return созданный бюджет
     */
    public Budget createBudget(String name, YearMonth period, String category, BigDecimal amount) {
        Budget budget = new Budget(name, period, category, amount);
        budgets.add(budget);
        return budget;
    }

    /**
     * Получить все бюджеты
     *
     * @return список всех бюджетов
     */
    public List<Budget> getAllBudgets() {
        return new ArrayList<>(budgets);
    }

    /**
     * Получить бюджет по идентификатору
     *
     * @param id идентификатор бюджета
     * @return бюджет или null, если не найден
     */
    public Budget getBudgetById(String id) {
        return budgets.stream()
                .filter(budget -> budget.getId().equals(id))
                .findFirst()
                .orElse(null);
    }

    /**
     * Получить бюджеты по периоду
     *
     * @param period период
     * @return список бюджетов за указанный период
     */
    public List<Budget> getBudgetsByPeriod(YearMonth period) {
        return budgets.stream()
                .filter(budget -> budget.getPeriod().equals(period))
                .collect(Collectors.toList());
    }

    /**
     * Получить бюджет по категории и периоду
     *
     * @param category категория
     * @param period   период
     * @return бюджет или null, если не найден
     */
    public Budget getBudgetByCategoryAndPeriod(String category, YearMonth period) {
        return budgets.stream()
                .filter(budget -> period.equals(budget.getPeriod()) && 
                                 category.equals(budget.getCategory()))
                .findFirst()
                .orElse(null);
    }

    /**
     * Обновить сумму бюджета
     *
     * @param id     идентификатор бюджета
     * @param amount новая сумма бюджета
     * @return true, если бюджет успешно обновлен
     */
    public boolean updateBudgetAmount(String id, BigDecimal amount) {
        Budget budget = getBudgetById(id);
        if (budget == null) {
            return false;
        }
        
        budget.setAmount(amount);
        return true;
    }

    /**
     * Удалить бюджет по идентификатору
     *
     * @param id идентификатор бюджета
     * @return true, если бюджет успешно удален
     */
    public boolean deleteBudget(String id) {
        return budgets.removeIf(budget -> budget.getId().equals(id));
    }

    /**
     * Обновить потраченную сумму в бюджете на основе транзакций
     *
     * @param budgetId идентификатор бюджета
     * @return true, если сумма успешно обновлена
     */
    public boolean updateSpentAmount(String budgetId) {
        Budget budget = getBudgetById(budgetId);
        if (budget == null) {
            return false;
        }

        // Определяем начальную и конечную даты периода бюджета
        LocalDate startDate = budget.getPeriod().atDay(1);
        LocalDate endDate = budget.getPeriod().atEndOfMonth();

        BigDecimal spentAmount;
        
        if (budget.getCategory() != null) {
            // Если бюджет по категории, считаем только расходы по этой категории
            spentAmount = transactionService.searchByCategory(budget.getCategory())
                    .stream()
                    .filter(transaction -> transaction.getType() == Transaction.TransactionType.EXPENSE)
                    .filter(transaction -> 
                            !transaction.getDateTime().toLocalDate().isBefore(startDate) && 
                            !transaction.getDateTime().toLocalDate().isAfter(endDate))
                    .map(Transaction::getAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
        } else {
            // Если общий бюджет, считаем все расходы
            spentAmount = transactionService.searchByDateRange(startDate, endDate)
                    .stream()
                    .filter(transaction -> transaction.getType() == Transaction.TransactionType.EXPENSE)
                    .map(Transaction::getAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
        }

        budget.setSpentAmount(spentAmount);
        return true;
    }

    /**
     * Обновить потраченные суммы во всех бюджетах
     */
    public void updateAllBudgetsSpentAmount() {
        for (Budget budget : budgets) {
            updateSpentAmount(budget.getId());
        }
    }

    /**
     * Получить список бюджетов, где превышено ограничение
     *
     * @return список бюджетов с превышением
     */
    public List<Budget> getOverBudgetBudgets() {
        return budgets.stream()
                .filter(Budget::isOverBudget)
                .collect(Collectors.toList());
    }

    /**
     * Получить прогноз по бюджету на конец месяца
     *
     * @param budgetId идентификатор бюджета
     * @return прогноз (положительное значение - остаток, отрицательное - перерасход)
     */
    public BigDecimal getBudgetForecast(String budgetId) {
        Budget budget = getBudgetById(budgetId);
        if (budget == null) {
            return BigDecimal.ZERO;
        }

        // Получаем текущую дату и дату окончания периода
        LocalDate today = LocalDate.now();
        LocalDate endDate = budget.getPeriod().atEndOfMonth();
        
        // Если период уже закончился, возвращаем разницу
        if (today.isAfter(endDate)) {
            return budget.getRemainingAmount();
        }
        
        // Считаем количество дней в периоде и прошедших дней
        int totalDays = endDate.getDayOfMonth();
        int passedDays = today.getDayOfMonth();
        
        // Если еще не начался период, возвращаем полную сумму бюджета
        if (passedDays == 0) {
            return budget.getAmount();
        }
        
        // Считаем средние ежедневные расходы
        BigDecimal dailyAverage = budget.getSpentAmount()
                .divide(BigDecimal.valueOf(passedDays), 2, BigDecimal.ROUND_HALF_UP);
        
        // Считаем прогнозируемые расходы до конца месяца
        BigDecimal projectedSpent = dailyAverage.multiply(BigDecimal.valueOf(totalDays));
        
        // Считаем прогноз (бюджет - прогнозируемые расходы)
        return budget.getAmount().subtract(projectedSpent);
    }
}