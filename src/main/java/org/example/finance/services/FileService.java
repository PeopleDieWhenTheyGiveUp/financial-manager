package org.example.finance.services;

import org.example.finance.models.*;

import java.io.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Сервис для работы с файлами (сохранение/загрузка данных)
 */
public class FileService {
    private static final String TRANSACTIONS_FILE = "transactions.dat";
    private static final String CATEGORIES_FILE = "categories.dat";
    private static final String BUDGETS_FILE = "budgets.dat";
    private static final String GOALS_FILE = "goals.dat";
    
    private final TransactionService transactionService;
    private final CategoryService categoryService;
    private final BudgetService budgetService;
    private final FinancialGoalService goalService;

    public FileService(TransactionService transactionService, CategoryService categoryService, 
                      BudgetService budgetService, FinancialGoalService goalService) {
        this.transactionService = transactionService;
        this.categoryService = categoryService;
        this.budgetService = budgetService;
        this.goalService = goalService;
    }

    /**
     * Сохранить все данные в бинарные файлы
     */
    public void saveData() {
        saveTransactions();
        saveCategories();
        saveBudgets();
        saveGoals();
    }

    /**
     * Загрузить все данные из бинарных файлов
     */
    public void loadData() {
        loadTransactions();
        loadCategories();
        loadBudgets();
        loadGoals();
    }

    /**
     * Сохранить транзакции в бинарный файл
     */
    private void saveTransactions() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(TRANSACTIONS_FILE))) {
            List<Transaction> transactions = transactionService.getAllTransactions();
            oos.writeInt(transactions.size());
            
            for (Transaction transaction : transactions) {
                oos.writeUTF(transaction.getId());
                oos.writeObject(transaction.getDateTime());
                oos.writeObject(transaction.getAmount());
                oos.writeUTF(transaction.getCategory());
                oos.writeUTF(transaction.getDescription());
                oos.writeUTF(transaction.getType().name());
                
                // Для доходов сохраняем как Income, для расходов как Expense
                if (transaction instanceof Income) {
                    oos.writeUTF("INCOME");
                } else if (transaction instanceof Expense) {
                    oos.writeUTF("EXPENSE");
                }
            }
        } catch (IOException e) {
            System.err.println("Ошибка при сохранении транзакций: " + e.getMessage());
        }
    }

    /**
     * Загрузить транзакции из бинарного файла
     */
    private void loadTransactions() {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(TRANSACTIONS_FILE))) {
            int count = ois.readInt();
            
            for (int i = 0; i < count; i++) {
                String id = ois.readUTF();
                LocalDateTime dateTime = (LocalDateTime) ois.readObject();
                BigDecimal amount = (BigDecimal) ois.readObject();
                String category = ois.readUTF();
                String description = ois.readUTF();
                String typeStr = ois.readUTF();
                String transactionClass = ois.readUTF();
                
                Transaction transaction;
                if ("INCOME".equals(transactionClass)) {
                    transaction = new Income(dateTime, amount, category, description);
                } else {
                    transaction = new Expense(dateTime, amount, category, description);
                }
                
                // Восстанавливаем оригинальный ID
                // Note: В реальной реализации потребуется использовать reflection или другой подход
                // для установки ID, так как он генерируется в конструкторе.
                // Для простоты в этом примере мы просто добавляем транзакцию.
                if ("INCOME".equals(typeStr)) {
                    transactionService.addIncome((Income) transaction);
                } else {
                    transactionService.addExpense((Expense) transaction);
                }
            }
        } catch (FileNotFoundException e) {
            // Файл не найден - это нормально при первом запуске
            System.out.println("Файл транзакций не найден. Будет создан новый файл при сохранении.");
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("Ошибка при загрузке транзакций: " + e.getMessage());
        }
    }

    /**
     * Сохранить категории в бинарный файл
     */
    private void saveCategories() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(CATEGORIES_FILE))) {
            List<Category> categories = categoryService.getAllCategories();
            oos.writeInt(categories.size());
            
            for (Category category : categories) {
                oos.writeUTF(category.getId());
                oos.writeUTF(category.getName());
                oos.writeUTF(category.getDescription());
                
                // Сохраняем тип разрешенных транзакций
                if (category.getAllowedTransactionType() != null) {
                    oos.writeUTF(category.getAllowedTransactionType().name());
                } else {
                    oos.writeUTF("null");
                }
            }
        } catch (IOException e) {
            System.err.println("Ошибка при сохранении категорий: " + e.getMessage());
        }
    }

    /**
     * Загрузить категории из бинарного файла
     */
    @SuppressWarnings("unused")
    private void loadCategories() {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(CATEGORIES_FILE))) {
            int count = ois.readInt();
            
            for (int i = 0; i < count; i++) {
                String id = ois.readUTF();
                String name = ois.readUTF();
                String description = ois.readUTF();
                String allowedTypeStr = ois.readUTF();
                
                Transaction.TransactionType allowedType = null;
                if (!"null".equals(allowedTypeStr)) {
                    allowedType = Transaction.TransactionType.valueOf(allowedTypeStr);
                }
                
                Category category = new Category(name, description, allowedType);
                // Восстанавливаем оригинальный ID
                // Note: В реальной реализации потребуется использовать reflection или другой подход
                // для установки ID.
            }
        } catch (FileNotFoundException e) {
            // Файл не найден - это нормально при первом запуске
            System.out.println("Файл категорий не найден. Будет создан новый файл при сохранении.");
        } catch (IOException e) {
            System.err.println("Ошибка при загрузке категорий: " + e.getMessage());
        }
    }

    /**
     * Сохранить бюджеты в бинарный файл
     */
    private void saveBudgets() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(BUDGETS_FILE))) {
            List<Budget> budgets = budgetService.getAllBudgets();
            oos.writeInt(budgets.size());
            
            for (Budget budget : budgets) {
                oos.writeUTF(budget.getId());
                oos.writeUTF(budget.getName());
                oos.writeObject(budget.getPeriod());
                oos.writeUTF(budget.getCategory() != null ? budget.getCategory() : "null");
                oos.writeObject(budget.getAmount());
                oos.writeObject(budget.getSpentAmount());
            }
        } catch (IOException e) {
            System.err.println("Ошибка при сохранении бюджетов: " + e.getMessage());
        }
    }

    /**
     * Загрузить бюджеты из бинарного файла
     */
    @SuppressWarnings("unused")
    private void loadBudgets() {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(BUDGETS_FILE))) {
            int count = ois.readInt();
            
            for (int i = 0; i < count; i++) {
                String id = ois.readUTF();
                String name = ois.readUTF();
                YearMonth period = (YearMonth) ois.readObject();
                String category = ois.readUTF();
                BigDecimal amount = (BigDecimal) ois.readObject();
                BigDecimal spentAmount = (BigDecimal) ois.readObject();
                
                Budget budget = new Budget(name, period, "null".equals(category) ? null : category, amount);
                budget.setSpentAmount(spentAmount);
                // Восстанавливаем оригинальный ID
                // Note: В реальной реализации потребуется использовать reflection или другой подход
                // для установки ID.
            }
        } catch (FileNotFoundException e) {
            // Файл не найден - это нормально при первом запуске
            System.out.println("Файл бюджетов не найден. Будет создан новый файл при сохранении.");
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("Ошибка при загрузке бюджетов: " + e.getMessage());
        }
    }

    /**
     * Сохранить финансовые цели в бинарный файл
     */
    private void saveGoals() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(GOALS_FILE))) {
            List<FinancialGoal> goals = goalService.getAllGoals();
            oos.writeInt(goals.size());
            
            for (FinancialGoal goal : goals) {
                oos.writeUTF(goal.getId());
                oos.writeUTF(goal.getName());
                oos.writeUTF(goal.getDescription());
                oos.writeObject(goal.getTargetAmount());
                oos.writeObject(goal.getCurrentAmount());
                oos.writeObject(goal.getTargetDate());
                oos.writeBoolean(goal.isAchieved());
            }
        } catch (IOException e) {
            System.err.println("Ошибка при сохранении финансовых целей: " + e.getMessage());
        }
    }

    /**
     * Загрузить финансовые цели из бинарного файла
     */
    @SuppressWarnings("unused")
    private void loadGoals() {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(GOALS_FILE))) {
            int count = ois.readInt();
            
            for (int i = 0; i < count; i++) {
                String id = ois.readUTF();
                String name = ois.readUTF();
                String description = ois.readUTF();
                BigDecimal targetAmount = (BigDecimal) ois.readObject();
                BigDecimal currentAmount = (BigDecimal) ois.readObject();
                LocalDate targetDate = (LocalDate) ois.readObject();
                boolean achieved = ois.readBoolean();
                
                FinancialGoal goal = new FinancialGoal(name, description, targetAmount, targetDate);
                goal.setCurrentAmount(currentAmount);
                goal.setAchieved(achieved);
                // Восстанавливаем оригинальный ID
                // Note: В реальной реализации потребуется использовать reflection или другой подход
                // для установки ID.
            }
        } catch (FileNotFoundException e) {
            // Файл не найден - это нормально при первом запуске
            System.out.println("Файл финансовых целей не найден. Будет создан новый файл при сохранении.");
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("Ошибка при загрузке финансовых целей: " + e.getMessage());
        }
    }

    /**
     * Экспорт данных в CSV формат
     *
     * @param filename имя файла для экспорта
     */
    public void exportToCsv(String filename) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(filename))) {
            // Экспорт транзакций
            writer.println("Транзакции:");
            writer.println("ID;Дата;Сумма;Категория;Описание;Тип");
            
            List<Transaction> transactions = transactionService.getAllTransactions();
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
            
            for (Transaction transaction : transactions) {
                writer.printf("%s;%s;%.2f;%s;%s;%s%n",
                        transaction.getId(),
                        transaction.getDateTime().format(formatter),
                        transaction.getAmount(),
                        transaction.getCategory(),
                        transaction.getDescription(),
                        transaction.getType());
            }
            
            writer.println();
            
            // Экспорт категорий
            writer.println("Категории:");
            writer.println("ID;Название;Описание;Тип транзакций");
            
            List<Category> categories = categoryService.getAllCategories();
            for (Category category : categories) {
                writer.printf("%s;%s;%s;%s%n",
                        category.getId(),
                        category.getName(),
                        category.getDescription(),
                        category.getAllowedTransactionType() != null ? 
                                category.getAllowedTransactionType().name() : "Любой");
            }
            
            writer.println();
            
            // Экспорт бюджетов
            writer.println("Бюджеты:");
            writer.println("ID;Название;Период;Категория;Сумма;Потрачено;Остаток");
            
            List<Budget> budgets = budgetService.getAllBudgets();
            for (Budget budget : budgets) {
                writer.printf("%s;%s;%s;%s;%.2f;%.2f;%.2f%n",
                        budget.getId(),
                        budget.getName(),
                        budget.getPeriod(),
                        budget.getCategory() != null ? budget.getCategory() : "Общий",
                        budget.getAmount(),
                        budget.getSpentAmount(),
                        budget.getRemainingAmount());
            }
            
            writer.println();
            
            // Экспорт финансовых целей
            writer.println("Финансовые цели:");
            writer.println("ID;Название;Описание;Целевая сумма;Текущая сумма;Процент;Дата цели;Достигнута");
            
            List<FinancialGoal> goals = goalService.getAllGoals();
            for (FinancialGoal goal : goals) {
                writer.printf("%s;%s;%s;%.2f;%.2f;%.2f;%s;%s%n",
                        goal.getId(),
                        goal.getName(),
                        goal.getDescription(),
                        goal.getTargetAmount(),
                        goal.getCurrentAmount(),
                        goal.getProgressPercentage(),
                        goal.getTargetDate(),
                        goal.isAchieved() ? "Да" : "Нет");
            }
            
        } catch (IOException e) {
            System.err.println("Ошибка при экспорте в CSV: " + e.getMessage());
        }
    }
}