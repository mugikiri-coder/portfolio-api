package com.protfolio.api.demo;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = {
        "jwt.secret=test-secret-key-test-secret-key-1234567890"
})
class DemoApplicationTests {

	@Test
	void contextLoads() {
	}

}
