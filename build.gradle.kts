import org.gradle.api.plugins.JavaPluginExtension

plugins {
	id("org.springframework.boot") version "4.2.0" apply false
	id("io.spring.dependency-management") version "1.1.7" apply false
}

subprojects {
	apply(plugin = "java")
	apply(plugin = "org.springframework.boot")
	apply(plugin = "io.spring.dependency-management")

	group = "com.example"
	version = "0.0.1-SNAPSHOT"

	extensions.configure<JavaPluginExtension> {
		toolchain {
			languageVersion = JavaLanguageVersion.of(17)
		}
	}

	repositories {
		mavenCentral()
	}

	tasks.withType<Test> {
		useJUnitPlatform()
		// Nạp biến từ .env cục bộ (nếu có) để test không cần lưu mật khẩu mặc định vào Git
		val envFile = rootProject.file(".env")
		if (envFile.exists()) {
			val envMap = envFile.readLines()
				.map { it.trim() }
				.filter { it.isNotEmpty() && !it.startsWith("#") && it.contains("=") }
				.associate { line ->
					val idx = line.indexOf('=')
					line.substring(0, idx).trim() to line.substring(idx + 1).trim()
				}
			environment(envMap)
			envMap["POSTGRES_USER"]?.let { environment("DB_USER", it) }
			envMap["POSTGRES_PASSWORD"]?.let { environment("DB_PASSWORD", it) }
			envMap["MINIO_ROOT_USER"]?.let { environment("MINIO_ACCESS_KEY", it) }
			envMap["MINIO_ROOT_PASSWORD"]?.let { environment("MINIO_SECRET_KEY", it) }
		}
	}
}
