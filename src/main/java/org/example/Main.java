package org.example;

import org.example.finance.services.*;
import org.example.finance.ui.ConsoleUI;

public class Main {
    public static void main(String[] args) {
        // Создание сервисов
        TransactionService transactionService = new TransactionService();
        CategoryService categoryService = new CategoryService();
        BudgetService budgetService = new BudgetService(transactionService);
        FinancialGoalService goalService = new FinancialGoalService();
        AnalyticsService analyticsService = new AnalyticsService(transactionService);
        FileService fileService = new FileService(transactionService, categoryService, budgetService, goalService);
        
        // Создание консольного интерфейса
        ConsoleUI consoleUI = new ConsoleUI(transactionService, categoryService, budgetService, goalService, analyticsService, fileService);
        
        // Загрузка данных при запуске
        fileService.loadData();
        
        // Запуск консольного интерфейса
        consoleUI.run();
        
        // Сохранение данных при выходе
        fileService.saveData();
        
        System.out.println("Программа завершена.");
    }
}