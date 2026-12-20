package com.example.crud.service;

import com.example.crud.dao.ItemDao;
import com.example.crud.model.Item;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class ItemService {
    private final ItemDao dao;

    public ItemService(ItemDao dao) {
        this.dao = dao;
    }

    public Item create(String name, String description) {
        validate(name, description);
        Item item = new Item();
        item.setId(UUID.randomUUID());
        item.setName(name.trim());
        item.setDescription(description == null ? "" : description.trim());
        LocalDateTime now = LocalDateTime.now();
        item.setCreatedAt(now);
        item.setUpdatedAt(now);
        return dao.create(item);
    }

    public Item update(UUID id, String name, String description) {
        validate(name, description);
        Item existing = dao.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Элемент не найден: " + id));
        existing.setName(name.trim());
        existing.setDescription(description == null ? "" : description.trim());
        existing.setUpdatedAt(LocalDateTime.now());
        return dao.update(existing);
    }

    public boolean delete(UUID id) {
        return dao.delete(id);
    }

    public Optional<Item> findById(UUID id) {
        return dao.findById(id);
    }

    public List<Item> findAll(int page, int pageSize, String search, String sortBy, boolean asc) {
        return dao.findAll(page, pageSize, search, sortBy, asc);
    }

    public long count(String search) {
        return dao.count(search);
    }

    private void validate(String name, String description) {
        if (name == null || name.trim().length() < 3 || name.trim().length() > 50) {
            throw new IllegalArgumentException("Название должно быть от 3 до 50 символов");
        }
        if (description != null && description.length() > 255) {
            throw new IllegalArgumentException("Описание не должно превышать 255 символов");
        }
    }
}