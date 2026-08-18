package com.newmark.ehts;

import com.newmark.ehts.config.DotenvLoader;
import com.newmark.ehts.config.JdbcAuthNativeLib;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class EhtsApiApplication {

	public static void main(String[] args) {
		DotenvLoader.load();
		JdbcAuthNativeLib.prepare(); // Windows auth DLL for LocalDB integratedSecurity
		SpringApplication.run(EhtsApiApplication.class, args);
	}
}
