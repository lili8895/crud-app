package com.example.crud.dao;

import com.example.crud.db.DatabaseManager;
import com.example.crud.model.Item;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

public class ItemDaoImpl implements ItemDao {
    private final DatabaseManager db;

    public ItemDaoImpl(DatabaseManager db) {
        this.db = db;
    }

    @Override
    public void initSchema() {
        String sql = """
                CREATE TABLE IF NOT EXISTS items (
                    id TEXT PRIMARY KEY,
                    name TEXT NOT NULL,
                    description TEXT,
                    created_at TEXT NOT NULL,
                    updated_at TEXT NOT NULL
                )
                """;
        try (Connection c = db.getConnection(); Statement st = c.createStatement()) {
            st.execute(sql);
        } catch (SQLException e) {
            throw new RuntimeException("Не удалось инициализировать схему", e);
        }
    }

    @Override
    public Item create(Item item) {
        String sql = "INSERT INTO items (id, name, description, created_at, updated_at) VALUES (?, ?, ?, ?, ?)";
        try (Connection c = db.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, item.getId().toString());
            ps.setString(2, item.getName());
            ps.setString(3, item.getDescription());
            ps.setString(4, item.getCreatedAt().toString());
            ps.setString(5, item.getUpdatedAt().toString());
            ps.executeUpdate();
            return item;
        } catch (SQLException e) {
            throw new RuntimeException("Ошибка создания", e);
        }
    }

    @Override
    public Optional<Item> findById(UUID id) {
        String sql = "SELECT * FROM items WHERE id = ?";
        try (Connection c = db.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, id.toString());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(map(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Ошибка чтения", e);
        }
        return Optional.empty();
    }

    @Override
    public List<Item> findAll(int page, int pageSize, String search, String sortBy, boolean ascending) {
        Set<String> allowed = Set.of("name", "description", "created_at", "updated_at");
        String sortColumn = allowed.contains(sortBy) ? sortBy : "created_at";
        String dir = ascending ? "ASC" : "DESC";

        StringBuilder sql = new StringBuilder("SELECT * FROM items");
        List<Object> params = new ArrayList<>();

        if (search != null && !search.isBlank()) {
            sql.append(" WHERE name LIKE ? OR description LIKE ?");
            String like = "%" + search + "%";
            params.add(like);
            params.add(like);
        }

        sql.append(" ORDER BY ").append(sortColumn).append(" ").append(dir);
        sql.append(" LIMIT ? OFFSET ?");
        params.add(pageSize);
        params.add(page * pageSize);

        List<Item> result = new ArrayList<>();
        try (Connection c = db.getConnection(); PreparedStatement ps = c.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.add(map(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Ошибка чтения списка", e);
        }
        return result;
    }

    @Override
    public long count(String search) {
        StringBuilder sql = new StringBuilder("SELECT COUNT(*) FROM items");
        List<Object> params = new ArrayList<>();

        if (search != null && !search.isBlank()) {
            sql.append(" WHERE name LIKE ? OR description LIKE ?");
            String like = "%" + search + "%";
            params.add(like);
            params.add(like);
        }

        try (Connection c = db.getConnection(); PreparedStatement ps = c.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getLong(1);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Ошибка подсчёта", e);
        }
        return 0;
    }

    @Override
    public Item update(Item item) {
        String sql = "UPDATE items SET name = ?, description = ?, updated_at = ? WHERE id = ?";
        try (Connection c = db.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, item.getName());
            ps.setString(2, item.getDescription());
            ps.setString(3, item.getUpdatedAt().toString());
            ps.setString(4, item.getId().toString());
            if (ps.executeUpdate() == 0) {
                throw new RuntimeException("Элемент не найден: " + item.getId());
            }
            return item;
        } catch (SQLException e) {
            throw new RuntimeException("Ошибка обновления", e);
        }
    }

    @Override
    public boolean delete(UUID id) {
        String sql = "DELETE FROM items WHERE id = ?";
        try (Connection c = db.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, id.toString());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Ошибка удаления", e);
        }
    }

    private Item map(ResultSet rs) throws SQLException {
        Item i = new Item();
        i.setId(UUID.fromString(rs.getString("id")));
        i.setName(rs.getString("name"));
        i.setDescription(rs.getString("description"));
        i.setCreatedAt(LocalDateTime.parse(rs.getString("created_at")));
        i.setUpdatedAt(LocalDateTime.parse(rs.getString("updated_at")));
        return i;
    }
}