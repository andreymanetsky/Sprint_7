package ru.yandex.praktikum;

import io.qameta.allure.junit5.AllureJunit5;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.apache.commons.lang3.RandomStringUtils;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import ru.yandex.praktikum.models.Courier;
import ru.yandex.praktikum.models.CourierCredentials;
import ru.yandex.praktikum.steps.ApiSteps;

import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;

@ExtendWith(AllureJunit5.class)
public class CourierLoginTest {

    private ApiSteps apiSteps;
    private String login;
    private String password;
    private Integer courierId;

    @BeforeEach
    public void setUp() {
        RestAssured.baseURI = "https://qa-scooter.education-services.ru";
        apiSteps = new ApiSteps();

        login = "courier_" + RandomStringUtils.randomAlphanumeric(8);
        password = RandomStringUtils.randomAlphanumeric(10);
        String firstName = "Иван_" + RandomStringUtils.randomAlphabetic(5);

        Courier courier = new Courier(login, password, firstName);
        apiSteps.createCourier(courier);
    }

    @AfterEach
    public void tearDown() {
        courierId = apiSteps.getCourierId(login, password);
        if (courierId != null) {
            apiSteps.deleteCourierById(courierId);
        }
    }

    @Test
    public void courierCanLogin() {
        CourierCredentials credentials = new CourierCredentials(login, password);

        Response response = apiSteps.loginCourier(credentials);

        response.then().statusCode(200)
                .and()
                .body("id", notNullValue());
    }

    @Test
    public void loginMissingLogin() {
        CourierCredentials credentials = new CourierCredentials();
        credentials.setPassword(password);

        Response response = apiSteps.loginCourier(credentials);

        response.then().statusCode(400)
                .and()
                .body("message", equalTo("Недостаточно данных для входа"));
    }

    @Test
    public void loginWithWrongLogin() {
        CourierCredentials credentials = new CourierCredentials("wrong_login", password);

        Response response = apiSteps.loginCourier(credentials);

        response.then().statusCode(404)
                .and()
                .body("message", equalTo("Учетная запись не найдена"));
    }

    @Test
    public void loginWithWrongPassword() {
        CourierCredentials credentials = new CourierCredentials(login, "wrong_password");

        Response response = apiSteps.loginCourier(credentials);

        response.then().statusCode(404)
                .and()
                .body("message", equalTo("Учетная запись не найдена"));
    }

    @Test
    public void loginWithNonExistentUser() {
        CourierCredentials credentials = new CourierCredentials("nonexistent_user", "somepass");

        Response response = apiSteps.loginCourier(credentials);

        response.then().statusCode(404)
                .and()
                .body("message", equalTo("Учетная запись не найдена"));
    }
}