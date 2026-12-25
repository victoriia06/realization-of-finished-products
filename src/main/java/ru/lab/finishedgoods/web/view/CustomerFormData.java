package ru.lab.finishedgoods.web.view;

/** Данные для отображения формы, в том числе ещё не прошедшие валидацию. */
public record CustomerFormData(String name, String address, String phone, String contactPerson) {}
