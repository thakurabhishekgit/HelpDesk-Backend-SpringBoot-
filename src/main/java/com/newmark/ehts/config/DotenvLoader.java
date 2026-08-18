package com.newmark.ehts.config;

import io.github.cdimascio.dotenv.Dotenv;

/**
 * Loads project-root {@code .env} into JVM system properties.
 * System properties win over leftover shell environment variables in Spring Boot,
 * so the checked-out {@code .env} is the source of truth for local runs.
 */
public final class DotenvLoader {
	private DotenvLoader() {}

	public static void load() {
		Dotenv dotenv = Dotenv.configure()
				.directory(System.getProperty("user.dir"))
				.ignoreIfMalformed()
				.ignoreIfMissing()
				.load();

		dotenv.entries().forEach(entry -> {
			String key = entry.getKey();
			String value = entry.getValue();
			if (value != null) {
				System.setProperty(key, value);
			}
		});
	}
}
