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
import ru.yandex.praktikum.steps.ApiSteps;

import static org.hamcrest.Matchers.equalTo;

@ExtendWith(AllureJunit5.class)
public class CourierCreateTest {

    private ApiSteps apiSteps;
    private String login;
    private String password;
    private Integer courierId;

    @BeforeEach
    public void setUp() {
        RestAssured.baseURI = "https://qa-scooter.education-services.ru";
        apiSteps = new ApiSteps();
    }

    @AfterEach
    public void tearDown() {
        if (courierId != null) {
            apiSteps.deleteCourierById(courierId);
        }
    }

    @Test
    public void createCourierSuccess() {
        login = "courier_" + RandomStringUtils.randomAlphanumeric(8);
        password = RandomStringUtils.randomAlphanumeric(10);
        String firstName = "Иван_" + RandomStringUtils.randomAlphabetic(5);

        Courier courier = new Courier(login, password, firstName);

        Response response = apiSteps.createCourier(courier);

        response.then().statusCode(201)
                .and()
                .body("ok", equalTo(true));

        courierId = apiSteps.getCourierId(login, password);
    }

    @Test
    public void cannotCreateDuplicateCourier() {
        login = "courier_" + RandomStringUtils.randomAlphanumeric(8);
        password = RandomStringUtils.randomAlphanumeric(10);
        String firstName = "Иван_" + RandomStringUtils.randomAlphabetic(5);

        Courier courier = new Courier(login, password, firstName);

        apiSteps.createCourier(courier).then().statusCode(201);
        courierId = apiSteps.getCourierId(login, password);

        Response duplicateResponse = apiSteps.createCourier(courier);

        duplicateResponse.then().statusCode(409)
                .and()
                .body("message", equalTo("Этот логин уже используется. Попробуйте другой."));
    }

    @Test
    public void createCourierMissingPassword() {
        Courier courier = new Courier();
        courier.setLogin("testlogin123");
        courier.setFirstName("Иван");

        Response response = apiSteps.createCourier(courier);

        response.then().statusCode(400)
                .and()
                .body("message", equalTo("Недостаточно данных для создания учетной записи"));
    }

    @Test
    public void createCourierMissingLogin() {
        Courier courier = new Courier();
        courier.setPassword("testpass123");
        courier.setFirstName("Иван");

        Response response = apiSteps.createCourier(courier);

        response.then().statusCode(400)
                .and()
                .body("message", equalTo("Недостаточно данных для создания учетной записи"));
    }

    @Test
    public void createCourierExistingLogin() {
        login = "courier_" + RandomStringUtils.randomAlphanumeric(8);
        password = RandomStringUtils.randomAlphanumeric(10);
        String firstName = "Иван_" + RandomStringUtils.randomAlphabetic(5);

        Courier firstCourier = new Courier(login, password, firstName);

        apiSteps.createCourier(firstCourier).then().statusCode(201);
        courierId = apiSteps.getCourierId(login, password);

        Courier secondCourier = new Courier();
        secondCourier.setLogin(login);
        secondCourier.setPassword("anotherpass123");
        secondCourier.setFirstName("Петр");

        Response response = apiSteps.createCourier(secondCourier);

        response.then().statusCode(409)
                .and()
                .body("message", equalTo("Этот логин уже используется. Попробуйте другой."));
    }
}