import org.junit.After;
import org.junit.Before;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public abstract class BaseTest {
    protected StellarBurgersClient client;
    protected List<String> createdUserTokens = new ArrayList<>();

    protected static final String TEST_EMAIL = "ninja@yandex.ru";
    protected static final String TEST_PASSWORD = "1234356";
    protected static final String TEST_NAME = "Saske";

    @Before
    public void setUp() {
        client = new StellarBurgersClient();
        // Убираем AllureRestAssured, так как он вызывает ошибки
        // RestAssured.filters(new AllureRestAssured());
    }

    @After
    public void tearDown() {
        for (String token : createdUserTokens) {
            try {
                client.deleteUser(token);
            } catch (Exception e) {
                System.out.println("Failed to delete user: " + e.getMessage());
            }
        }
        createdUserTokens.clear();
    }

    protected String generateUniqueEmail() {
        String uniqueId = UUID.randomUUID().toString().substring(0, 8);
        return "user_" + uniqueId + "_" + System.currentTimeMillis() + "@test.ru";
    }

    protected User createUniqueUser() {
        return User.builder()
                .email(generateUniqueEmail())
                .password("Password123!")
                .name("TestUser" + UUID.randomUUID().toString().substring(0, 8))
                .build();
    }

    protected User createFixedUser() {
        return User.builder()
                .email(TEST_EMAIL)
                .password(TEST_PASSWORD)
                .name(TEST_NAME)
                .build();
    }
}