package ru.yandex.praktikum;

import io.qameta.allure.junit5.AllureJunit5;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import ru.yandex.praktikum.models.Order;
import ru.yandex.praktikum.steps.ApiSteps;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;

import static org.hamcrest.Matchers.notNullValue;

@ExtendWith(AllureJunit5.class)
public class OrderCreateTest {

    private ApiSteps apiSteps;

    @BeforeEach
    public void setUp() {
        RestAssured.baseURI = "https://qa-scooter.education-services.ru";
        apiSteps = new ApiSteps();
    }

    static Stream<List<String>> getColorOptions() {
        return Stream.of(
                Arrays.asList("BLACK"),
                Arrays.asList("GREY"),
                Arrays.asList("BLACK", "GREY"),
                Arrays.asList(),
                null
        );
    }

    @ParameterizedTest
    @MethodSource("getColorOptions")
    public void createOrderWithDifferentColors(List<String> color) {
        Order order = new Order(
                "Иван",
                "Иванов",
                "ул. Пушкина, д. Колотушкина",
                "4",
                "+79991234567",
                5,
                "2025-04-10",
                "Комментарий",
                color
        );

        Response response = apiSteps.createOrder(order);

        response.then().statusCode(201)
                .and()
                .body("track", notNullValue());
    }

    @Test
    public void createOrderWithoutColorField() {
        String json = "{\n" +
                "  \"firstName\": \"Петр\",\n" +
                "  \"lastName\": \"Петров\",\n" +
                "  \"address\": \"ул. Ленина 1\",\n" +
                "  \"metroStation\": \"1\",\n" +
                "  \"phone\": \"+79998887766\",\n" +
                "  \"rentTime\": 3,\n" +
                "  \"deliveryDate\": \"2025-04-11\",\n" +
                "  \"comment\": \"Без цвета\"\n" +
                "}";

        Response response = apiSteps.createOrder(json);

        response.then().statusCode(201)
                .and()
                .body("track", notNullValue());
    }
}