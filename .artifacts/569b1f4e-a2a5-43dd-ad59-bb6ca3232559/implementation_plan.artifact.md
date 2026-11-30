# Fix Kotlin Daemon Crash

The "Connection to the Kotlin daemon has been unexpectedly lost" error typically indicates that the Kotlin daemon (where `kapt` runs) has crashed, usually due to an `OutOfMemoryError` or JVM instability.

## Proposed Changes

### Build Configuration

#### [MODIFY] [gradle.properties](file:///C:/Users/USER/AndroidStudioProjects/SignalRoute/gradle.properties)

- Increase the Gradle heap size (`org.gradle.jvmargs`) to 4GB to provide more headroom for build tasks.
- Explicitly set the memory for the Kotlin daemon using `kotlin.daemon.jvm.options` to ensure it has enough memory to handle `kapt` processing.

## Verification Plan

### Automated Tests
- Run the failing task: `./gradlew :app:kaptGenerateStubsDebugKotlin` to verify the daemon no longer crashes.
- Run a full build: `./gradlew assembleDebug`.
