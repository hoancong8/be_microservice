import org.springframework.boot.gradle.tasks.bundling.BootJar

plugins {
	`java-library`
}

dependencies {
	implementation("org.springframework.boot:spring-boot-starter-webmvc")
	implementation("org.springframework.boot:spring-boot-starter-oauth2-resource-server")
	compileOnly("io.minio:minio:8.5.17")
	compileOnly("org.projectlombok:lombok")
	annotationProcessor("org.projectlombok:lombok")
	api("org.springdoc:springdoc-openapi-starter-webmvc-api:3.2.1")
}

// common là thư viện dùng chung (không phải app chạy port), nên tắt bootJar và chỉ xuất jar thường
tasks.named<BootJar>("bootJar") {
	enabled = false
}

tasks.named<Jar>("jar") {
	enabled = true
}
