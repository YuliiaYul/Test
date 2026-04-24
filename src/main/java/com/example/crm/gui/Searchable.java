package com.example.crm.gui;

public interface Searchable {
    /**
     * Метод, який буде викликатися з головного вікна для фільтрації даних.
     * @param query текст, який ввів користувач для пошуку.
     */
    void performSearch(String query);
}