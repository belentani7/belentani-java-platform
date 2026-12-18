package com.belentani.platform.web;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class CatalogControllerTest {
    private final CatalogController controller = new CatalogController();

    @Test void returnsProducts() { assertEquals(6, controller.catalog("").size()); }
    @Test void filtersIgnoringCase() {
        assertEquals("secure-t", controller.catalog("CIBERSEGURIDAD").getFirst().id());
    }
    @Test void filtersIgnoringAccents() {
        assertTrue(controller.catalog("educacion tecnologica").stream()
                .anyMatch(p -> p.id().equals("open-school")));
    }
    @Test void ignoresSurroundingWhitespace() {
        assertEquals(controller.catalog("judas"), controller.catalog("  JUDAS  "));
    }
    @Test void handlesNullAndBlank() {
        assertEquals(controller.catalog(""), controller.catalog(null));
        assertEquals(controller.catalog(""), controller.catalog("   "));
    }
    @Test void noMatches() { assertTrue(controller.catalog("unavailable").isEmpty()); }
    @Test void returnsImmutableResults() {
        assertThrows(UnsupportedOperationException.class, () -> controller.catalog("").clear());
        assertThrows(UnsupportedOperationException.class, () -> controller.catalog("judas").clear());
    }
}
