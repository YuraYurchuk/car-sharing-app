package car.sharing.app.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.containers.MySQLContainer;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.MOCK)
@AutoConfigureMockMvc
public abstract class AbstractControllerTest {

    protected static final MySQLContainer<?> mysqlContainer = new MySQLContainer<>("mysql:8.0")
            .withDatabaseName("test_db")
            .withUsername("test_user")
            .withPassword("test_password");

    static {
        mysqlContainer.start();
    }

    @Autowired
    protected MockMvc mockMvc;

    @Autowired
    protected ObjectMapper objectMapper;

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", mysqlContainer::getJdbcUrl);
        registry.add("spring.datasource.username", mysqlContainer::getUsername);
        registry.add("spring.datasource.password", mysqlContainer::getPassword);
        registry.add("spring.jpa.hibernate.ddl-auto", () -> "validate");

        registry.add("DB_DATABASE", () -> "test_db");
        registry.add("DB_USERNAME", mysqlContainer::getUsername);
        registry.add("DB_PASSWORD", mysqlContainer::getPassword);

        registry.add("JWT_SECRET",
                () -> "SecretKeyForJwtSigningMustBeLong"
                        + "EnoughToSatisfyTheAlgorithmRequirements2026");

        registry.add("TELEGRAM_BOT_TOKEN", () -> "123456:mock_token_for_tests");
        registry.add("TELEGRAM_BOT_NAME", () -> "mock_bot_name");
        registry.add("TELEGRAM_CHAT_ID", () -> "123456789");

        registry.add("STRIPE_SECRET_KEY",
                () -> "sk_test_mock_key_for_integration_testing_purposes_only_2026");
        registry.add("STRIPE_SUCCESS_URL", () -> "http://localhost:8080/payments/success");
        registry.add("STRIPE_CANCEL_URL", () -> "http://localhost:8080/payments/cancel");
    }
}
