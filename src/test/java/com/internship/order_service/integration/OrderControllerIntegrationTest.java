package com.internship.order_service.integration;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.tomakehurst.wiremock.WireMockServer;
import com.github.tomakehurst.wiremock.client.WireMock;
import com.internship.order_service.dto.OrderDTO;
import com.internship.order_service.dto.OrderItemDTO;
import com.internship.order_service.dto.OrderWithUserDTO;
import com.internship.order_service.model.OrderStatus;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.List;
import java.util.UUID;

import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.options;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
@ActiveProfiles("test")
class OrderControllerIntegrationTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:15-alpine")
            .withDatabaseName("orders")
            .withUsername("postgres")
            .withPassword("admin");

    static WireMockServer wireMock;

    @Autowired
    MockMvc mockMvc;

    @Autowired
    ObjectMapper objectMapper;

    @BeforeAll
    static void startWireMock() {
        wireMock = new WireMockServer(options().port(0));
        wireMock.start();
        WireMock.configureFor("localhost", wireMock.port());
        System.setProperty("user.service.base-url", "http://localhost:" + wireMock.port());
    }

    @AfterAll
    static void stopWireMock() {
        if (wireMock != null) wireMock.stop();
    }

    @BeforeEach
    void setup() throws Exception {
        stubFor(get(urlPathMatching("/101FM/users/.*")).willReturn(aResponse().withStatus(200)
                .withHeader("Content-Type", "application/json")
                .withBody(objectMapper.writeValueAsString(new OrderWithUserDTO.UserDTO(UUID.randomUUID(), "John", "Doe", "john@mail.com")))));
        stubFor(get(urlPathMatching("/101FM/users/email/.*")).willReturn(aResponse().withStatus(200)
                .withHeader("Content-Type", "application/json")
                .withBody(objectMapper.writeValueAsString(new OrderWithUserDTO.UserDTO(UUID.randomUUID(), "John", "Doe", "john@mail.com")))));

        // Ensure items exist
        UUID itemA = insertItem("USB Cable", 999);
        UUID itemB = insertItem("Keyboard", 4990);
    }

    @Test
    void createAndGet() throws Exception {
        UUID item = insertItem("Mouse", 1990);
        OrderDTO dto = new OrderDTO();
        dto.setUserEmail("john@mail.com");
        dto.setStatus(OrderStatus.NEW);
        dto.setItems(List.of(new OrderItemDTO(null, item, 2)));

        MvcResult res = mockMvc.perform(MockMvcRequestBuilders.post("/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isCreated())
                .andReturn();

        OrderWithUserDTO created = objectMapper.readValue(res.getResponse().getContentAsString(), OrderWithUserDTO.class);
        assertThat(created.getUser()).isNotNull();
        assertThat(created.getItems()).hasSize(1);

        mockMvc.perform(MockMvcRequestBuilders.get("/orders/{id}", created.getId()))
                .andExpect(status().isOk());
    }

    private UUID insertItem(String name, int priceCents) throws Exception {
        String sql = "insert into items(name, price) values ('" + name + "', " + (priceCents/100.0) + ") returning id";
        String out = postgres.execInContainer("bash", "-lc", "psql -U postgres -d orders -t -A -c \"" + sql + "\"")
                .getStdout();
        String id = out.replace("\r", "\n").trim().split("\n")[0].trim();
        return UUID.fromString(id);
    }
}