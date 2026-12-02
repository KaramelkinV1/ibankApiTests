package ru.netology.test;

import com.codeborne.selenide.Condition;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Duration;

import static com.codeborne.selenide.Selenide.$;
import static com.codeborne.selenide.Selenide.open;
import static ru.netology.data.DataGenerator.Registration.generateUser;
import static ru.netology.data.DataGenerator.Registration.getRegisteredUser;
import static ru.netology.data.DataGenerator.generateLogin;
import static ru.netology.data.DataGenerator.generatePassword;

class AuthTest {

    @BeforeEach
    void setup() {
        open("http://localhost:9999");
    }

    private void login(String login, String password) {
        $("[data-test-id=login] input").setValue(login);
        $("[data-test-id=password] input").setValue(password);
        $("[data-test-id=action-login]").click();
    }

    private void shouldShowError(String text) {
        $("[data-test-id=error-notification] .notification__content")
                .shouldBe(Condition.visible, Duration.ofSeconds(10))
                .shouldHave(Condition.text(text));
    }

    @Test
    void shouldLoginActiveUser() {
        var user = getRegisteredUser("active");
        login(user.getLogin(), user.getPassword());
        $("h2")
                .shouldBe(Condition.visible)
                .shouldHave(Condition.text("Личный кабинет"));
    }

    @Test
    void shouldNotLoginBlockedUser() {
        var user = getRegisteredUser("blocked");
        login(user.getLogin(), user.getPassword());
        shouldShowError("Ошибка! Пользователь заблокирован");
    }

    @Test
    void shouldNotLoginWithWrongLogin() {
        var user = getRegisteredUser("active");
        login(generateLogin(), user.getPassword());
        shouldShowError("Ошибка! Неверно указан логин или пароль");
    }

    @Test
    void shouldNotLoginWithWrongPassword() {
        var user = getRegisteredUser("active");
        login(user.getLogin(), generatePassword());
        shouldShowError("Ошибка! Неверно указан логин или пароль");
    }

    @Test
    void shouldNotLoginUnregisteredUser() {
        var user = generateUser("active"); // на сервер НЕ отправляем
        login(user.getLogin(), user.getPassword());
        shouldShowError("Ошибка! Неверно указан логин или пароль");
    }
}