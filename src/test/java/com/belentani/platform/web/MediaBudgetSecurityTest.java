package com.belentani.platform.web;

import com.belentani.platform.config.SecurityConfig;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(GkBudgetController.class)
@Import(SecurityConfig.class)
class MediaBudgetSecurityTest {
    @Autowired MockMvc mvc;

    @Test void allowsRenderBudget() throws Exception {
        mvc.perform(get("/api/v1/media-budget/render").param("width","1920").param("height","1080"))
            .andExpect(status().isOk()).andExpect(jsonPath("$.scale").value(1.0));
    }
    @Test void allowsCompressedTexture() throws Exception {
        mvc.perform(get("/api/v1/media-budget/texture-compressed").param("width","5").param("height","5"))
            .andExpect(status().isOk()).andExpect(jsonPath("$.bytes").value(64));
    }
    @Test void validatesDimensions() throws Exception {
        mvc.perform(get("/api/v1/media-budget/render").param("width","0").param("height","1080"))
            .andExpect(status().isBadRequest());
    }
}
