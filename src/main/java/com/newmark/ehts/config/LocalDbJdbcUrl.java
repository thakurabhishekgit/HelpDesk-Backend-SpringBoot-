package com.newmark.ehts.config;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Resolves SQL Server LocalDB to a named-pipe JDBC URL.
 * JDBC cannot use {@code (localdb)\MSSQLLocalDB} the way .NET EF does;
 * it must connect via the instance pipe (avoids SQL Browser UDP 1434).
 */
public final class LocalDbJdbcUrl {
	private static final Pattern PIPE = Pattern.compile("Instance pipe name:\\s*(np:\\\\.+)", Pattern.CASE_INSENSITIVE);

	private LocalDbJdbcUrl() {}

	public static boolean needsLocalDbResolution(String url) {
		if (url == null || url.isBlank()) {
			return false;
		}
		String u = url.toLowerCase();
		// Already a named-pipe URL — use as-is
		if (u.contains("np:\\\\") || u.contains("://np:")) {
			return false;
		}
		return u.contains("instancename=mssqllocaldb") || u.contains("(localdb)");
	}

	public static String resolve(String urlOrMarker, String databaseName) {
		String pipe = resolvePipeName("MSSQLLocalDB");
		String db = databaseName == null || databaseName.isBlank() ? "EHTSDb" : databaseName;
		// JDBC named-pipe host form: np:\\.\pipe\LOCALDB#...\tsql\query
		return "jdbc:sqlserver://" + pipe
				+ ";databaseName=" + db
				+ ";encrypt=true;trustServerCertificate=true;integratedSecurity=true";
	}

	public static String extractDatabaseName(String url) {
		if (url == null) {
			return "EHTSDb";
		}
		Matcher m = Pattern.compile("(?i)databaseName=([^;]+)").matcher(url);
		if (m.find()) {
			return m.group(1).trim();
		}
		m = Pattern.compile("(?i)Database=([^;]+)").matcher(url);
		if (m.find()) {
			return m.group(1).trim();
		}
		return "EHTSDb";
	}

	public static String resolvePipeName(String instance) {
		runSqlLocalDb("start", instance);
		String info = runSqlLocalDb("info", instance);
		Matcher m = PIPE.matcher(info);
		if (!m.find()) {
			throw new IllegalStateException(
					"Could not resolve LocalDB pipe for instance '" + instance + "'. Output:\n" + info);
		}
		return m.group(1).trim();
	}

	private static String runSqlLocalDb(String... args) {
		try {
			ProcessBuilder pb = new ProcessBuilder();
			pb.command().add("sqllocaldb");
			pb.command().addAll(java.util.Arrays.asList(args));
			pb.redirectErrorStream(true);
			Process p = pb.start();
			StringBuilder out = new StringBuilder();
			try (BufferedReader r = new BufferedReader(new InputStreamReader(p.getInputStream(), StandardCharsets.UTF_8))) {
				String line;
				while ((line = r.readLine()) != null) {
					out.append(line).append('\n');
				}
			}
			if (!p.waitFor(30, TimeUnit.SECONDS)) {
				p.destroyForcibly();
				throw new IllegalStateException("sqllocaldb timed out");
			}
			return out.toString();
		} catch (IllegalStateException ex) {
			throw ex;
		} catch (Exception ex) {
			throw new IllegalStateException("Failed to run sqllocaldb. Is SQL Server LocalDB installed?", ex);
		}
	}
}
