import io.qameta.allure.Step;
import org.junit.After;
import org.junit.Before;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public abstract class BaseTest {
    protected StellarBurgersClient client;
    protected List<String> createdUserTokens = new ArrayList<>();

    @Before
    public void setUp() {
        client = new StellarBurgersClient();
    }

    @After
    public void tearDown() {
        deleteCreatedUsers();
    }

    @Step("Удаление созданных в тесте пользователей")
    protected void deleteCreatedUsers() {
        for (String token : createdUserTokens) {
            try {
                client.deleteUser(token);
            } catch (Exception ignored) {
            }
        }
        createdUserTokens.clear();
    }

    @Step("Генерация уникального email")
    protected String generateUniqueEmail() {
        String uniqueId = UUID.randomUUID().toString().substring(0, 8);
        return "user_" + uniqueId + "_" + System.currentTimeMillis() + "@test.ru";
    }

    @Step("Создание объекта уникального пользователя")
    protected User createUniqueUser() {
        return User.builder()
                .email(generateUniqueEmail())
                .password("Password123!")
                .name("TestUser" + UUID.randomUUID().toString().substring(0, 8))
                .build();
    }

    @Step("Сохранение токена пользователя для удаления после теста")
    protected void saveTokenForCleanup(String token) {
        if (token != null) {
            createdUserTokens.add(token);
        }
    }
}
