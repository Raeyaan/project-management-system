package com.example.projectmanagement;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class ProjectManagementApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void contextLoadsAndHelloEndpointResponds() throws Exception {
        mockMvc.perform(get("/hello").param("name", "Spring"))
                .andExpect(status().isOk())
                .andExpect(content().string("Hello Spring!"));
    }

    @Test
    void clientRestCrudLifecycle() throws Exception {
        mockMvc.perform(get("/api/clients"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(1))));

        String createPayload = """
                {
                  "name": "Acme Corp",
                  "email": "acme.test@example.com",
                  "contactNumber": "555-123-4567"
                }
                """;

        MvcResult created = mockMvc.perform(post("/api/clients")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createPayload))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id", notNullValue()))
                .andExpect(jsonPath("$.name").value("Acme Corp"))
                .andReturn();

        JsonNode body = objectMapper.readTree(created.getResponse().getContentAsString());
        long id = body.get("id").asLong();

        mockMvc.perform(get("/api/clients/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("acme.test@example.com"));

        String updatePayload = """
                {
                  "name": "Acme Updated",
                  "email": "acme.updated@example.com",
                  "contactNumber": "555-123-4567"
                }
                """;

        mockMvc.perform(put("/api/clients/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updatePayload))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Acme Updated"));

        mockMvc.perform(delete("/api/clients/{id}", id))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/clients/{id}", id))
                .andExpect(status().isNotFound());
    }

    @Test
    void developerRestCrudLifecycle() throws Exception {
        String createPayload = """
                {
                  "name": "Jane Doe",
                  "email": "jane.dev@example.com",
                  "skillSet": "Java, Spring Boot, Maven"
                }
                """;

        MvcResult created = mockMvc.perform(post("/api/developers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createPayload))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.skillSet").value("Java, Spring Boot, Maven"))
                .andReturn();

        long id = objectMapper.readTree(created.getResponse().getContentAsString()).get("id").asLong();

        mockMvc.perform(delete("/api/developers/{id}", id))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/developers/{id}", id))
                .andExpect(status().isNotFound());
    }

    @Test
    void projectManagerRestCrudLifecycle() throws Exception {
        String createPayload = """
                {
                  "name": "Alex Manager",
                  "email": "alex.pm@example.com",
                  "experience": "6"
                }
                """;

        MvcResult created = mockMvc.perform(post("/api/project-managers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createPayload))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Alex Manager"))
                .andReturn();

        long id = objectMapper.readTree(created.getResponse().getContentAsString()).get("id").asLong();

        mockMvc.perform(delete("/api/project-managers/{id}", id))
                .andExpect(status().isNoContent());
    }

    @Test
    void seededProjectsAndBugsAreAccessibleAndUnknownIdsReturn404() throws Exception {
        mockMvc.perform(get("/api/projects"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(3))));

        mockMvc.perform(get("/api/project-bugs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(3))));

        mockMvc.perform(get("/api/projects/999999"))
                .andExpect(status().isNotFound());

        mockMvc.perform(get("/api/project-bugs/999999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void thymeleafWebViewsRenderSuccessfully() throws Exception {
        for (String path : new String[]{"/", "/clients", "/developers", "/projects", "/project-managers", "/project-bugs"}) {
            mockMvc.perform(get(path))
                    .andExpect(status().isOk());
        }
    }
}
