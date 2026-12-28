
package com.minicart.auth;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

@SpringBootTest
@TestPropertySource(properties = { "spring.datasource.url=jdbc:h2:mem:testdb",
		"spring.datasource.driver-class-name=org.h2.Driver", "spring.datasource.username=sa",
		"spring.datasource.password=", "spring.jpa.hibernate.ddl-auto=create-drop",
		"app.jwt.secret=VGhpc0lzQVRlc3RTZWNyZXRLZXlGb3JNaW5pQ2FydDEyMzQ1Njc4OTA=" })
class AuthServiceApplicationTests {

	@Test
	void contextLoads() {
	}
}
