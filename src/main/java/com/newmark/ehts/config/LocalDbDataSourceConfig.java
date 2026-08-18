package com.newmark.ehts.config;

import com.microsoft.sqlserver.jdbc.SQLServerDataSource;
import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

import javax.sql.DataSource;
import java.sql.Connection;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * LocalDB DataSource matching SSMS {@code (localdb)\MSSQLLocalDB} + Integrated Security.
 */
@Configuration
public class LocalDbDataSourceConfig {
	private static final Logger log = LoggerFactory.getLogger(LocalDbDataSourceConfig.class);
	private static final Pattern PAIR = Pattern.compile("(?i)([^=;]+)=([^;]*)");

	@Bean
	@Primary
	@ConditionalOnProperty(name = "ehts.datasource.localdb", havingValue = "true", matchIfMissing = false)
	DataSource localDbDataSource(
			@Value("${DB_CONNECTION:}") String adoNetConnection,
			@Value("${DB_URL:}") String jdbcUrl,
			@Value("${spring.datasource.hikari.maximum-pool-size:10}") int maxPool,
			@Value("${spring.datasource.hikari.connection-timeout:60000}") long connectionTimeout) {

		JdbcAuthNativeLib.prepare();
		ConnectionSettings settings = parse(adoNetConnection, jdbcUrl);

		// Ensure LocalDB is running (same as SSMS first-connect spin-up)
		LocalDbJdbcUrl.resolvePipeName(settings.instanceName());

		SQLServerDataSource mssql = new SQLServerDataSource();
		// Prefer (localdb)\Instance — supported by recent mssql-jdbc for LocalDB
		mssql.setServerName("(localdb)\\" + settings.instanceName());
		mssql.setDatabaseName(settings.databaseName());
		mssql.setIntegratedSecurity(true);
		mssql.setEncrypt(Boolean.toString(settings.encrypt()));
		mssql.setTrustServerCertificate(settings.trustServerCertificate());
		mssql.setLoginTimeout(60);
		mssql.setApplicationName("ehts-api-localdb");

		log.info("LocalDB DataSource for (localdb)\\{} database {}", settings.instanceName(), settings.databaseName());

		HikariConfig hikari = new HikariConfig();
		hikari.setDataSource(mssql);
		hikari.setMaximumPoolSize(maxPool);
		hikari.setConnectionTimeout(Math.max(connectionTimeout, 60_000L));
		hikari.setPoolName("ehts-localdb");
		hikari.setInitializationFailTimeout(60_000L);

		HikariDataSource ds = new HikariDataSource(hikari);
		try (Connection probe = ds.getConnection()) {
			log.info("LocalDB probe OK ({})", probe.getMetaData().getURL());
		} catch (Exception first) {
			log.warn("Direct (localdb) connect failed ({}), retrying localhost\\instanceName", first.getMessage());
			ds.close();
			ds = connectViaLocalhostInstance(settings, maxPool, connectionTimeout);
		}
		return ds;
	}

	private static HikariDataSource connectViaLocalhostInstance(
			ConnectionSettings settings, int maxPool, long connectionTimeout) {
		SQLServerDataSource mssql = new SQLServerDataSource();
		mssql.setServerName("localhost");
		mssql.setInstanceName(settings.instanceName());
		mssql.setDatabaseName(settings.databaseName());
		mssql.setIntegratedSecurity(true);
		mssql.setEncrypt(Boolean.toString(settings.encrypt()));
		mssql.setTrustServerCertificate(settings.trustServerCertificate());
		mssql.setLoginTimeout(60);
		mssql.setApplicationName("ehts-api-localdb");

		HikariConfig hikari = new HikariConfig();
		hikari.setDataSource(mssql);
		hikari.setMaximumPoolSize(maxPool);
		hikari.setConnectionTimeout(Math.max(connectionTimeout, 60_000L));
		hikari.setPoolName("ehts-localdb");

		HikariDataSource ds = new HikariDataSource(hikari);
		try (Connection probe = ds.getConnection()) {
			log.info("LocalDB probe OK via localhost\\{} ({})", settings.instanceName(), probe.getMetaData().getURL());
		} catch (Exception ex) {
			ds.close();
			throw new IllegalStateException(
					"""
					Cannot connect to LocalDB ((localdb)\\%s / %s) with JDBC + Windows auth.
					Confirm SSMS opens that DB, LocalDB is running (`sqllocaldb start MSSQLLocalDB`),
					and mssql-jdbc_auth x64 DLL is loaded.
					Root error: %s
					""".formatted(settings.instanceName(), settings.databaseName(), ex.getMessage()),
					ex);
		}
		return ds;
	}

	static ConnectionSettings parse(String adoNet, String jdbcUrl) {
		String database = "EHTSDb";
		String instance = "MSSQLLocalDB";
		boolean encrypt = true;
		boolean trust = true;

		String source = firstNonBlank(adoNet, jdbcUrl);
		if (source != null) {
			Matcher m = PAIR.matcher(source);
			while (m.find()) {
				String key = m.group(1).trim().toLowerCase(Locale.ROOT);
				String value = m.group(2).trim();
				switch (key) {
					case "database", "databasename", "initial catalog" -> database = value;
					case "encrypt" -> encrypt = isTrue(value);
					case "trustservercertificate" -> trust = isTrue(value);
					case "data source", "server", "servername" -> {
						int slash = value.lastIndexOf('\\');
						if (slash >= 0 && slash < value.length() - 1) {
							instance = value.substring(slash + 1).trim();
						}
					}
					case "instancename" -> instance = value;
					default -> { }
				}
			}
		}
		return new ConnectionSettings(database, instance, encrypt, trust);
	}

	private static boolean isTrue(String value) {
		return "true".equalsIgnoreCase(value) || "yes".equalsIgnoreCase(value) || "1".equals(value);
	}

	private static String firstNonBlank(String a, String b) {
		if (a != null && !a.isBlank()) {
			return a;
		}
		return b;
	}

	record ConnectionSettings(String databaseName, String instanceName, boolean encrypt, boolean trustServerCertificate) {}
}
