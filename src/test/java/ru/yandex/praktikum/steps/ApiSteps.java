package ru.yandex.praktikum.steps;

import io.qameta.allure.Step;
import io.restassured.response.Response;
import ru.yandex.praktikum.models.Courier;
import ru.yandex.praktikum.models.CourierCredentials;
import ru.yandex.praktikum.models.Order;

import static io.restassured.RestAssured.given;

public class ApiSteps {

    private static final String COURIER_PATH = "/api/v1/courier";
    private static final String LOGIN_PATH = "/api/v1/courier/login";
    private static final String ORDERS_PATH = "/api/v1/orders";

    @Step("Создание курьера")
    public Response createCourier(Courier courier) {
        return given()
                .header("Content-type", "application/json")
                .and()
                .body(courier)
                .when()
                .post(COURIER_PATH);
    }

    @Step("Авторизация курьера")
    public Response loginCourier(CourierCredentials credentials) {
        return given()
                .header("Content-type", "application/json")
                .and()
                .body(credentials)
                .when()
                .post(LOGIN_PATH);
    }

    @Step("Удаление курьера по ID")
    public Response deleteCourierById(int id) {
        return given()
                .when()
                .delete(COURIER_PATH + "/" + id);
    }

    @Step("Получение ID курьера по логину и паролю")
    public Integer getCourierId(String login, String password) {
        CourierCredentials credentials = new CourierCredentials(login, password);
        Response response = loginCourier(credentials);
        return response.then().extract().path("id");
    }

    @Step("Создание заказа")
    public Response createOrder(Order order) {
        return given()
                .header("Content-type", "application/json")
                .and()
                .body(order)
                .when()
                .post(ORDERS_PATH);
    }

    @Step("Создание заказа с телом в виде строки")
    public Response createOrder(String jsonBody) {
        return given()
                .header("Content-type", "application/json")
                .and()
                .body(jsonBody)
                .when()
                .post(ORDERS_PATH);
    }

    @Step("Получение списка заказов")
    public Response getOrdersList() {
        return given()
                .when()
                .get(ORDERS_PATH);
    }
}