package queuebrew;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/**
 * Tests that every picture the view asks for is there, and that a missing one
 * does not crash anything. No window is needed.
 */
public class SpritesTest {

    @Test
    public void everyIngredientAndDrinkOnTheMenuHasAPicture() {
        for (String ingredient : Menu.getIngredients()) {
            assertTrue(Sprites.exists(Sprites.ingredient(ingredient)),
                ingredient);
        }
        for (String drink : Menu.getDrinks()) {
            assertTrue(Sprites.exists(Sprites.drink(drink)), drink);
        }
    }

    @Test
    public void everyCustomerLookAndInterfacePictureExists() {
        for (int i = 0; i < Sprites.CUSTOMER_LOOKS; i++) {
            assertTrue(Sprites.exists("customer" + i), "customer" + i);
            assertTrue(Sprites.exists("customer" + i + "_angry"),
                "angry " + i);
        }
        for (String name : new String[] { "scene", "heart", "clock",
            "calendar", "people", "trophy", "spilled", "logo" }) {
            assertTrue(Sprites.exists(name), name);
        }
    }

    @Test
    public void aCustomerAlwaysLooksTheSame() {
        assertEquals(Sprites.customer("Alex", false),
            Sprites.customer("Alex", false));
        assertTrue(Sprites.exists(Sprites.customer("Anyone At All", true)));
    }

    @Test
    public void missingPictureGivesAPlaceholderInsteadOfCrashing() {
        assertFalse(Sprites.exists("no_such_sprite"));
        assertFalse(Sprites.exists(null));
        assertNotNull(Sprites.get("no_such_sprite"));
        assertNotNull(Sprites.get(null));
        assertEquals(32, Sprites.icon("no_such_sprite", 2).getIconWidth());
    }
}
