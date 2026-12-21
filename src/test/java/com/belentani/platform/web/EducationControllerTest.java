package com.belentani.platform.web;

import java.io.IOException;
import java.nio.file.*;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class EducationControllerTest {
    @TempDir Path root;
    MockMvc mvc;
    static final String API = "/api/v1/education";

    @BeforeEach void setUp() throws IOException {
        Files.createDirectories(root.resolve("portals/demo"));
        Files.writeString(root.resolve("index.html"),
            "<a class=topic href='portals/demo/index.html#arte'>Diseño</a>");
        Files.writeString(root.resolve("portals/demo/index.html"),
            "<section id=arte>Teoría del color</section>");
        Files.writeString(root.resolve("fuentes.html"),
            "<details><summary>Arte · 1</summary><table><tbody><tr data-search>" +
            "<td>Museo</td><td>Óleo</td><td>CC0</td><td>omit</td></tr></tbody></table></details>");
        mvc = MockMvcBuilders.standaloneSetup(controller()).build();
    }

    private EducationController controller() throws IOException {
        return new EducationController(root.toString(), "127.0.0.1");
    }

    @Test void query() throws Exception {
        mvc.perform(get(API).param("q","COLOR diseno demo")).andExpect(status().isOk())
            .andExpect(jsonPath("$.total").value(1)).andExpect(jsonPath("$.items[0].title").value("Diseño"));
        mvc.perform(get(API).param("type","source").param("q","oleo"))
            .andExpect(jsonPath("$.items[0].detail").value("Óleo · CC0"));
    }

    @Test void pages() throws Exception {
        mvc.perform(get(API).param("offset","1").param("limit","1"))
            .andExpect(jsonPath("$.total").value(2)).andExpect(jsonPath("$.items[0].title").value("Museo"));
        mvc.perform(get(API).param("offset","2147483647")).andExpect(jsonPath("$.items").isEmpty());
    }

    @Test void bounds() throws Exception {
        for (String value : new String[]{"0","101","bad"}) {
            mvc.perform(get(API).param("limit",value)).andExpect(status().isBadRequest());
        }
        mvc.perform(get(API).param("offset","-1")).andExpect(status().isBadRequest());
        mvc.perform(get(API).param("q","x".repeat(161))).andExpect(status().isBadRequest());
        mvc.perform(get(API).param("type","other")).andExpect(status().isBadRequest());
    }

    @Test void disabledByDefault() throws Exception {
        MockMvcBuilders.standaloneSetup(new EducationController("", "0.0.0.0")).build()
            .perform(get(API)).andExpect(status().isNotFound());
        assertThrows(IllegalStateException.class, () -> new EducationController(root.toString(),"0.0.0.0"));
    }

    @Test void malformedPath() throws Exception {
        Files.writeString(root.resolve("index.html"),"<a class=topic href='../a'>bad</a>");
        assertThrows(IOException.class, this::controller);
    }
}
