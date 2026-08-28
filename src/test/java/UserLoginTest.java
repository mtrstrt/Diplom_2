import io.qameta.allure.Description;
import io.qameta.allure.Feature;
import io.qameta.allure.Step;
import io.qameta.allure.Story;
import io.restassured.response.Response;
import org.junit.Before;
import org.junit.Test;

import static org.apache.http.HttpStatus.SC_OK;
import static org.apache.http.HttpStatus.SC_UNAUTHORIZED;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;

@Feature("Логин пользователя")
public class UserLoginTest extends BaseTest {
    private User testUser;

    @Before
    public void createUserForLogin() {
        testUser = createUniqueUser();
        registerUser(testUser);
    }

    @Test
    @Story("Вход под существующим пользователем")
    @Description("Проверка успешного входа с корректными данными")
    public void loginWithValidCredentialsTest() {
        client.loginUser(testUser)
                .then()
                .statusCode(SC_OK)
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
        User invalidUser = User.builder()
                .email("wrong_" + testUser.getEmail())
                .password(testUser.getPassword())
                .name(testUser.getName())
                .build();

        client.loginUser(invalidUser)
                .then()
                .statusCode(SC_UNAUTHORIZED)
                .body("success", equalTo(false))
                .body("message", equalTo("email or password are incorrect"));
    }

    @Test
    @Story("Вход с неверным паролем")
    @Description("Проверка ошибки при входе с неверным паролем")
    public void loginWithInvalidPasswordTest() {
        User invalidUser = User.builder()
                .email(testUser.getEmail())
                .password("wrong_" + testUser.getPassword())
                .name(testUser.getName())
                .build();

        client.loginUser(invalidUser)
                .then()
                .statusCode(SC_UNAUTHORIZED)
                .body("success", equalTo(false))
                .body("message", equalTo("email or password are incorrect"));
    }

    @Step("Регистрация пользователя и сохранение токена")
    private void registerUser(User user) {
        Response response = client.createUser(user);
        response.then().statusCode(SC_OK);
        saveTokenForCleanup(response.jsonPath().getString("accessToken"));
    }
}
