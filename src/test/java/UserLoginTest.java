import io.qameta.allure.Description;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import org.junit.Before;
import org.junit.Test;

import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;

@Feature("Логин пользователя")
public class UserLoginTest extends BaseTest {
    private User testUser;

    @Before
    public void createUserForLogin() {
        // Создаем уникального пользователя для теста логина
        testUser = createUniqueUser();
        var registerResponse = client.createUser(testUser);

        System.out.println("Register status: " + registerResponse.statusCode());
        System.out.println("Register body: " + registerResponse.getBody().asString());

        if (registerResponse.statusCode() == 200) {
            String token = registerResponse.jsonPath().getString("accessToken");
            if (token != null) {
                createdUserTokens.add(token);
            }
        }
    }

    @Test
    @Story("Вход под существующим пользователем")
    @Description("Проверка успешного входа с корректными данными")
    public void loginWithValidCredentialsTest() {
        var loginResponse = client.loginUser(testUser);

        System.out.println("Login with valid credentials status: " + loginResponse.statusCode());
        System.out.println("Login with valid credentials body: " + loginResponse.getBody().asString());

        loginResponse.then()
                .statusCode(200)
                .body("success", equalTo(true))
                .body("accessToken", notNullValue())
                .body("refreshToken", notNullValue())
                .body("user.email", equalTo(testUser.getEmail()))
                .body("user.name", equalTo(testUser.getName()));
    }

    @Test
    @Story("Вход с неверным логином")
    @Description("Проверка ошибки при входе с неверным email")
    public void loginWithInvalidEmailTest() {
        // Создаем пользователя с неверным email, но правильным паролем
        User invalidUser = User.builder()
                .email("wrong_" + testUser.getEmail())
                .password(testUser.getPassword())
                .name(testUser.getName())
                .build();

        var loginResponse = client.loginUser(invalidUser);

        System.out.println("Login with invalid email status: " + loginResponse.statusCode());
        System.out.println("Login with invalid email body: " + loginResponse.getBody().asString());

        loginResponse.then()
                .statusCode(401)
                .body("success", equalTo(false))
                .body("message", equalTo("email or password are incorrect"));
    }

    @Test
    @Story("Вход с неверным паролем")
    @Description("Проверка ошибки при входе с неверным паролем")
    public void loginWithInvalidPasswordTest() {
        // Создаем пользователя с правильным email, но неверным паролем
        User invalidUser = User.builder()
                .email(testUser.getEmail())
                .password("wrong_" + testUser.getPassword())
                .name(testUser.getName())
                .build();

        var loginResponse = client.loginUser(invalidUser);

        System.out.println("Login with invalid password status: " + loginResponse.statusCode());
        System.out.println("Login with invalid password body: " + loginResponse.getBody().asString());

        loginResponse.then()
                .statusCode(401)
                .body("success", equalTo(false))
                .body("message", equalTo("email or password are incorrect"));
    }
}