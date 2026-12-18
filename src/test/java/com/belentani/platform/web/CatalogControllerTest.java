package com.belentani.platform.web;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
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
    @Test void filtersMusicIgnoringDiacritics() {
        assertTrue(controller.catalog("MUSICA").stream().anyMatch(p -> p.id().equals("judas-experience")));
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

    @Test void exposesCatalogAsJsonOverHttp() throws Exception {
        MockMvc mvc = MockMvcBuilders.standaloneSetup(controller).build();
        mvc.perform(get("/api/v1/catalog").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.length()").value(6))
                .andExpect(jsonPath("$[0].id").value("judas-experience"))
                .andExpect(jsonPath("$[0].name").isString())
                .andExpect(jsonPath("$[0].category").isString())
                .andExpect(jsonPath("$[0].description").isString())
                .andExpect(jsonPath("$[0].url").isString())
                .andExpect(jsonPath("$[0].badge").isString());
    }

    @Test void exposesFilteredAndEmptyResultsOverHttp() throws Exception {
        MockMvc mvc = MockMvcBuilders.standaloneSetup(controller).build();
        mvc.perform(get("/api/v1/catalog").param("q", "EDUCACION TECNOLOGICA"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value("open-school"));
        mvc.perform(get("/api/v1/catalog").param("q", "unavailable"))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));
    }
}
