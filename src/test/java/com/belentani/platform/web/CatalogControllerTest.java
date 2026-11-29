package com.belentani.platform.web;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class CatalogControllerTest {
    private final CatalogController controller = new CatalogController();

    @Test void returnsProducts() {
        assertEquals(2, controller.catalog("").size());
    }

    @Test void acceptsNullAndWhitespace() {
        assertEquals(controller.catalog(""), controller.catalog(null));
        assertEquals(controller.catalog(""), controller.catalog("   "));
    }

    @Test void filtersIgnoringCaseAndPadding() {
        assertEquals("secure-t", controller.catalog("  CYBERSECURITY  ").get(0).id());
    }

    @Test void findsById() {
        assertEquals("open-school", controller.catalog("open-school").get(0).id());
    }

    @Test void noMatches() {
        assertTrue(controller.catalog("unavailable").isEmpty());
    }
}
