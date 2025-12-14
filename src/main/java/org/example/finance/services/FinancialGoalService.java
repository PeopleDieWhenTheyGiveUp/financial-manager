package org.example.finance.services;

import org.example.finance.models.FinancialGoal;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Сервис для управления финансовыми целями
 */
public class FinancialGoalService {
    private final List<FinancialGoal> goals;

    public FinancialGoalService() {
        this.goals = new ArrayList<>();
    }

    /**
     * Создать новую финансовую цель
     *
     * @param name         название цели
     * @param description  описание цели
     * @param targetAmount целевая сумма
     * @param targetDate   целевая дата достижения
     * @return созданная финансовая цель
     */
    public FinancialGoal createGoal(String name, String description, BigDecimal targetAmount, LocalDate targetDate) {
        FinancialGoal goal = new FinancialGoal(name, description, targetAmount, targetDate);
        goals.add(goal);
        return goal;
    }

    /**
     * Получить все финансовые цели
     *
     * @return список всех финансовых целей
     */
    public List<FinancialGoal> getAllGoals() {
        return new ArrayList<>(goals);
    }

    /**
     * Получить финансовую цель по идентификатору
     *
     * @param id идентификатор цели
     * @return финансовая цель или null, если не найдена
     */
    public FinancialGoal getGoalById(String id) {
        return goals.stream()
                .filter(goal -> goal.getId().equals(id))
                .findFirst()
                .orElse(null);
    }

    /**
     * Обновить информацию о финансовой цели
     *
     * @param id           идентификатор цели
     * @param name         новое название цели
     * @param description  новое описание цели
     * @param targetAmount новая целевая сумма
     * @param targetDate   новая целевая дата достижения
     * @return true, если цель успешно обновлена
     */
    public boolean updateGoal(String id, String name, String description, BigDecimal targetAmount, LocalDate targetDate) {
        FinancialGoal goal = getGoalById(id);
        if (goal == null) {
            return false;
        }
        
        goal.setName(name);
        goal.setDescription(description);
        goal.setTargetAmount(targetAmount);
        goal.setTargetDate(targetDate);
        
        return true;
    }

    /**
     * Удалить финансовую цель по идентификатору
     *
     * @param id идентификатор цели
     * @return true, если цель успешно удалена
     */
    public boolean deleteGoal(String id) {
        return goals.removeIf(goal -> goal.getId().equals(id));
    }

    /**
     * Добавить сумму к текущей накопленной сумме цели
     *
     * @param id     идентификатор цели
     * @param amount добавляемая сумма
     * @return true, если сумма успешно добавлена
     */
    public boolean addAmountToGoal(String id, BigDecimal amount) {
        FinancialGoal goal = getGoalById(id);
        if (goal == null) {
            return false;
        }
        
        goal.addAmount(amount);
        return true;
    }

    /**
     * Получить список достигнутых целей
     *
     * @return список достигнутых целей
     */
    public List<FinancialGoal> getAchievedGoals() {
        return goals.stream()
                .filter(FinancialGoal::isAchieved)
                .collect(Collectors.toList());
    }

    /**
     * Получить список не достигнутых целей
     *
     * @return список не достигнутых целей
     */
    public List<FinancialGoal> getNotAchievedGoals() {
        return goals.stream()
                .filter(goal -> !goal.isAchieved())
                .collect(Collectors.toList());
    }

    /**
     * Получить список целей с высоким процентом выполнения (более 80%)
     *
     * @return список целей с высоким процентом выполнения
     */
    public List<FinancialGoal> getHighProgressGoals() {
        return goals.stream()
                .filter(goal -> goal.getProgressPercentage() >= 80.0)
                .collect(Collectors.toList());
    }

    /**
     * Получить список целей, срок которых истекает в течение указанного количества дней
     *
     * @param days количество дней
     * @return список целей с приближающимся сроком
     */
    public List<FinancialGoal> getExpiringGoals(int days) {
        LocalDate deadline = LocalDate.now().plusDays(days);
        
        return goals.stream()
                .filter(goal -> !goal.isAchieved())
                .filter(goal -> !goal.getTargetDate().isAfter(deadline))
                .collect(Collectors.toList());
    }

    /**
     * Проверить, достигнуты ли цели, и получить уведомления
     *
     * @return список уведомлений о достижении целей
     */
    public List<String> getAchievementNotifications() {
        List<String> notifications = new ArrayList<>();
        
        List<FinancialGoal> newlyAchievedGoals = goals.stream()
                .filter(goal -> goal.isAchieved())
                .collect(Collectors.toList());
                
        for (FinancialGoal goal : newlyAchievedGoals) {
            notifications.add("Поздравляем! Вы достигли цели \"" + goal.getName() + "\"!");
        }
        
        return notifications;
    }
}