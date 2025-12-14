package org.example.finance.models;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/**
 * Класс, представляющий категорию транзакций
 */
public class Category {
    private String id;
    private String name;
    private String description;
    private Category parent;
    private List<Category> subcategories;
    private Transaction.TransactionType allowedTransactionType;

    /**
     * Конструктор категории
     *
     * @param name                    название категории
     * @param description             описание категории
     * @param allowedTransactionType  допустимый тип транзакций для категории
     */
    public Category(String name, String description, Transaction.TransactionType allowedTransactionType) {
        this.id = UUID.randomUUID().toString();
        this.name = name;
        this.description = description;
        this.allowedTransactionType = allowedTransactionType;
        this.subcategories = new ArrayList<>();
    }

    /**
     * Получить уникальный идентификатор категории
     *
     * @return идентификатор категории
     */
    public String getId() {
        return id;
    }

    /**
     * Получить название категории
     *
     * @return название категории
     */
    public String getName() {
        return name;
    }

    /**
     * Установить название категории
     *
     * @param name название категории
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * Получить описание категории
     *
     * @return описание категории
     */
    public String getDescription() {
        return description;
    }

    /**
     * Установить описание категории
     *
     * @param description описание категории
     */
    public void setDescription(String description) {
        this.description = description;
    }

    /**
     * Получить родительскую категорию
     *
     * @return родительская категория
     */
    public Category getParent() {
        return parent;
    }

    /**
     * Установить родительскую категорию
     *
     * @param parent родительская категория
     */
    public void setParent(Category parent) {
        this.parent = parent;
    }

    /**
     * Получить список подкатегорий
     *
     * @return список подкатегорий
     */
    public List<Category> getSubcategories() {
        return subcategories;
    }

    /**
     * Добавить подкатегорию
     *
     * @param subcategory подкатегория
     */
    public void addSubcategory(Category subcategory) {
        if (!this.subcategories.contains(subcategory)) {
            this.subcategories.add(subcategory);
            subcategory.setParent(this);
        }
    }

    /**
     * Удалить подкатегорию
     *
     * @param subcategory подкатегория
     */
    public void removeSubcategory(Category subcategory) {
        this.subcategories.remove(subcategory);
        subcategory.setParent(null);
    }

    /**
     * Получить допустимый тип транзакций для категории
     *
     * @return допустимый тип транзакций
     */
    public Transaction.TransactionType getAllowedTransactionType() {
        return allowedTransactionType;
    }

    /**
     * Установить допустимый тип транзакций для категории
     *
     * @param allowedTransactionType допустимый тип транзакций
     */
    public void setAllowedTransactionType(Transaction.TransactionType allowedTransactionType) {
        this.allowedTransactionType = allowedTransactionType;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Category category = (Category) o;
        return Objects.equals(id, category.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Category{" +
                "id='" + id + '\'' +
                ", name='" + name + '\'' +
                ", description='" + description + '\'' +
                ", allowedTransactionType=" + allowedTransactionType +
                ", subcategoriesCount=" + subcategories.size() +
                '}';
    }
}