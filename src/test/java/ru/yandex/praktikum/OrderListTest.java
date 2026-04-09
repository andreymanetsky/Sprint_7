package ru.yandex.praktikum;

import io.qameta.allure.junit5.AllureJunit5;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import ru.yandex.praktikum.steps.ApiSteps;

import static org.hamcrest.Matchers.greaterThan;
import static org.hamcrest.Matchers.notNullValue;

@ExtendWith(AllureJunit5.class)
public class OrderListTest {

    private ApiSteps apiSteps;

    @BeforeEach
    public void setUp() {
        RestAssured.baseURI = "https://qa-scooter.education-services.ru";
        apiSteps = new ApiSteps();
    }

    @Test
    public void getOrdersList() {
        Response response = apiSteps.getOrdersList();

        response.then().statusCode(200)
                .and()
                .body("orders", notNullValue())
                .and()
                .body("orders.size()", greaterThan(0));
    }
}