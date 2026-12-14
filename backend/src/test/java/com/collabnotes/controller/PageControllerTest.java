package com.collabnotes.controller;

import com.collabnotes.config.SecurityConfig;
import com.collabnotes.security.OriginValidationFilter;
import com.collabnotes.service.PageService;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.beans.factory.annotation.Autowired;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(PageController.class)
@Import({SecurityConfig.class, OriginValidationFilter.class})
class PageControllerTest {
    @Autowired MockMvc mockMvc;
    @MockBean PageService pageService;

    @Test
    void unauthenticatedPageRequestsAreRejected() throws Exception {
        mockMvc.perform(get("/api/v1/workspaces/00000000-0000-0000-0000-000000000001/pages"))
                .andExpect(status().isUnauthorized());
    }
}
