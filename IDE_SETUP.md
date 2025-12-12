# IntelliJ IDEA Setup Guide

This project is a Polyglot Gradle project using Java, Scala, Kotlin, and Clojure. Follow these steps
to set it up correctly in IntelliJ IDEA.

## Prerequisites

1. **IntelliJ IDEA Ultimate** (Recommended) or Community Edition.
2. **JDK 21** installed on your machine.

## Required Plugins

Before opening the project, verify you have the following plugins installed (Settings/Preferences ->
Plugins):

1. **Kotlin** (Bundled)
2. **Scala**
3. **Clojure-Kit** or **Cursive** (for Clojure support)

## Import Steps

1. **Open IntelliJ IDEA**.
2. Select **Open** or **Import Project**.
3. Navigate to the `event-intelligence-engine` folder and select it.
4. IntelliJ will detect the `build.gradle` file. Click **Open as Project**.

## Configuration

### 1. Verification of JDK

- Go to **File -> Project Structure -> Project**.
- Ensure **SDK** is set to **21**.
- Ensure **Language level** is set to **21 - Sealed types, pattern matching...**.

### 2. Gradle Sync

- Open the **Gradle** side panel (on the right).
- Click the **Reload All Gradle Projects** icon (refresh arrows).
- Wait for dependencies to download.

## Running the Application

### Via Gradle (Recommended)

You can run the application directly from the Gradle panel:
`Tasks -> application -> bootRun`

### Via Main Class

1. Navigate to `app/src/main/java/com/sam/app/EventIntelligenceEngineApplication.java`.
2. Right-click the class or the `main` method.
3. Select **Run 'EventIntelligenceEng...'**.

## Running Tests

1. Navigate to `tests/src/test/groovy/com/sam/tests/IntegrationSpec.groovy`.
2. Click the green play button next to the class name to run all tests with Spock.

## Troubleshooting

- **"Scala/Kotlin/Clojure class not found"**: Ensure the corresponding plugins are enabled and you
  have reloaded the Gradle project.
- **Lombok configuration**: If you use Lombok (not currently used, but common), ensure "Enable
  annotation processing" is checked in **Settings -> Build, Execution, Deployment -> Compiler ->
  Annotation Processors**.
