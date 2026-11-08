plugins {
	java
	kotlin("jvm") version "2.4.21"
	id("org.springframework.boot") version "3.5.16"
	id("io.spring.dependency-management") version "1.1.7"
}

group = "com.parkingpartner"
version = "0.0.1-SNAPSHOT"

java {
	toolchain {
		languageVersion = JavaLanguageVersion.of(25)
	}
}

repositories {
	mavenCentral()
}

// Keep Spring Boot's managed Kotlin version in line with the Kotlin plugin.
extra["kotlin.version"] = "2.4.21"
// mockito-kotlin 6.4 is built against Mockito 5.23; Boot 3.5 would otherwise pin 5.17.
extra["mockito.version"] = "5.23.0"

// Mockito attaches as a Java agent; declaring it avoids the JDK 21+ dynamic-agent warning.
val mockitoAgent = configurations.create("mockitoAgent")

dependencies {
	implementation("org.springframework.boot:spring-boot-starter")

	// Lombok: compile-time only, generates code into the Java classes (version managed by Boot)
	compileOnly("org.projectlombok:lombok")
	annotationProcessor("org.projectlombok:lombok")

	// JUnit 5 (Jupiter), Mockito, AssertJ, Spring Test
	testImplementation("org.springframework.boot:spring-boot-starter-test")
	// Kotlin-friendly Mockito API: whenever(...), mock<T>(), null-safe any()
	testImplementation("org.mockito.kotlin:mockito-kotlin:6.4.0")
	testRuntimeOnly("org.junit.platform:junit-platform-launcher")
	mockitoAgent("org.mockito:mockito-core") { isTransitive = false }
}

tasks.test {
	useJUnitPlatform()
	jvmArgs("-javaagent:${mockitoAgent.asPath}")
	testLogging {
		events("passed", "skipped", "failed")
	}
}
