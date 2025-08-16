package com.jg.happyhour

import com.jg.happyhour.config.TestConfig
import org.junit.jupiter.api.Test
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.context.annotation.Import
import org.springframework.test.context.ActiveProfiles

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Import(TestConfig::class)
@ActiveProfiles("test")
class HappyHourApplicationTests {

    @Test
    fun contextLoads() {
        // Just test that the application context loads successfully
    }
}
