package com.billye5.bonus;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

@Import(TestcontainersConfiguration.class)
@SpringBootTest
class BonusSystemApplicationTests {

	@Test
	void contextLoads() {
	}

}
