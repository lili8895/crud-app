package com.example.crud.dao;

import com.example.crud.model.Item;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ItemDao {
    void initSchema();
    Item create(Item item);
    Optional<Item> findById(UUID id);
    List<Item> findAll(int page, int pageSize, String search, String sortBy, boolean ascending);
    long count(String search);
    Item update(Item item);
    boolean delete(UUID id);
}