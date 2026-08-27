import io.qameta.allure.Description;
import io.qameta.allure.Feature;
import io.qameta.allure.Step;
import io.qameta.allure.Story;
import io.restassured.response.Response;
import org.junit.Test;

import static org.apache.http.HttpStatus.SC_FORBIDDEN;
import static org.apache.http.HttpStatus.SC_OK;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;

@Feature("Создание пользователя")
public class UserCreateTest extends BaseTest {

    @Test
    @Story("Создание уникального пользователя")
    @Description("Проверка создания нового уникального пользователя")
    public void createUniqueUserTest() {
        User user = createUniqueUser();

        Response response = client.createUser(user);

        response.then()
                .statusCode(SC_OK)
                .body("success", equalTo(true))
                .body("accessToken", notNullValue())
                .body("refreshToken", notNullValue())
                .body("user.email", equalTo(user.getEmail()))
                .body("user.name", equalTo(user.getName()));

        saveTokenForCleanup(response.jsonPath().getString("accessToken"));
    }

    @Test
    @Story("Создание уже зарегистрированного пользователя")
    @Description("Проверка ошибки при повторной регистрации пользователя с тем же email")
    public void createDuplicateUserTest() {
        User user = createUniqueUser();
        registerUser(user);

        client.createUser(user)
                .then()
                .statusCode(SC_FORBIDDEN)
                .body("success", equalTo(false))
                .body("message", equalTo("User already exists"));
    }

    @Test
    @Story("Создание пользователя без обязательного поля")
    @Description("Проверка ошибки при создании пользователя без имени")
    public void createUserWithoutNameTest() {
        User user = User.builder()
                .email(generateUniqueEmail())
                .password("Password123!")
                .build();

        client.createUser(user)
                .then()
                .statusCode(SC_FORBIDDEN)
                .body("success", equalTo(false))
                .body("message", equalTo("Email, password and name are required fields"));
    }

    @Test
    @Story("Создание пользователя без обязательного поля")
    @Description("Проверка ошибки при создании пользователя без пароля")
    public void createUserWithoutPasswordTest() {
        User user = User.builder()
                .email(generateUniqueEmail())
                .name("TestUser")
                .build();

        client.createUser(user)
                .then()
                .statusCode(SC_FORBIDDEN)
                .body("success", equalTo(false))
                .body("message", equalTo("Email, password and name are required fields"));
    }

    @Test
    @Story("Создание пользователя без обязательного поля")
    @Description("Проверка ошибки при создании пользователя без email")
    public void createUserWithoutEmailTest() {
        User user = User.builder()
                .password("Password123!")
                .name("TestUser")
                .build();

        client.createUser(user)
                .then()
                .statusCode(SC_FORBIDDEN)
                .body("success", equalTo(false))
                .body("message", equalTo("Email, password and name are required fields"));
    }

    @Step("Регистрация пользователя и сохранение токена")
    private void registerUser(User user) {
        Response response = client.createUser(user);
        response.then().statusCode(SC_OK);
        saveTokenForCleanup(response.jsonPath().getString("accessToken"));
    }
}
