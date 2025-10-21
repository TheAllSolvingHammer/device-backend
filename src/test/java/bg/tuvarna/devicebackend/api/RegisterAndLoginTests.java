package bg.tuvarna.devicebackend.api;


import bg.tuvarna.devicebackend.controllers.execptions.ErrorResponse;
import bg.tuvarna.devicebackend.services.DeviceService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;


@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
@ActiveProfiles("test")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class RegisterAndLoginTests {
    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private WebApplicationContext context;
    @Autowired
    private ObjectMapper mapper;

    @MockBean
    private DeviceService deviceService;

    private static String token;

    @Container
    static PostgreSQLContainer<?> postgres=new PostgreSQLContainer<>("postgres:16-alpine")
            .withDatabaseName("testdb")
            .withUsername("test")
            .withPassword("test");

    @DynamicPropertySource
    static void config(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username",  postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
        registry.add("spring.datasource.driver-class-name", () -> "org.postgresql.Driver");
    }

    @BeforeEach
    void init(){
        mockMvc = MockMvcBuilders
                .webAppContextSetup(context)
                .apply(springSecurity())
                .build();
    }
    @Test
    @Order(1)
    void userRegistrationSuccess() throws Exception {
        MvcResult registration1 = mockMvc.perform(post("/api/v1/users/registration")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                                        {
                                        "firstName": "Georgi",
                                        "lastName": "Ivanov",
                                        "email": "gosho@abv.bg",
                                        "phone": "0884985849",
                                        "username": "gosho123",
                                        "password": "Az$um_GOSHO123"
                                        }
                        """)).andReturn();
        assertEquals(200,registration1.getResponse().getStatus());
    }
    @Test
    @Order(2)
    void userRegistrationFail() throws Exception {
        MvcResult registration1 = mockMvc.perform(post("/api/v1/users/registration")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                                        {
                                        "firstName": "Georgi",
                                        "lastName": "Ivanov",
                                        "phone": "0884985849",
                                        "email": "gosho@abv.bg",
                                        "username": "gosho123",
                                        "password": "Az$um_GOSHO123"
                                        }
                        """)).andReturn();
        assertEquals(400,registration1.getResponse().getStatus());
        ErrorResponse errorResponse = mapper.readValue(registration1.getResponse().getContentAsString(), ErrorResponse.class);
        assertEquals("Email already taken",errorResponse.getError());
    }

}



