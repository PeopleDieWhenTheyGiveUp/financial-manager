package org.example.finance.services;

import org.example.finance.models.Expense;
import org.example.finance.models.Income;
import org.example.finance.models.Transaction;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Сервис для управления транзакциями
 */
public class TransactionService {
    private final List<Transaction> transactions;

    public TransactionService() {
        this.transactions = new ArrayList<>();
    }

    /**
     * Добавить доход
     *
     * @param income доход для добавления
     * @return true, если доход успешно добавлен
     */
    public boolean addIncome(Income income) {
        if (income.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Сумма дохода должна быть положительной");
        }
        
        if (income.getDateTime().isAfter(LocalDateTime.now())) {
            throw new IllegalArgumentException("Дата дохода не может быть в будущем");
        }
        
        return transactions.add(income);
    }

    /**
     * Добавить расход
     *
     * @param expense расход для добавления
     * @return true, если расход успешно добавлен
     */
    public boolean addExpense(Expense expense) {
        if (expense.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Сумма расхода должна быть положительной");
        }
        
        if (expense.getDateTime().isAfter(LocalDateTime.now())) {
            throw new IllegalArgumentException("Дата расхода не может быть в будущем");
        }
        
        return transactions.add(expense);
    }

    /**
     * Получить все транзакции
     *
     * @return список всех транзакций
     */
    public List<Transaction> getAllTransactions() {
        return new ArrayList<>(transactions);
    }

    /**
     * Получить все транзакции, отсортированные по дате
     *
     * @param ascending порядок сортировки (true - по возрастанию, false - по убыванию)
     * @return отсортированный список транзакций
     */
    public List<Transaction> getTransactionsSortedByDate(boolean ascending) {
        return transactions.stream()
                .sorted(ascending ? 
                        Comparator.comparing(Transaction::getDateTime) : 
                        Comparator.comparing(Transaction::getDateTime).reversed())
                .collect(Collectors.toList());
    }

    /**
     * Получить все транзакции, отсортированные по сумме
     *
     * @param ascending порядок сортировки (true - по возрастанию, false - по убыванию)
     * @return отсортированный список транзакций
     */
    public List<Transaction> getTransactionsSortedByAmount(boolean ascending) {
        return transactions.stream()
                .sorted(ascending ? 
                        Comparator.comparing(Transaction::getAmount) : 
                        Comparator.comparing(Transaction::getAmount).reversed())
                .collect(Collectors.toList());
    }

    /**
     * Получить транзакцию по идентификатору
     *
     * @param id идентификатор транзакции
     * @return транзакция или null, если не найдена
     */
    public Transaction getTransactionById(String id) {
        return transactions.stream()
                .filter(transaction -> transaction.getId().equals(id))
                .findFirst()
                .orElse(null);
    }

    /**
     * Обновить транзакцию
     *
     * @param id          идентификатор транзакции
     * @param dateTime    новая дата и время
     * @param amount      новая сумма
     * @param category    новая категория
     * @param description новое описание
     * @return true, если транзакция успешно обновлена
     */
    public boolean updateTransaction(String id, LocalDateTime dateTime, BigDecimal amount, String category, String description) {
        Transaction transaction = getTransactionById(id);
        if (transaction == null) {
            return false;
        }

        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Сумма должна быть положительной");
        }

        if (dateTime.isAfter(LocalDateTime.now())) {
            throw new IllegalArgumentException("Дата не может быть в будущем");
        }

        transaction.setDateTime(dateTime);
        transaction.setAmount(amount);
        transaction.setCategory(category);
        transaction.setDescription(description);
        
        return true;
    }

    /**
     * Удалить транзакцию по идентификатору
     *
     * @param id идентификатор транзакции
     * @return true, если транзакция успешно удалена
     */
    public boolean deleteTransaction(String id) {
        return transactions.removeIf(transaction -> transaction.getId().equals(id));
    }

    /**
     * Поиск транзакций по категории
     *
     * @param category категория для поиска
     * @return список транзакций с указанной категорией
     */
    public List<Transaction> searchByCategory(String category) {
        return transactions.stream()
                .filter(transaction -> transaction.getCategory().equals(category))
                .collect(Collectors.toList());
    }

    /**
     * Поиск транзакций по типу
     *
     * @param type тип транзакции для поиска
     * @return список транзакций указанного типа
     */
    public List<Transaction> searchByType(Transaction.TransactionType type) {
        return transactions.stream()
                .filter(transaction -> transaction.getType() == type)
                .collect(Collectors.toList());
    }

    /**
     * Поиск транзакций по диапазону дат
     *
     * @param startDate начальная дата
     * @param endDate   конечная дата
     * @return список транзакций в указанном диапазоне дат
     */
    public List<Transaction> searchByDateRange(LocalDate startDate, LocalDate endDate) {
        return transactions.stream()
                .filter(transaction -> 
                        !transaction.getDateTime().toLocalDate().isBefore(startDate) && 
                        !transaction.getDateTime().toLocalDate().isAfter(endDate))
                .collect(Collectors.toList());
    }

    /**
     * Поиск транзакций по диапазону суммы
     *
     * @param minAmount минимальная сумма
     * @param maxAmount максимальная сумма
     * @return список транзакций в указанном диапазоне сумм
     */
    public List<Transaction> searchByAmountRange(BigDecimal minAmount, BigDecimal maxAmount) {
        return transactions.stream()
                .filter(transaction -> 
                        transaction.getAmount().compareTo(minAmount) >= 0 && 
                        transaction.getAmount().compareTo(maxAmount) <= 0)
                .collect(Collectors.toList());
    }

    /**
     * Получить баланс за указанный период
     *
     * @param startDate начальная дата периода
     * @param endDate   конечная дата периода
     * @return баланс за период (доходы минус расходы)
     */
    public BigDecimal getBalanceForPeriod(LocalDate startDate, LocalDate endDate) {
        List<Transaction> periodTransactions = searchByDateRange(startDate, endDate);
        
        BigDecimal totalIncome = periodTransactions.stream()
                .filter(transaction -> transaction.getType() == Transaction.TransactionType.INCOME)
                .map(Transaction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
                
        BigDecimal totalExpense = periodTransactions.stream()
                .filter(transaction -> transaction.getType() == Transaction.TransactionType.EXPENSE)
                .map(Transaction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
                
        return totalIncome.subtract(totalExpense);
    }
}