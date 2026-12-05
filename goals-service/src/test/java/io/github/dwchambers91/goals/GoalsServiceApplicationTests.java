package io.github.dwchambers91.goals;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

// starts the whole app the slowest kind of test
// if any bean cant be created or wired together this fails
// thats the only thing it checks so the method body is empty on purpose
@SpringBootTest
class GoalsServiceApplicationTests {

	@Test
	void contextLoads() {
	}

}
