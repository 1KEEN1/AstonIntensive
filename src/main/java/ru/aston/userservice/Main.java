package ru.aston.userservice;

import ru.aston.userservice.dao.UserDao;
import ru.aston.userservice.dao.UserDaoImpl;
import ru.aston.userservice.entity.User;
import ru.aston.userservice.util.HibernateUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Optional;
import java.util.Scanner;

public class Main {
    private static final Logger logger = LoggerFactory.getLogger(Main.class);
    private static final UserDao userDao = new UserDaoImpl();
    private static final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        try {
            boolean running = true;
            while (running) {
                printMenu();
                String choice = scanner.nextLine().trim();
                switch (choice) {
                    case "1" -> createUser();
                    case "2" -> findUserById();
                    case "3" -> findAllUsers();
                    case "4" -> updateUser();
                    case "5" -> deleteUser();
                    case "0" -> running = false;
                    default -> System.out.println("Неверный выбор. Попробуйте снова.");
                }
            }
        } catch (Exception e) {
            logger.error("Критическая ошибка приложения", e);
        } finally {
            HibernateUtil.shutdown();
            scanner.close();
            System.out.println("Приложение завершено.");
        }
    }

    private static void printMenu() {
        System.out.println("\n--- Меню управления пользователями ---");
        System.out.println("1. Создать пользователя");
        System.out.println("2. Найти пользователя по ID");
        System.out.println("3. Показать всех пользователей");
        System.out.println("4. Обновить пользователя");
        System.out.println("5. Удалить пользователя");
        System.out.println("0. Выход");
        System.out.print("Выберите действие: ");
    }

    private static void createUser() {
        System.out.print("Введите имя: ");
        String name = scanner.nextLine().trim();
        System.out.print("Введите email: ");
        String email = scanner.nextLine().trim();
        System.out.print("Введите возраст: ");
        int age = parseInteger(scanner.nextLine());

        User user = new User(name, email, age);
        userDao.save(user);
        System.out.println("Пользователь успешно создан: " + user);
    }

    private static void findUserById() {
        System.out.print("Введите ID пользователя: ");
        Long id = parseLong(scanner.nextLine());
        Optional<User> user = userDao.findById(id);
        user.ifPresentOrElse(
                u -> System.out.println("Найден: " + u),
                () -> System.out.println("Пользователь с ID " + id + " не найден.")
        );
    }

    private static void findAllUsers() {
        List<User> users = userDao.findAll();
        if (users.isEmpty()) {
            System.out.println("Список пользователей пуст.");
        } else {
            users.forEach(System.out::println);
        }
    }

    private static void updateUser() {
        System.out.print("Введите ID пользователя для обновления: ");
        Long id = parseLong(scanner.nextLine());
        Optional<User> existing = userDao.findById(id);

        if (existing.isPresent()) {
            User user = existing.get();
            System.out.print("Введите новое имя (текущее: " + user.getName() + "): ");
            String name = scanner.nextLine().trim();
            if (!name.isEmpty()) user.setName(name);

            System.out.print("Введите новый email (текущий: " + user.getEmail() + "): ");
            String email = scanner.nextLine().trim();
            if (!email.isEmpty()) user.setEmail(email);

            System.out.print("Введите новый возраст (текущий: " + user.getAge() + "): ");
            String ageStr = scanner.nextLine().trim();
            if (!ageStr.isEmpty()) user.setAge(parseInteger(ageStr));

            userDao.update(user);
            System.out.println("Пользователь обновлен: " + user);
        } else {
            System.out.println("Пользователь с ID " + id + " не найден.");
        }
    }

    private static void deleteUser() {
        System.out.print("Введите ID пользователя для удаления: ");
        Long id = parseLong(scanner.nextLine());
        userDao.deleteById(id);
        System.out.println("Операция удаления завершена.");
    }

    private static int parseInteger(String value) {
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            System.out.println("Некорректный формат числа. Использовано значение по умолчанию (0).");
            return 0;
        }
    }

    private static Long parseLong(String value) {
        try {
            return Long.parseLong(value);
        } catch (NumberFormatException e) {
            System.out.println("Некорректный формат ID. Использовано значение по умолчанию (0).");
            return 0L;
        }
    }
}