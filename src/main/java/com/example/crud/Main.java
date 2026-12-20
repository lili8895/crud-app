package com.example.crud;

import com.example.crud.dao.ItemDao;
import com.example.crud.dao.ItemDaoImpl;
import com.example.crud.db.DatabaseManager;
import com.example.crud.service.ItemService;
import com.example.crud.ui.MainFrame;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            DatabaseManager db = new DatabaseManager("jdbc:sqlite:crud.db");
            ItemDao dao = new ItemDaoImpl(db);
            dao.initSchema();
            ItemService service = new ItemService(dao);
            new MainFrame(service).setVisible(true);
        });
    }
}