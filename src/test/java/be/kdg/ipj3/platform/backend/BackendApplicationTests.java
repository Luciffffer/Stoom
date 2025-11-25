package be.kdg.ipj3.platform.backend;

import be.kdg.ipj3.platform.backend.config.TestContainersConfig;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

@SpringBootTest
@Import(TestContainersConfig.class)
class BackendApplicationTests {

    @Test
    void contextLoads() {
    }
}