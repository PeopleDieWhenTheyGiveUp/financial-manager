package org.example.finance.services;

import org.example.finance.models.Category;
import org.example.finance.models.Transaction;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Сервис для управления категориями
 */
public class CategoryService {
    private final List<Category> categories;

    public CategoryService() {
        this.categories = new ArrayList<>();
        initializeDefaultCategories();
    }

    /**
     * Инициализация предопределенных категорий
     */
    private void initializeDefaultCategories() {
        // Основные категории доходов
        Category salary = new Category("Зарплата", "Заработная плата", Transaction.TransactionType.INCOME);
        Category freelance = new Category("Фриланс", "Доход от фриланса", Transaction.TransactionType.INCOME);
        Category investment = new Category("Инвестиции", "Доход от инвестиций", Transaction.TransactionType.INCOME);
        
        categories.add(salary);
        categories.add(freelance);
        categories.add(investment);
        
        // Основные категории расходов
        Category food = new Category("Еда", "Расходы на еду", Transaction.TransactionType.EXPENSE);
        Category transport = new Category("Транспорт", "Расходы на транспорт", Transaction.TransactionType.EXPENSE);
        Category housing = new Category("Жилье", "Расходы на жилье", Transaction.TransactionType.EXPENSE);
        Category entertainment = new Category("Развлечения", "Расходы на развлечения", Transaction.TransactionType.EXPENSE);
        Category health = new Category("Здоровье", "Расходы на здоровье", Transaction.TransactionType.EXPENSE);
        Category education = new Category("Образование", "Расходы на образование", Transaction.TransactionType.EXPENSE);
        
        categories.add(food);
        categories.add(transport);
        categories.add(housing);
        categories.add(entertainment);
        categories.add(health);
        categories.add(education);
        
        // Подкатегории для еды
        Category groceries = new Category("Продукты", "Покупка продуктов питания", Transaction.TransactionType.EXPENSE);
        Category restaurants = new Category("Рестораны", "Посещение ресторанов и кафе", Transaction.TransactionType.EXPENSE);
        
        food.addSubcategory(groceries);
        food.addSubcategory(restaurants);
        
        categories.add(groceries);
        categories.add(restaurants);
    }

    /**
     * Добавить новую категорию
     *
     * @param category категория для добавления
     * @return true, если категория успешно добавлена
     */
    public boolean addCategory(Category category) {
        // Проверяем, что категория с таким именем еще не существует
        boolean exists = categories.stream()
                .anyMatch(existingCategory -> existingCategory.getName().equals(category.getName()));
                
        if (exists) {
            return false;
        }
        
        return categories.add(category);
    }

    /**
     * Получить все категории
     *
     * @return список всех категорий
     */
    public List<Category> getAllCategories() {
        return new ArrayList<>(categories);
    }

    /**
     * Получить категорию по идентификатору
     *
     * @param id идентификатор категории
     * @return категория или null, если не найдена
     */
    public Category getCategoryById(String id) {
        return categories.stream()
                .filter(category -> category.getId().equals(id))
                .findFirst()
                .orElse(null);
    }

    /**
     * Получить категорию по имени
     *
     * @param name имя категории
     * @return категория или null, если не найдена
     */
    public Category getCategoryByName(String name) {
        return categories.stream()
                .filter(category -> category.getName().equals(name))
                .findFirst()
                .orElse(null);
    }

    /**
     * Получить корневые категории (без родителя)
     *
     * @return список корневых категорий
     */
    public List<Category> getRootCategories() {
        return categories.stream()
                .filter(category -> category.getParent() == null)
                .collect(Collectors.toList());
    }

    /**
     * Получить подкатегории для указанной категории
     *
     * @param parentCategory родительская категория
     * @return список подкатегорий
     */
    public List<Category> getSubcategories(Category parentCategory) {
        return new ArrayList<>(parentCategory.getSubcategories());
    }

    /**
     * Удалить категорию по идентификатору
     *
     * @param id идентификатор категории
     * @return true, если категория успешно удалена
     */
    public boolean deleteCategory(String id) {
        Category category = getCategoryById(id);
        if (category == null) {
            return false;
        }
        
        // Удаляем все подкатегории
        List<Category> subcategories = new ArrayList<>(category.getSubcategories());
        for (Category subcategory : subcategories) {
            deleteCategory(subcategory.getId());
        }
        
        // Если это подкатегория, удаляем ссылку из родительской категории
        if (category.getParent() != null) {
            category.getParent().removeSubcategory(category);
        }
        
        return categories.remove(category);
    }

    /**
     * Проверить, может ли категория быть использована для указанного типа транзакции
     *
     * @param categoryName имя категории
     * @param transactionType тип транзакции
     * @return true, если категория может быть использована для данного типа транзакции
     */
    public boolean isCategoryValidForTransaction(String categoryName, Transaction.TransactionType transactionType) {
        Category category = getCategoryByName(categoryName);
        if (category == null) {
            return true; // Разрешаем пользовательские категории без ограничений
        }
        
        return category.getAllowedTransactionType() == null || 
               category.getAllowedTransactionType() == transactionType;
    }
}