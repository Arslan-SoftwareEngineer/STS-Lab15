package lab;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.Select;

class ShopTest extends BaseTest {
    private static final By BADGE = By.className("shopping_cart_badge");
    private static final By ADD = By.id("add-to-cart-sauce-labs-backpack");
    private static final By REMOVE = By.id("remove-sauce-labs-backpack");

    @Tag("smoke")
    @Test
    void tc01_validLogin() {
        login(USER, PASSWORD);
        assertEquals("Products", visible(By.className("title")).getText());
    }

    @ParameterizedTest
    @CsvSource({
        "VALID, wrong_password",
        "VALID, SECRET_SAUCE",
        "VALID, ''",
        "'',    secret_sauce"
    })
    void tc02_wrongPasswordRejected(String user, String password) {
        login("VALID".equals(user) ? USER : user, password);
        assertTrue(visible(By.cssSelector("[data-test='error']")).getText().startsWith("Epic sadface"));
    }

    @Tag("smoke")
    @Test
    void tc03_addProduct() {
        login(USER, PASSWORD);
        click(ADD);
        assertEquals("1", visible(BADGE).getText());
    }

    @Test
    void tc04_removeProduct() {
        login(USER, PASSWORD);
        click(ADD);
        visible(BADGE);
        click(REMOVE);
        Boolean gone = wait.until(d -> d.findElements(BADGE).isEmpty());
        assertTrue(gone);
    }

    @Test
    void tc05_checkout() {
        login(USER, PASSWORD);
        click(ADD);
        click(By.className("shopping_cart_link"));
        click(By.id("checkout"));
        type(By.id("first-name"), "Ali");
        type(By.id("last-name"), "Khan");
        type(By.id("postal-code"), "46000");
        click(By.id("continue"));
        click(By.id("finish"));
        assertEquals("Thank you for your order!", visible(By.className("complete-header")).getText());
    }

    @Test
    void tc07_sortPriceLowToHigh() {
        login(USER, PASSWORD);
        new Select(visible(By.className("product_sort_container"))).selectByValue("lohi");
        List<Double> prices = driver.findElements(By.className("inventory_item_price")).stream()
                .map(e -> Double.parseDouble(e.getText().replace("$", "")))
                .toList();
        assertFalse(prices.isEmpty());
        assertEquals(prices.stream().sorted().toList(), prices);
    }
}
