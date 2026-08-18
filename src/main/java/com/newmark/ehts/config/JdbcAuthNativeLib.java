package com.newmark.ehts.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.stream.Stream;

/**
 * Windows integrated auth for mssql-jdbc needs {@code mssql-jdbc_auth-*.x64.dll}.
 * Loads it explicitly (changing {@code java.library.path} after JVM start is unreliable).
 */
public final class JdbcAuthNativeLib {
	private static final Logger log = LoggerFactory.getLogger(JdbcAuthNativeLib.class);
	private static boolean loaded;

	private JdbcAuthNativeLib() {}

	public static synchronized void prepare() {
		if (loaded) {
			return;
		}
		Path[] roots = new Path[] {
				Path.of(System.getProperty("user.home"), "tools", "mssql-jdbc-auth", "x64"),
				Path.of(System.getProperty("user.home"), "tools", "mssql-jdbc-auth"),
				Path.of(System.getProperty("user.dir"), "native"),
				Path.of(System.getProperty("user.dir"), "lib")
		};
		for (Path root : roots) {
			if (!Files.isDirectory(root)) {
				continue;
			}
			try (Stream<Path> walk = Files.walk(root, 3)) {
				Path dll = walk
						.filter(p -> {
							String n = p.getFileName().toString().toLowerCase();
							return n.startsWith("mssql-jdbc_auth") && n.endsWith(".x64.dll");
						})
						.findFirst()
						.orElse(null);
				if (dll == null) {
					try (Stream<Path> walk2 = Files.walk(root, 3)) {
						dll = walk2
								.filter(p -> {
									String n = p.getFileName().toString().toLowerCase();
									return n.startsWith("mssql-jdbc_auth") && n.endsWith(".dll")
											&& !n.contains(".x86.");
								})
								.findFirst()
								.orElse(null);
					}
				}
				if (dll != null) {
					String abs = dll.toAbsolutePath().toString();
					System.load(abs);
					loaded = true;
					log.info("Loaded mssql-jdbc integrated-auth native library: {}", abs);
					return;
				}
			} catch (UnsatisfiedLinkError | IOException ex) {
				log.warn("Failed loading mssql-jdbc auth DLL from {}: {}", root, ex.getMessage());
			}
		}
		log.warn("No mssql-jdbc_auth x64 DLL found — LocalDB integratedSecurity will fail. "
				+ "Place DLL under %USERPROFILE%\\tools\\mssql-jdbc-auth\\x64\\");
	}
}
