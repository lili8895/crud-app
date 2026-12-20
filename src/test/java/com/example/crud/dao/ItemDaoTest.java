package com.example.crud.dao;

import com.example.crud.db.DatabaseManager;
import com.example.crud.model.Item;
import org.junit.jupiter.api.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class ItemDaoTest {
    private DatabaseManager db;
    private ItemDao dao;

    @BeforeEach
    void setUp() {
        db = new DatabaseManager("jdbc:sqlite::memory:");
        dao = new ItemDaoImpl(db);
        dao.initSchema();
    }

    @AfterEach
    void tearDown() {
        db.close();
    }

    private Item newItem(String name) {
        Item i = new Item();
        i.setId(UUID.randomUUID());
        i.setName(name);
        i.setDescription("desc");
        LocalDateTime now = LocalDateTime.now();
        i.setCreatedAt(now);
        i.setUpdatedAt(now);
        return i;
    }

    @Test
    void createAndFindById() {
        Item i = newItem("Test");
        dao.create(i);
        assertTrue(dao.findById(i.getId()).isPresent());
        assertEquals("Test", dao.findById(i.getId()).get().getName());
    }

    @Test
    void findAllWithPagination() {
        for (int i = 0; i < 25; i++) {
            dao.create(newItem("Item " + i));
        }
        assertEquals(10, dao.findAll(0, 10, null, "name", true).size());
        assertEquals(10, dao.findAll(1, 10, null, "name", true).size());
        assertEquals(5, dao.findAll(2, 10, null, "name", true).size());
    }

    @Test
    void search() {
        dao.create(newItem("Apple"));
        dao.create(newItem("Banana"));
        List<Item> r = dao.findAll(0, 10, "App", "name", true);
        assertEquals(1, r.size());
        assertEquals("Apple", r.get(0).getName());
    }

    @Test
    void update() {
        Item i = newItem("Old");
        dao.create(i);
        i.setName("New");
        i.setUpdatedAt(LocalDateTime.now());
        dao.update(i);
        assertEquals("New", dao.findById(i.getId()).orElseThrow().getName());
    }

    @Test
    void delete() {
        Item i = newItem("Del");
        dao.create(i);
        assertTrue(dao.delete(i.getId()));
        assertFalse(dao.findById(i.getId()).isPresent());
    }

    @Test
    void count() {
        for (int i = 0; i < 5; i++) {
            dao.create(newItem("Item " + i));
        }
        assertEquals(5, dao.count(null));
        assertEquals(1, dao.count("Item 1"));
    }
}