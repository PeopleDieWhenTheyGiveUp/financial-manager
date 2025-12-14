package org.example.finance.ui;

import org.example.finance.models.*;
import org.example.finance.services.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner;

/**
 * Консольный интерфейс пользователя для финансового менеджера
 */
public class ConsoleUI {
    private final TransactionService transactionService;
    private final CategoryService categoryService;
    private final BudgetService budgetService;
    private final FinancialGoalService goalService;
    private final AnalyticsService analyticsService;
    private final FileService fileService;
    private final Scanner scanner;

    public ConsoleUI(TransactionService transactionService, CategoryService categoryService,
                     BudgetService budgetService, FinancialGoalService goalService,
                     AnalyticsService analyticsService, FileService fileService) {
        this.transactionService = transactionService;
        this.categoryService = categoryService;
        this.budgetService = budgetService;
        this.goalService = goalService;
        this.analyticsService = analyticsService;
        this.fileService = fileService;
        this.scanner = new Scanner(System.in);
    }

    /**
     * Запустить главное меню приложения
     */
    public void run() {
        System.out.println("=== Персональный Финансовый Менеджер ===");
        
        boolean running = true;
        while (running) {
            printMainMenu();
            int choice = getIntInput("Выберите действие: ");
            
            switch (choice) {
                case 1:
                    handleTransactionManagement();
                    break;
                case 2:
                    handleCategoryManagement();
                    break;
                case 3:
                    handleBudgetManagement();
                    break;
                case 4:
                    handleGoalManagement();
                    break;
                case 5:
                    handleAnalytics();
                    break;
                case 6:
                    handleDataExport();
                    break;
                case 0:
                    running = false;
                    System.out.println("Спасибо за использование Финансового Менеджера!");
                    break;
                default:
                    System.out.println("Неверный выбор. Пожалуйста, попробуйте снова.");
            }
        }
    }

    /**
     * Вывести главное меню
     */
    private void printMainMenu() {
        System.out.println("\n--- ГЛАВНОЕ МЕНЮ ---");
        System.out.println("1. Управление транзакциями");
        System.out.println("2. Управление категориями");
        System.out.println("3. Бюджетирование");
        System.out.println("4. Финансовые цели");
        System.out.println("5. Аналитика");
        System.out.println("6. Экспорт данных");
        System.out.println("0. Выход");
    }

    /**
     * Обработка управления транзакциями
     */
    private void handleTransactionManagement() {
        boolean running = true;
        while (running) {
            System.out.println("\n--- УПРАВЛЕНИЕ ТРАНЗАКЦИЯМИ ---");
            System.out.println("1. Добавить доход");
            System.out.println("2. Добавить расход");
            System.out.println("3. Просмотреть все транзакции");
            System.out.println("4. Поиск транзакций");
            System.out.println("5. Редактировать транзакцию");
            System.out.println("6. Удалить транзакцию");
            System.out.println("0. Назад");
            
            int choice = getIntInput("Выберите действие: ");
            
            switch (choice) {
                case 1:
                    addIncome();
                    break;
                case 2:
                    addExpense();
                    break;
                case 3:
                    viewAllTransactions();
                    break;
                case 4:
                    searchTransactions();
                    break;
                case 5:
                    editTransaction();
                    break;
                case 6:
                    deleteTransaction();
                    break;
                case 0:
                    running = false;
                    break;
                default:
                    System.out.println("Неверный выбор. Пожалуйста, попробуйте снова.");
            }
        }
    }

    /**
     * Добавить доход
     */
    private void addIncome() {
        System.out.println("\n--- ДОБАВИТЬ ДОХОД ---");
        
        try {
            BigDecimal amount = getBigDecimalInput("Введите сумму дохода: ");
            String category = getStringInput("Введите категорию дохода: ");
            String description = getStringInput("Введите описание дохода: ");
            
            // Проверяем валидность категории
            if (!categoryService.isCategoryValidForTransaction(category, Transaction.TransactionType.INCOME)) {
                System.out.println("Ошибка: Категория '" + category + "' не может использоваться для доходов.");
                return;
            }
            
            Income income = new Income(amount, category, description);
            if (transactionService.addIncome(income)) {
                System.out.println("Доход успешно добавлен!");
            } else {
                System.out.println("Ошибка при добавлении дохода.");
            }
        } catch (IllegalArgumentException e) {
            System.out.println("Ошибка: " + e.getMessage());
        }
    }

    /**
     * Добавить расход
     */
    private void addExpense() {
        System.out.println("\n--- ДОБАВИТЬ РАСХОД ---");
        
        try {
            BigDecimal amount = getBigDecimalInput("Введите сумму расхода: ");
            String category = getStringInput("Введите категорию расхода: ");
            String description = getStringInput("Введите описание расхода: ");
            
            // Проверяем валидность категории
            if (!categoryService.isCategoryValidForTransaction(category, Transaction.TransactionType.EXPENSE)) {
                System.out.println("Ошибка: Категория '" + category + "' не может использоваться для расходов.");
                return;
            }
            
            Expense expense = new Expense(amount, category, description);
            if (transactionService.addExpense(expense)) {
                System.out.println("Расход успешно добавлен!");
            } else {
                System.out.println("Ошибка при добавлении расхода.");
            }
        } catch (IllegalArgumentException e) {
            System.out.println("Ошибка: " + e.getMessage());
        }
    }

    /**
     * Просмотреть все транзакции
     */
    private void viewAllTransactions() {
        System.out.println("\n--- ВСЕ ТРАНЗАКЦИИ ---");
        
        List<Transaction> transactions = transactionService.getAllTransactions();
        if (transactions.isEmpty()) {
            System.out.println("Нет транзакций для отображения.");
            return;
        }
        
        // Сортировка по дате (новые первыми)
        List<Transaction> sortedTransactions = transactionService.getTransactionsSortedByDate(false);
        
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");
        for (Transaction transaction : sortedTransactions) {
            System.out.printf("[%s] %s: %.2f руб. (%s) - %s%n",
                    transaction.getDateTime().format(formatter),
                    transaction.getType() == Transaction.TransactionType.INCOME ? "Доход" : "Расход",
                    transaction.getAmount(),
                    transaction.getCategory(),
                    transaction.getDescription());
        }
    }

    /**
     * Поиск транзакций
     */
    private void searchTransactions() {
        System.out.println("\n--- ПОИСК ТРАНЗАКЦИЙ ---");
        System.out.println("1. По категории");
        System.out.println("2. По типу");
        System.out.println("3. По дате");
        System.out.println("4. По сумме");
        
        int choice = getIntInput("Выберите критерий поиска: ");
        List<Transaction> results = null;
        
        switch (choice) {
            case 1:
                String category = getStringInput("Введите категорию: ");
                results = transactionService.searchByCategory(category);
                break;
            case 2:
                System.out.println("1. Доходы");
                System.out.println("2. Расходы");
                int typeChoice = getIntInput("Выберите тип: ");
                Transaction.TransactionType type = typeChoice == 1 ? 
                    Transaction.TransactionType.INCOME : Transaction.TransactionType.EXPENSE;
                results = transactionService.searchByType(type);
                break;
            case 3:
                try {
                    LocalDate startDate = getDateInput("Введите начальную дату (dd.MM.yyyy): ");
                    LocalDate endDate = getDateInput("Введите конечную дату (dd.MM.yyyy): ");
                    results = transactionService.searchByDateRange(startDate, endDate);
                } catch (DateTimeParseException e) {
                    System.out.println("Ошибка: Неверный формат даты.");
                    return;
                }
                break;
            case 4:
                try {
                    BigDecimal minAmount = getBigDecimalInput("Введите минимальную сумму: ");
                    BigDecimal maxAmount = getBigDecimalInput("Введите максимальную сумму: ");
                    results = transactionService.searchByAmountRange(minAmount, maxAmount);
                } catch (NumberFormatException e) {
                    System.out.println("Ошибка: Неверный формат суммы.");
                    return;
                }
                break;
            default:
                System.out.println("Неверный выбор.");
                return;
        }
        
        if (results == null || results.isEmpty()) {
            System.out.println("Транзакции не найдены.");
            return;
        }
        
        System.out.println("Найдено транзакций: " + results.size());
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");
        for (Transaction transaction : results) {
            System.out.printf("[%s] %s: %.2f руб. (%s) - %s%n",
                    transaction.getDateTime().format(formatter),
                    transaction.getType() == Transaction.TransactionType.INCOME ? "Доход" : "Расход",
                    transaction.getAmount(),
                    transaction.getCategory(),
                    transaction.getDescription());
        }
    }

    /**
     * Редактировать транзакцию
     */
    private void editTransaction() {
        System.out.println("\n--- РЕДАКТИРОВАТЬ ТРАНЗАКЦИЮ ---");
        String id = getStringInput("Введите ID транзакции: ");
        
        Transaction transaction = transactionService.getTransactionById(id);
        if (transaction == null) {
            System.out.println("Транзакция с таким ID не найдена.");
            return;
        }
        
        try {
            System.out.printf("Текущая дата и время (%s): ", 
                transaction.getDateTime().format(DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm")));
            String dateTimeStr = getStringInput("Новая дата и время (пусто для оставления без изменений): ");
            LocalDateTime newDateTime = transaction.getDateTime();
            if (!dateTimeStr.isEmpty()) {
                newDateTime = LocalDateTime.parse(dateTimeStr, DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm"));
            }
            
            System.out.printf("Текущая сумма (%.2f): ", transaction.getAmount());
            String amountStr = getStringInput("Новая сумма (пусто для оставления без изменений): ");
            BigDecimal newAmount = transaction.getAmount();
            if (!amountStr.isEmpty()) {
                newAmount = new BigDecimal(amountStr);
            }
            
            System.out.printf("Текущая категория (%s): ", transaction.getCategory());
            String newCategory = getStringInput("Новая категория (пусто для оставления без изменений): ");
            if (newCategory.isEmpty()) {
                newCategory = transaction.getCategory();
            }
            
            System.out.printf("Текущее описание (%s): ", transaction.getDescription());
            String newDescription = getStringInput("Новое описание (пусто для оставления без изменений): ");
            if (newDescription.isEmpty()) {
                newDescription = transaction.getDescription();
            }
            
            if (transactionService.updateTransaction(id, newDateTime, newAmount, newCategory, newDescription)) {
                System.out.println("Транзакция успешно обновлена!");
            } else {
                System.out.println("Ошибка при обновлении транзакции.");
            }
        } catch (DateTimeParseException e) {
            System.out.println("Ошибка: Неверный формат даты и времени.");
        } catch (NumberFormatException e) {
            System.out.println("Ошибка: Неверный формат суммы.");
        } catch (IllegalArgumentException e) {
            System.out.println("Ошибка: " + e.getMessage());
        }
    }

    /**
     * Удалить транзакцию
     */
    private void deleteTransaction() {
        System.out.println("\n--- УДАЛИТЬ ТРАНЗАКЦИЮ ---");
        String id = getStringInput("Введите ID транзакции: ");
        
        Transaction transaction = transactionService.getTransactionById(id);
        if (transaction == null) {
            System.out.println("Транзакция с таким ID не найдена.");
            return;
        }
        
        System.out.printf("Вы уверены, что хотите удалить транзакцию [%s] %.2f руб.? (y/n): ",
                transaction.getType() == Transaction.TransactionType.INCOME ? "Доход" : "Расход",
                transaction.getAmount());
        
        String confirmation = getStringInput("");
        if ("y".equalsIgnoreCase(confirmation) || "yes".equalsIgnoreCase(confirmation) || 
            "д".equalsIgnoreCase(confirmation) || "да".equalsIgnoreCase(confirmation)) {
            if (transactionService.deleteTransaction(id)) {
                System.out.println("Транзакция успешно удалена!");
            } else {
                System.out.println("Ошибка при удалении транзакции.");
            }
        } else {
            System.out.println("Удаление отменено.");
        }
    }

    /**
     * Обработка управления категориями
     */
    private void handleCategoryManagement() {
        boolean running = true;
        while (running) {
            System.out.println("\n--- УПРАВЛЕНИЕ КАТЕГОРИЯМИ ---");
            System.out.println("1. Просмотреть все категории");
            System.out.println("2. Добавить категорию");
            System.out.println("3. Удалить категорию");
            System.out.println("0. Назад");
            
            int choice = getIntInput("Выберите действие: ");
            
            switch (choice) {
                case 1:
                    viewAllCategories();
                    break;
                case 2:
                    addCategory();
                    break;
                case 3:
                    deleteCategory();
                    break;
                case 0:
                    running = false;
                    break;
                default:
                    System.out.println("Неверный выбор. Пожалуйста, попробуйте снова.");
            }
        }
    }

    /**
     * Просмотреть все категории
     */
    private void viewAllCategories() {
        System.out.println("\n--- ВСЕ КАТЕГОРИИ ---");
        List<Category> categories = categoryService.getAllCategories();
        
        if (categories.isEmpty()) {
            System.out.println("Нет категорий для отображения.");
            return;
        }
        
        for (Category category : categories) {
            String allowedType = category.getAllowedTransactionType() != null ? 
                category.getAllowedTransactionType().toString() : "Любой";
            System.out.printf("- %s (%s)%n", category.getName(), allowedType);
            
            // Отображаем подкатегории
            if (!category.getSubcategories().isEmpty()) {
                for (Category subcategory : category.getSubcategories()) {
                    System.out.printf("  └─ %s%n", subcategory.getName());
                }
            }
        }
    }

    /**
     * Добавить категорию
     */
    private void addCategory() {
        System.out.println("\n--- ДОБАВИТЬ КАТЕГОРИЮ ---");
        String name = getStringInput("Введите название категории: ");
        String description = getStringInput("Введите описание категории: ");
        
        System.out.println("Выберите тип транзакций для категории:");
        System.out.println("1. Доход");
        System.out.println("2. Расход");
        System.out.println("3. Любой");
        int typeChoice = getIntInput("Ваш выбор: ");
        
        Transaction.TransactionType allowedType = null;
        switch (typeChoice) {
            case 1:
                allowedType = Transaction.TransactionType.INCOME;
                break;
            case 2:
                allowedType = Transaction.TransactionType.EXPENSE;
                break;
            case 3:
                allowedType = null;
                break;
            default:
                System.out.println("Неверный выбор. Установлен тип 'Любой'.");
        }
        
        Category category = new Category(name, description, allowedType);
        if (categoryService.addCategory(category)) {
            System.out.println("Категория успешно добавлена!");
        } else {
            System.out.println("Ошибка: Категория с таким названием уже существует.");
        }
    }

    /**
     * Удалить категорию
     */
    private void deleteCategory() {
        System.out.println("\n--- УДАЛИТЬ КАТЕГОРИЮ ---");
        String id = getStringInput("Введите ID категории: ");
        
        Category category = categoryService.getCategoryById(id);
        if (category == null) {
            System.out.println("Категория с таким ID не найдена.");
            return;
        }
        
        System.out.printf("Вы уверены, что хотите удалить категорию '%s'? (y/n): ", category.getName());
        String confirmation = getStringInput("");
        
        if ("y".equalsIgnoreCase(confirmation) || "yes".equalsIgnoreCase(confirmation) || 
            "д".equalsIgnoreCase(confirmation) || "да".equalsIgnoreCase(confirmation)) {
            if (categoryService.deleteCategory(id)) {
                System.out.println("Категория успешно удалена!");
            } else {
                System.out.println("Ошибка при удалении категории.");
            }
        } else {
            System.out.println("Удаление отменено.");
        }
    }

    /**
     * Обработка бюджетирования
     */
    private void handleBudgetManagement() {
        boolean running = true;
        while (running) {
            System.out.println("\n--- БЮДЖЕТИРОВАНИЕ ---");
            System.out.println("1. Создать бюджет");
            System.out.println("2. Просмотреть бюджеты");
            System.out.println("3. Обновить бюджет");
            System.out.println("4. Удалить бюджет");
            System.out.println("0. Назад");
            
            int choice = getIntInput("Выберите действие: ");
            
            switch (choice) {
                case 1:
                    createBudget();
                    break;
                case 2:
                    viewBudgets();
                    break;
                case 3:
                    updateBudget();
                    break;
                case 4:
                    deleteBudget();
                    break;
                case 0:
                    running = false;
                    break;
                default:
                    System.out.println("Неверный выбор. Пожалуйста, попробуйте снова.");
            }
        }
    }

    /**
     * Создать бюджет
     */
    private void createBudget() {
        System.out.println("\n--- СОЗДАТЬ БЮДЖЕТ ---");
        String name = getStringInput("Введите название бюджета: ");
        
        try {
            YearMonth period = getYearMonthInput("Введите период (MM.yyyy): ");
            String category = getStringInput("Введите категорию (оставьте пустым для общего бюджета): ");
            if (category.isEmpty()) {
                category = null;
            }
            
            BigDecimal amount = getBigDecimalInput("Введите сумму бюджета: ");
            
            Budget budget = budgetService.createBudget(name, period, category, amount);
            System.out.println("Бюджет успешно создан! ID: " + budget.getId());
        } catch (DateTimeParseException e) {
            System.out.println("Ошибка: Неверный формат периода.");
        }
    }

    /**
     * Просмотреть бюджеты
     */
    private void viewBudgets() {
        System.out.println("\n--- БЮДЖЕТЫ ---");
        List<Budget> budgets = budgetService.getAllBudgets();
        
        if (budgets.isEmpty()) {
            System.out.println("Нет бюджетов для отображения.");
            return;
        }
        
        // Обновляем потраченные суммы
        budgetService.updateAllBudgetsSpentAmount();
        
        for (Budget budget : budgets) {
            String category = budget.getCategory() != null ? budget.getCategory() : "Общий";
            System.out.printf("ID: %s%n", budget.getId());
            System.out.printf("Название: %s%n", budget.getName());
            System.out.printf("Период: %s%n", budget.getPeriod());
            System.out.printf("Категория: %s%n", category);
            System.out.printf("Бюджет: %.2f руб.%n", budget.getAmount());
            System.out.printf("Потрачено: %.2f руб.%n", budget.getSpentAmount());
            System.out.printf("Остаток: %.2f руб.%n", budget.getRemainingAmount());
            System.out.printf("Использовано: %.2f%%%n", budget.getUsagePercentage());
            
            if (budget.isOverBudget()) {
                System.out.println("ВНИМАНИЕ: Бюджет превышен!");
            }
            
            System.out.println("---");
        }
    }

    /**
     * Обновить бюджет
     */
    private void updateBudget() {
        System.out.println("\n--- ОБНОВИТЬ БЮДЖЕТ ---");
        String id = getStringInput("Введите ID бюджета: ");
        
        Budget budget = budgetService.getBudgetById(id);
        if (budget == null) {
            System.out.println("Бюджет с таким ID не найден.");
            return;
        }
        
        try {
            System.out.printf("Текущая сумма (%.2f): ", budget.getAmount());
            String amountStr = getStringInput("Новая сумма (пусто для оставления без изменений): ");
            
            if (!amountStr.isEmpty()) {
                BigDecimal newAmount = new BigDecimal(amountStr);
                if (budgetService.updateBudgetAmount(id, newAmount)) {
                    System.out.println("Бюджет успешно обновлен!");
                } else {
                    System.out.println("Ошибка при обновлении бюджета.");
                }
            } else {
                System.out.println("Сумма не изменена.");
            }
        } catch (NumberFormatException e) {
            System.out.println("Ошибка: Неверный формат суммы.");
        }
    }

    /**
     * Удалить бюджет
     */
    private void deleteBudget() {
        System.out.println("\n--- УДАЛИТЬ БЮДЖЕТ ---");
        String id = getStringInput("Введите ID бюджета: ");
        
        Budget budget = budgetService.getBudgetById(id);
        if (budget == null) {
            System.out.println("Бюджет с таким ID не найден.");
            return;
        }
        
        System.out.printf("Вы уверены, что хотите удалить бюджет '%s'? (y/n): ", budget.getName());
        String confirmation = getStringInput("");
        
        if ("y".equalsIgnoreCase(confirmation) || "yes".equalsIgnoreCase(confirmation) || 
            "д".equalsIgnoreCase(confirmation) || "да".equalsIgnoreCase(confirmation)) {
            if (budgetService.deleteBudget(id)) {
                System.out.println("Бюджет успешно удален!");
            } else {
                System.out.println("Ошибка при удалении бюджета.");
            }
        } else {
            System.out.println("Удаление отменено.");
        }
    }

    /**
     * Обработка финансовых целей
     */
    private void handleGoalManagement() {
        boolean running = true;
        while (running) {
            System.out.println("\n--- ФИНАНСОВЫЕ ЦЕЛИ ---");
            System.out.println("1. Создать цель");
            System.out.println("2. Просмотреть цели");
            System.out.println("3. Обновить цель");
            System.out.println("4. Добавить средства к цели");
            System.out.println("5. Удалить цель");
            System.out.println("0. Назад");
            
            int choice = getIntInput("Выберите действие: ");
            
            switch (choice) {
                case 1:
                    createGoal();
                    break;
                case 2:
                    viewGoals();
                    break;
                case 3:
                    updateGoal();
                    break;
                case 4:
                    addAmountToGoal();
                    break;
                case 5:
                    deleteGoal();
                    break;
                case 0:
                    running = false;
                    break;
                default:
                    System.out.println("Неверный выбор. Пожалуйста, попробуйте снова.");
            }
        }
    }

    /**
     * Создать финансовую цель
     */
    private void createGoal() {
        System.out.println("\n--- СОЗДАТЬ ФИНАНСОВУЮ ЦЕЛЬ ---");
        String name = getStringInput("Введите название цели: ");
        String description = getStringInput("Введите описание цели: ");
        
        try {
            BigDecimal targetAmount = getBigDecimalInput("Введите целевую сумму: ");
            LocalDate targetDate = getDateInput("Введите целевую дату (dd.MM.yyyy): ");
            
            FinancialGoal goal = goalService.createGoal(name, description, targetAmount, targetDate);
            System.out.println("Финансовая цель успешно создана! ID: " + goal.getId());
        } catch (DateTimeParseException e) {
            System.out.println("Ошибка: Неверный формат даты.");
        }
    }

    /**
     * Просмотреть финансовые цели
     */
    private void viewGoals() {
        System.out.println("\n--- ФИНАНСОВЫЕ ЦЕЛИ ---");
        List<FinancialGoal> goals = goalService.getAllGoals();
        
        if (goals.isEmpty()) {
            System.out.println("Нет финансовых целей для отображения.");
            return;
        }
        
        for (FinancialGoal goal : goals) {
            System.out.printf("ID: %s%n", goal.getId());
            System.out.printf("Название: %s%n", goal.getName());
            System.out.printf("Описание: %s%n", goal.getDescription());
            System.out.printf("Целевая сумма: %.2f руб.%n", goal.getTargetAmount());
            System.out.printf("Текущая сумма: %.2f руб.%n", goal.getCurrentAmount());
            System.out.printf("Прогресс: %.2f%%%n", goal.getProgressPercentage());
            System.out.printf("Целевая дата: %s%n", goal.getTargetDate().format(DateTimeFormatter.ofPattern("dd.MM.yyyy")));
            System.out.printf("Достигнута: %s%n", goal.isAchieved() ? "Да" : "Нет");
            
            if (goal.isAchieved()) {
                System.out.println("ПОЗДРАВЛЯЕМ! Цель достигнута!");
            }
            
            System.out.println("---");
        }
        
        // Проверяем уведомления
        List<String> notifications = goalService.getAchievementNotifications();
        if (!notifications.isEmpty()) {
            System.out.println("\n=== УВЕДОМЛЕНИЯ ===");
            for (String notification : notifications) {
                System.out.println(notification);
            }
        }
    }

    /**
     * Обновить финансовую цель
     */
    private void updateGoal() {
        System.out.println("\n--- ОБНОВИТЬ ФИНАНСОВУЮ ЦЕЛЬ ---");
        String id = getStringInput("Введите ID цели: ");
        
        FinancialGoal goal = goalService.getGoalById(id);
        if (goal == null) {
            System.out.println("Финансовая цель с таким ID не найдена.");
            return;
        }
        
        try {
            System.out.printf("Текущее название (%s): ", goal.getName());
            String newName = getStringInput("Новое название (пусто для оставления без изменений): ");
            if (newName.isEmpty()) newName = goal.getName();
            
            System.out.printf("Текущее описание (%s): ", goal.getDescription());
            String newDescription = getStringInput("Новое описание (пусто для оставления без изменений): ");
            if (newDescription.isEmpty()) newDescription = goal.getDescription();
            
            System.out.printf("Текущая целевая сумма (%.2f): ", goal.getTargetAmount());
            String targetAmountStr = getStringInput("Новая целевая сумма (пусто для оставления без изменений): ");
            BigDecimal newTargetAmount = goal.getTargetAmount();
            if (!targetAmountStr.isEmpty()) {
                newTargetAmount = new BigDecimal(targetAmountStr);
            }
            
            System.out.printf("Текущая целевая дата (%s): ", goal.getTargetDate().format(DateTimeFormatter.ofPattern("dd.MM.yyyy")));
            String targetDateStr = getStringInput("Новая целевая дата (dd.MM.yyyy, пусто для оставления без изменений): ");
            LocalDate newTargetDate = goal.getTargetDate();
            if (!targetDateStr.isEmpty()) {
                newTargetDate = LocalDate.parse(targetDateStr, DateTimeFormatter.ofPattern("dd.MM.yyyy"));
            }
            
            if (goalService.updateGoal(id, newName, newDescription, newTargetAmount, newTargetDate)) {
                System.out.println("Финансовая цель успешно обновлена!");
            } else {
                System.out.println("Ошибка при обновлении финансовой цели.");
            }
        } catch (DateTimeParseException e) {
            System.out.println("Ошибка: Неверный формат даты.");
        } catch (NumberFormatException e) {
            System.out.println("Ошибка: Неверный формат суммы.");
        }
    }

    /**
     * Добавить средства к цели
     */
    private void addAmountToGoal() {
        System.out.println("\n--- ДОБАВИТЬ СРЕДСТВА К ЦЕЛИ ---");
        String id = getStringInput("Введите ID цели: ");
        
        FinancialGoal goal = goalService.getGoalById(id);
        if (goal == null) {
            System.out.println("Финансовая цель с таким ID не найдена.");
            return;
        }
        
        try {
            BigDecimal amount = getBigDecimalInput("Введите сумму для добавления: ");
            
            if (goalService.addAmountToGoal(id, amount)) {
                System.out.printf("Средства успешно добавлены! Текущая сумма: %.2f руб.%n", goal.getCurrentAmount());
                
                if (goal.isAchieved()) {
                    System.out.println("ПОЗДРАВЛЯЕМ! Вы достигли своей цели!");
                }
            } else {
                System.out.println("Ошибка при добавлении средств к цели.");
            }
        } catch (NumberFormatException e) {
            System.out.println("Ошибка: Неверный формат суммы.");
        }
    }

    /**
     * Удалить финансовую цель
     */
    private void deleteGoal() {
        System.out.println("\n--- УДАЛИТЬ ФИНАНСОВУЮ ЦЕЛЬ ---");
        String id = getStringInput("Введите ID цели: ");
        
        FinancialGoal goal = goalService.getGoalById(id);
        if (goal == null) {
            System.out.println("Финансовая цель с таким ID не найдена.");
            return;
        }
        
        System.out.printf("Вы уверены, что хотите удалить цель '%s'? (y/n): ", goal.getName());
        String confirmation = getStringInput("");
        
        if ("y".equalsIgnoreCase(confirmation) || "yes".equalsIgnoreCase(confirmation) || 
            "д".equalsIgnoreCase(confirmation) || "да".equalsIgnoreCase(confirmation)) {
            if (goalService.deleteGoal(id)) {
                System.out.println("Финансовая цель успешно удалена!");
            } else {
                System.out.println("Ошибка при удалении финансовой цели.");
            }
        } else {
            System.out.println("Удаление отменено.");
        }
    }

    /**
     * Обработка аналитики
     */
    private void handleAnalytics() {
        boolean running = true;
        while (running) {
            System.out.println("\n--- АНАЛИТИКА ---");
            System.out.println("1. Баланс за период");
            System.out.println("2. Статистика по категориям");
            System.out.println("3. Средние расходы/доходы");
            System.out.println("0. Назад");
            
            int choice = getIntInput("Выберите действие: ");
            
            switch (choice) {
                case 1:
                    showBalance();
                    break;
                case 2:
                    showCategoryStatistics();
                    break;
                case 3:
                    showAverageValues();
                    break;
                case 0:
                    running = false;
                    break;
                default:
                    System.out.println("Неверный выбор. Пожалуйста, попробуйте снова.");
            }
        }
    }

    /**
     * Показать баланс за период
     */
    private void showBalance() {
        System.out.println("\n--- БАЛАНС ЗА ПЕРИОД ---");
        try {
            LocalDate startDate = getDateInput("Введите начальную дату (dd.MM.yyyy): ");
            LocalDate endDate = getDateInput("Введите конечную дату (dd.MM.yyyy): ");
            
            BigDecimal balance = analyticsService.getBalanceForPeriod(startDate, endDate);
            BigDecimal income = analyticsService.getTotalIncomeForPeriod(startDate, endDate);
            BigDecimal expenses = analyticsService.getTotalExpensesForPeriod(startDate, endDate);
            
            System.out.printf("Баланс за период с %s по %s:%n", 
                    startDate.format(DateTimeFormatter.ofPattern("dd.MM.yyyy")),
                    endDate.format(DateTimeFormatter.ofPattern("dd.MM.yyyy")));
            System.out.printf("Доходы: %.2f руб.%n", income);
            System.out.printf("Расходы: %.2f руб.%n", expenses);
            System.out.printf("Баланс: %.2f руб.%n", balance);
        } catch (DateTimeParseException e) {
            System.out.println("Ошибка: Неверный формат даты.");
        }
    }

    /**
     * Показать статистику по категориям
     */
    private void showCategoryStatistics() {
        System.out.println("\n--- СТАТИСТИКА ПО КАТЕГОРИЯМ ---");
        try {
            LocalDate startDate = getDateInput("Введите начальную дату (dd.MM.yyyy): ");
            LocalDate endDate = getDateInput("Введите конечную дату (dd.MM.yyyy): ");
            
            System.out.println("\n" + analyticsService.generateExpenseChart(startDate, endDate, 10));
        } catch (DateTimeParseException e) {
            System.out.println("Ошибка: Неверный формат даты.");
        }
    }

    /**
     * Показать средние значения расходов/доходов
     */
    private void showAverageValues() {
        System.out.println("\n--- СРЕДНИЕ РАСХОДЫ/ДОХОДЫ ---");
        try {
            LocalDate startDate = getDateInput("Введите начальную дату (dd.MM.yyyy): ");
            LocalDate endDate = getDateInput("Введите конечную дату (dd.MM.yyyy): ");
            
            BigDecimal avgExpense = analyticsService.getAverageDailyExpense(startDate, endDate);
            BigDecimal avgIncome = analyticsService.getAverageDailyIncome(startDate, endDate);
            
            System.out.printf("Средний ежедневный расход за период: %.2f руб.%n", avgExpense);
            System.out.printf("Средний ежедневный доход за период: %.2f руб.%n", avgIncome);
        } catch (DateTimeParseException e) {
            System.out.println("Ошибка: Неверный формат даты.");
        }
    }

    /**
     * Обработка экспорта данных
     */
    private void handleDataExport() {
        System.out.println("\n--- ЭКСПОРТ ДАННЫХ ---");
        String filename = getStringInput("Введите имя файла для экспорта (например, export.csv): ");
        
        if (filename.isEmpty()) {
            filename = "export.csv";
        }
        
        if (!filename.endsWith(".csv")) {
            filename += ".csv";
        }
        
        fileService.exportToCsv(filename);
        System.out.println("Данные успешно экспортированы в файл: " + filename);
    }

    /**
     * Получить целочисленный ввод от пользователя
     */
    private int getIntInput(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                String input = scanner.nextLine().trim();
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Ошибка: Введите корректное число.");
            }
        }
    }

    /**
     * Получить ввод строки от пользователя
     */
    private String getStringInput(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    /**
     * Получить ввод даты от пользователя
     */
    private LocalDate getDateInput(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                String input = scanner.nextLine().trim();
                return LocalDate.parse(input, DateTimeFormatter.ofPattern("dd.MM.yyyy"));
            } catch (DateTimeParseException e) {
                System.out.println("Ошибка: Введите дату в формате dd.MM.yyyy.");
            }
        }
    }

    /**
     * Получить ввод года и месяца от пользователя
     */
    private YearMonth getYearMonthInput(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                String input = scanner.nextLine().trim();
                String[] parts = input.split("\\.");
                if (parts.length != 2) {
                    throw new DateTimeParseException("Invalid format", input, 0);
                }
                int month = Integer.parseInt(parts[0]);
                int year = Integer.parseInt(parts[1]);
                return YearMonth.of(year, month);
            } catch (DateTimeParseException | NumberFormatException e) {
                System.out.println("Ошибка: Введите период в формате MM.yyyy.");
            }
        }
    }

    /**
     * Получить ввод суммы от пользователя
     */
    private BigDecimal getBigDecimalInput(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                String input = scanner.nextLine().trim();
                return new BigDecimal(input);
            } catch (NumberFormatException e) {
                System.out.println("Ошибка: Введите корректную сумму.");
            }
        }
    }
}