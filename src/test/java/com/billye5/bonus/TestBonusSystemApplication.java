package com.billye5.bonus;

import org.springframework.boot.SpringApplication;

public class TestBonusSystemApplication {

	public static void main(String[] args) {
		SpringApplication.from(BonusSystemApplication::main).with(TestcontainersConfiguration.class).run(args);
	}

}
