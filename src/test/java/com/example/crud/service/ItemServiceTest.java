package com.example.crud.service;

import com.example.crud.dao.ItemDaoImpl;
import com.example.crud.db.DatabaseManager;
import com.example.crud.model.Item;
import org.junit.jupiter.api.*;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class ItemServiceTest {
    private DatabaseManager db;
    private ItemService service;

    @BeforeEach
    void setUp() {
        db = new DatabaseManager("jdbc:sqlite::memory:");
        ItemDaoImpl dao = new ItemDaoImpl(db);
        dao.initSchema();
        service = new ItemService(dao);
    }

    @AfterEach
    void tearDown() {
        db.close();
    }

    @Test
    void createValid() {
        Item item = service.create("Valid", "description");
        assertNotNull(item.getId());
        assertEquals("Valid", item.getName());
        assertEquals("description", item.getDescription());
        assertNotNull(item.getCreatedAt());
        assertNotNull(item.getUpdatedAt());
    }

    @Test
    void createWithNullDescription() {
        Item item = service.create("Valid", null);
        assertEquals("", item.getDescription());
    }

    @Test
    void createTooShortName() {
        assertThrows(IllegalArgumentException.class, () -> service.create("ab", "desc"));
    }

    @Test
    void createTooLongName() {
        assertThrows(IllegalArgumentException.class,
                () -> service.create("x".repeat(51), "desc"));
    }

    @Test
    void createNullName() {
        assertThrows(IllegalArgumentException.class, () -> service.create(null, "desc"));
    }

    @Test
    void createTooLongDescription() {
        assertThrows(IllegalArgumentException.class,
                () -> service.create("Valid", "x".repeat(256)));
    }

    @Test
    void updateValid() {
        Item item = service.create("Old", "desc");
        Item updated = service.update(item.getId(), "New Name", "new desc");
        assertEquals("New Name", updated.getName());
        assertEquals("new desc", updated.getDescription());
    }

    @Test
    void updateNotFound() {
        assertThrows(IllegalArgumentException.class,
                () -> service.update(UUID.randomUUID(), "Valid", "desc"));
    }

    @Test
    void deleteAndFindAll() {
        Item item = service.create("To delete", "desc");
        assertEquals(1, service.count(null));
        assertEquals(1, service.findAll(0, 10, null, "name", true).size());
        assertTrue(service.findById(item.getId()).isPresent());

        assertTrue(service.delete(item.getId()));
        assertEquals(0, service.count(null));
        assertFalse(service.findById(item.getId()).isPresent());
    }
}