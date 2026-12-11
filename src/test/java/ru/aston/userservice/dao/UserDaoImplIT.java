package ru.aston.userservice.dao;

import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;
import org.junit.jupiter.api.*;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import ru.aston.userservice.entity.User;
import ru.aston.userservice.exception.DaoException;
import ru.aston.userservice.util.HibernateUtil;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

@Testcontainers
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class UserDaoImplIT {

    @Container
    static final PostgreSQLContainer<?> POSTGRES =
            new PostgreSQLContainer<>("postgres:16-alpine")
                    .withDatabaseName("test_db")
                    .withUsername("test")
                    .withPassword("test");

    private UserDaoImpl userDao; // <--- ДОБАВЛЕНА ПРОПУЩЕННАЯ СТРОКА

    @BeforeAll
    void initHibernate() {
        Configuration cfg = new Configuration();
        cfg.setProperty("hibernate.connection.driver_class", "org.postgresql.Driver");
        cfg.setProperty("hibernate.connection.url", POSTGRES.getJdbcUrl());
        cfg.setProperty("hibernate.connection.username", POSTGRES.getUsername());
        cfg.setProperty("hibernate.connection.password", POSTGRES.getPassword());
        cfg.setProperty("hibernate.dialect", "org.hibernate.dialect.PostgreSQLDialect");
        cfg.setProperty("hibernate.hbm2ddl.auto", "create-drop");

        // Отключаем предупреждение о datasource в IDE
        cfg.setProperty("hibernate.show_sql", "false");

        cfg.addAnnotatedClass(User.class);

        SessionFactory factory = cfg.buildSessionFactory();
        HibernateUtil.setSessionFactory(factory);
        userDao = new UserDaoImpl();
    }

    @AfterAll
    void close() {
        HibernateUtil.shutdown();
    }

    @BeforeEach
    void cleanTable() {
        try (var session = HibernateUtil.getSessionFactory().openSession()) {
            session.beginTransaction();
            // В Hibernate 6 метод createNativeQuery(String) помечен deprecated.
            // Используем перегрузку с указанием класса результата (хотя результат нам не нужен).
            session.createNativeQuery("TRUNCATE TABLE users RESTART IDENTITY CASCADE", Object.class).executeUpdate();
            session.getTransaction().commit();
        }
    }

    @Test
    @DisplayName("save(): сохраняет пользователя и присваивает id")
    void save_shouldPersistUser() {
        User user = new User("Ivan", "ivan@test.com", 25);
        User saved = userDao.save(user);

        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getCreatedAt()).isNotNull();
    }

    @Test
    @DisplayName("findById(): возвращает сохранённого пользователя")
    void findById_shouldReturnUser() {
        User saved = userDao.save(new User("Ivan", "ivan@test.com", 25));
        Optional<User> found = userDao.findById(saved.getId());

        assertThat(found).isPresent();
        // Исправлено предупреждение 'Optional.get()' without 'isPresent()' check
        assertThat(found.orElseThrow().getEmail()).isEqualTo("ivan@test.com");
    }

    @Test
    @DisplayName("findAll(): возвращает всех пользователей")
    void findAll_shouldReturnAll() {
        userDao.save(new User("A", "a@test.com", 20));
        userDao.save(new User("B", "b@test.com", 21));

        List<User> users = userDao.findAll();
        assertThat(users).hasSize(2);
    }

    @Test
    @DisplayName("update(): обновляет поля пользователя")
    void update_shouldModifyUser() {
        User saved = userDao.save(new User("Ivan", "ivan@test.com", 25));
        saved.setName("Petr");
        saved.setAge(30);

        userDao.update(saved);

        User reloaded = userDao.findById(saved.getId()).orElseThrow();
        assertThat(reloaded.getName()).isEqualTo("Petr");
        assertThat(reloaded.getAge()).isEqualTo(30);
    }

    @Test
    @DisplayName("deleteById(): удаляет пользователя")
    void deleteById_shouldRemoveUser() {
        User saved = userDao.save(new User("Ivan", "ivan@test.com", 25));
        userDao.deleteById(saved.getId());

        assertThat(userDao.findById(saved.getId())).isEmpty();
    }

    @Test
    @DisplayName("save(): кидает DaoException при дубликате email")
    void save_shouldThrow_whenEmailDuplicate() {
        userDao.save(new User("A", "dup@test.com", 20));

        assertThrows(DaoException.class,
                () -> userDao.save(new User("B", "dup@test.com", 22)));
    }
}