package com.newmark.ehts.config;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.env.EnvironmentPostProcessor;
import org.springframework.core.Ordered;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.MapPropertySource;

import java.util.HashMap;
import java.util.Map;

/**
 * Optional LocalDB named-pipe rewrite. Skipped when {@code EHTS_LOCALDB=false} (Azure SQL mode).
 */
public class LocalDbEnvironmentPostProcessor implements EnvironmentPostProcessor, Ordered {

	@Override
	public void postProcessEnvironment(ConfigurableEnvironment environment, SpringApplication application) {
		DotenvLoader.load();

		String localDb = firstNonBlank(
				System.getProperty("EHTS_LOCALDB"),
				environment.getProperty("EHTS_LOCALDB"),
				environment.getProperty("ehts.datasource.localdb"));
		if (localDb != null && !"true".equalsIgnoreCase(localDb)) {
			return;
		}

		String dbUrl = firstNonBlank(
				environment.getProperty("DB_URL"),
				environment.getProperty("spring.datasource.url"));

		if (!LocalDbJdbcUrl.needsLocalDbResolution(dbUrl)) {
			return;
		}

		String database = LocalDbJdbcUrl.extractDatabaseName(dbUrl);
		String resolved = LocalDbJdbcUrl.resolve(dbUrl, database);

		Map<String, Object> map = new HashMap<>();
		map.put("spring.datasource.url", resolved);
		map.put("DB_URL", resolved);
		environment.getPropertySources().addFirst(new MapPropertySource("localDbResolved", map));
		System.out.println("Resolved LocalDB JDBC URL via named pipe for database " + database);
	}

	@Override
	public int getOrder() {
		return Ordered.HIGHEST_PRECEDENCE + 10;
	}

	private static String firstNonBlank(String... values) {
		if (values == null) {
			return null;
		}
		for (String v : values) {
			if (v != null && !v.isBlank()) {
				return v;
			}
		}
		return null;
	}
}
