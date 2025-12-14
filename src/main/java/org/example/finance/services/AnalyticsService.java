package org.example.finance.services;

import org.example.finance.models.Transaction;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Сервис для анализа финансовых данных
 */
public class AnalyticsService {
    private final TransactionService transactionService;

    public AnalyticsService(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    /**
     * Получить баланс за период (доходы минус расходы)
     *
     * @param startDate начальная дата периода
     * @param endDate   конечная дата периода
     * @return баланс за период
     */
    public BigDecimal getBalanceForPeriod(LocalDate startDate, LocalDate endDate) {
        return transactionService.getBalanceForPeriod(startDate, endDate);
    }

    /**
     * Получить общую сумму доходов за период
     *
     * @param startDate начальная дата периода
     * @param endDate   конечная дата периода
     * @return сумма доходов за период
     */
    public BigDecimal getTotalIncomeForPeriod(LocalDate startDate, LocalDate endDate) {
        return transactionService.searchByDateRange(startDate, endDate)
                .stream()
                .filter(transaction -> transaction.getType() == Transaction.TransactionType.INCOME)
                .map(Transaction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /**
     * Получить общую сумму расходов за период
     *
     * @param startDate начальная дата периода
     * @param endDate   конечная дата периода
     * @return сумма расходов за период
     */
    public BigDecimal getTotalExpensesForPeriod(LocalDate startDate, LocalDate endDate) {
        return transactionService.searchByDateRange(startDate, endDate)
                .stream()
                .filter(transaction -> transaction.getType() == Transaction.TransactionType.EXPENSE)
                .map(Transaction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /**
     * Получить категории с наибольшими расходами
     *
     * @param startDate начальная дата периода
     * @param endDate   конечная дата периода
     * @param limit     максимальное количество категорий в результате
     * @return список пар (категория, сумма расходов) отсортированный по убыванию суммы
     */
    public List<Map.Entry<String, BigDecimal>> getTopExpenseCategories(LocalDate startDate, LocalDate endDate, int limit) {
        Map<String, BigDecimal> categoryExpenses = transactionService.searchByDateRange(startDate, endDate)
                .stream()
                .filter(transaction -> transaction.getType() == Transaction.TransactionType.EXPENSE)
                .collect(Collectors.groupingBy(
                        Transaction::getCategory,
                        Collectors.reducing(BigDecimal.ZERO, Transaction::getAmount, BigDecimal::add)
                ));

        return categoryExpenses.entrySet()
                .stream()
                .sorted(Map.Entry.<String, BigDecimal>comparingByValue().reversed())
                .limit(limit)
                .collect(Collectors.toList());
    }

    /**
     * Получить категории с наибольшими доходами
     *
     * @param startDate начальная дата периода
     * @param endDate   конечная дата периода
     * @param limit     максимальное количество категорий в результате
     * @return список пар (категория, сумма доходов) отсортированный по убыванию суммы
     */
    public List<Map.Entry<String, BigDecimal>> getTopIncomeCategories(LocalDate startDate, LocalDate endDate, int limit) {
        Map<String, BigDecimal> categoryIncomes = transactionService.searchByDateRange(startDate, endDate)
                .stream()
                .filter(transaction -> transaction.getType() == Transaction.TransactionType.INCOME)
                .collect(Collectors.groupingBy(
                        Transaction::getCategory,
                        Collectors.reducing(BigDecimal.ZERO, Transaction::getAmount, BigDecimal::add)
                ));

        return categoryIncomes.entrySet()
                .stream()
                .sorted(Map.Entry.<String, BigDecimal>comparingByValue().reversed())
                .limit(limit)
                .collect(Collectors.toList());
    }

    /**
     * Создать текстовую "диаграмму" для топ-N категорий по расходам
     *
     * @param startDate начальная дата периода
     * @param endDate   конечная дата периода
     * @param limit     максимальное количество категорий в диаграмме
     * @return строковое представление диаграммы
     */
    public String generateExpenseChart(LocalDate startDate, LocalDate endDate, int limit) {
        List<Map.Entry<String, BigDecimal>> topCategories = getTopExpenseCategories(startDate, endDate, limit);
        
        if (topCategories.isEmpty()) {
            return "Нет данных для отображения";
        }
        
        // Находим максимальное значение для масштабирования
        BigDecimal maxValue = topCategories.get(0).getValue();
        int maxBarLength = 50; // Максимальная длина полосы в символах
        
        StringBuilder chart = new StringBuilder();
        chart.append("Топ-").append(limit).append(" категорий расходов:\n");
        chart.append("========================\n");
        
        for (Map.Entry<String, BigDecimal> entry : topCategories) {
            String category = entry.getKey();
            BigDecimal value = entry.getValue();
            
            // Вычисляем длину полосы пропорционально значению
            int barLength = maxValue.compareTo(BigDecimal.ZERO) > 0 ?
                    value.multiply(BigDecimal.valueOf(maxBarLength))
                         .divide(maxValue, 0, BigDecimal.ROUND_HALF_UP)
                         .intValue() : 0;
            
            // Создаем строку с полосой
            String bar = "█".repeat(Math.max(0, barLength));
            
            chart.append(String.format("%-15s | %s (%s руб.)\n", 
                    category.length() > 15 ? category.substring(0, 15) : category,
                    bar, 
                    value));
        }
        
        return chart.toString();
    }

    /**
     * Получить средний ежедневный расход за период
     *
     * @param startDate начальная дата периода
     * @param endDate   конечная дата периода
     * @return средний ежедневный расход
     */
    public BigDecimal getAverageDailyExpense(LocalDate startDate, LocalDate endDate) {
        BigDecimal totalExpenses = getTotalExpensesForPeriod(startDate, endDate);
        long daysBetween = java.time.temporal.ChronoUnit.DAYS.between(startDate, endDate) + 1; // +1 чтобы включить обе даты
        
        if (daysBetween <= 0) {
            return BigDecimal.ZERO;
        }
        
        return totalExpenses.divide(BigDecimal.valueOf(daysBetween), 2, BigDecimal.ROUND_HALF_UP);
    }

    /**
     * Получить средний ежедневный доход за период
     *
     * @param startDate начальная дата периода
     * @param endDate   конечная дата периода
     * @return средний ежедневный доход
     */
    public BigDecimal getAverageDailyIncome(LocalDate startDate, LocalDate endDate) {
        BigDecimal totalIncome = getTotalIncomeForPeriod(startDate, endDate);
        long daysBetween = java.time.temporal.ChronoUnit.DAYS.between(startDate, endDate) + 1; // +1 чтобы включить обе даты
        
        if (daysBetween <= 0) {
            return BigDecimal.ZERO;
        }
        
        return totalIncome.divide(BigDecimal.valueOf(daysBetween), 2, BigDecimal.ROUND_HALF_UP);
    }
}