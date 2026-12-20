package com.example.crud.ui;

import com.example.crud.model.Item;
import com.example.crud.service.ItemService;

import javax.swing.*;
import javax.swing.table.AbstractTableModel;
import java.awt.*;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class MainFrame extends JFrame {
    private final ItemService service;
    private final ItemTableModel tableModel = new ItemTableModel();
    private final JTable table = new JTable(tableModel);
    private final JTextField searchField = new JTextField(20);
    private final JComboBox<String> sortCombo =
            new JComboBox<>(new String[]{"created_at", "updated_at", "name", "description"});
    private final JComboBox<String> dirCombo = new JComboBox<>(new String[]{"DESC", "ASC"});
    private final JLabel pageLabel = new JLabel();
    private final JButton prevBtn = new JButton("←");
    private final JButton nextBtn = new JButton("→");

    private int page = 0;
    private final int pageSize = 10;
    private long totalCount = 0;

    public MainFrame(ItemService service) {
        this.service = service;
        setTitle("CRUD Приложение");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1000, 600);
        setLocationRelativeTo(null);
        initUI();
        loadData();
    }

    private void initUI() {
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(new JLabel("Поиск:"));
        top.add(searchField);
        JButton searchBtn = new JButton("Найти");
        top.add(searchBtn);
        top.add(new JLabel("Сортировка:"));
        top.add(sortCombo);
        top.add(dirCombo);

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton newBtn = new JButton("Создать");
        JButton editBtn = new JButton("Редактировать");
        JButton deleteBtn = new JButton("Удалить");
        bottom.add(newBtn);
        bottom.add(editBtn);
        bottom.add(deleteBtn);

        JPanel pagination = new JPanel(new FlowLayout(FlowLayout.CENTER));
        pagination.add(prevBtn);
        pagination.add(pageLabel);
        pagination.add(nextBtn);

        add(top, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        JPanel south = new JPanel(new BorderLayout());
        south.add(pagination, BorderLayout.NORTH);
        south.add(bottom, BorderLayout.SOUTH);
        add(south, BorderLayout.SOUTH);

        searchBtn.addActionListener(e -> { page = 0; loadData(); });
        searchField.addActionListener(e -> { page = 0; loadData(); });
        sortCombo.addActionListener(e -> loadData());
        dirCombo.addActionListener(e -> loadData());
        prevBtn.addActionListener(e -> { if (page > 0) { page--; loadData(); } });
        nextBtn.addActionListener(e -> { if ((page + 1) * pageSize < totalCount) { page++; loadData(); } });
        newBtn.addActionListener(e -> onCreate());
        editBtn.addActionListener(e -> onEdit());
        deleteBtn.addActionListener(e -> onDelete());
    }

    private void loadData() {
        String search = searchField.getText().trim();
        String sortBy = (String) sortCombo.getSelectedItem();
        boolean asc = "ASC".equals(dirCombo.getSelectedItem());
        totalCount = service.count(search);
        List<Item> items = service.findAll(page, pageSize, search, sortBy, asc);
        tableModel.setItems(items);
        int totalPages = (int) Math.max(1, (totalCount + pageSize - 1) / pageSize);
        pageLabel.setText("Страница " + (page + 1) + " из " + totalPages + " (всего: " + totalCount + ")");
        prevBtn.setEnabled(page > 0);
        nextBtn.setEnabled((page + 1) * pageSize < totalCount);
    }

    private void onCreate() {
        ItemDialog d = new ItemDialog(this, "Создать элемент", null, service);
        d.setVisible(true);
        if (d.isSaved()) loadData();
    }

    private void onEdit() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Выберите элемент");
            return;
        }
        Item item = tableModel.getItemAt(row);
        ItemDialog d = new ItemDialog(this, "Редактировать элемент", item, service);
        d.setVisible(true);
        if (d.isSaved()) loadData();
    }

    private void onDelete() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Выберите элемент");
            return;
        }
        Item item = tableModel.getItemAt(row);
        int confirm = JOptionPane.showConfirmDialog(this,
                "Удалить \"" + item.getName() + "\"?",
                "Подтверждение", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            service.delete(item.getId());
            loadData();
        }
    }

    private static class ItemTableModel extends AbstractTableModel {
        private final String[] cols = {"ID", "Название", "Описание", "Создано", "Обновлено"};
        private final DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        private List<Item> items = new ArrayList<>();

        public void setItems(List<Item> items) {
            this.items = items;
            fireTableDataChanged();
        }

        public Item getItemAt(int row) {
            return items.get(row);
        }

        @Override
        public int getRowCount() {
            return items.size();
        }

        @Override
        public int getColumnCount() {
            return cols.length;
        }

        @Override
        public String getColumnName(int c) {
            return cols[c];
        }

        @Override
        public Object getValueAt(int r, int c) {
            Item i = items.get(r);
            return switch (c) {
                case 0 -> i.getId().toString();
                case 1 -> i.getName();
                case 2 -> i.getDescription();
                case 3 -> i.getCreatedAt().format(fmt);
                case 4 -> i.getUpdatedAt().format(fmt);
                default -> "";
            };
        }
    }
}