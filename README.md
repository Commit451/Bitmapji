# Bitmapji

Emoji as Bitmap for Android.

[![Build](https://github.com/Commit451/Bitmapji/actions/workflows/ci.yml/badge.svg)](https://github.com/Commit451/Bitmapji/actions/workflows/ci.yml)
[![Maven Central](https://img.shields.io/maven-central/v/com.commit451/bitmapji.svg?label=Maven%20Central)](https://central.sonatype.com/artifact/com.commit451/bitmapji)

## Dependency

Add `mavenCentral()` to your dependency repositories, then use the latest published version:

```kotlin
dependencies {
    implementation("com.commit451:bitmapji:1.0.1")
}
```

The library supports Android API 16 and newer. The sample app requires API 23 because of its current AndroidX UI dependencies.

## Usage

```kotlin
val size = resources.getDimensionPixelSize(R.dimen.bitmap_size)
val bitmap = Bitmapji.create(
    this,
    "🔥",
    size.toFloat()
)
imageView.setImageBitmap(bitmap)
```

Call `create` on the main thread, as it measures and draws an Android `TextView`. The size is the text size in pixels, not a fixed square bitmap size. Emoji appearance and availability depend on the device's system font.

## Building

Use JDK 21 and an Android SDK with platform 37 (`platforms;android-37.0`). Set `ANDROID_HOME` or put `sdk.dir=/path/to/android/sdk` in an untracked `local.properties` file.

```shell
./gradlew build lintRelease :bitmapji:publishToMavenLocal
```

This builds the library and sample, runs native-graphics Robolectric regression tests, checks debug and release lint, and publishes the release AAR, sources, Dokka API documentation, POM, and Gradle metadata to your local Maven repository. No signing or Central credentials are needed. The development version is `1.0.2-SNAPSHOT`; the dependency example above remains the latest published release until a new release is made.

The build uses Gradle 9.9.3, Android Gradle Plugin 9.5.3 with built-in Kotlin 2.5.0, and Java/Kotlin 17 bytecode. Consumers of the next release should use a compatible modern Kotlin/Android toolchain. The existing `Bitmapji.create(Context, String, Float)` API, including its Java static entry point, is unchanged.

## Publishing to Maven Central

Publishing uses the Sonatype Central Portal through `com.vanniktech.maven.publish`, not the retired OSSRH staging service.

Configure these GitHub Actions secrets for this repository (or make the corresponding organization secrets available to it):

- `MAVEN_CENTRAL_USERNAME`: Central Portal user-token username.
- `MAVEN_CENTRAL_PASSWORD`: Central Portal user-token password, not the account login password.
- `SIGNING_PRIVATE_KEY`: ASCII-armored private GPG key; its public key must be available on a supported keyserver.
- `SIGNING_PASSWORD`: password for that signing key, if it is passphrase-protected.

The Portal account must have permission to publish the `com.commit451` namespace. Push a numeric version tag such as `1.0.2` to run the release workflow. It validates the tag, builds/tests/lints the tagged code, then signs and publishes the release. The tag is passed as `-PVERSION_NAME` without rewriting `gradle.properties`.

For an intentional manual release, supply the corresponding `ORG_GRADLE_PROJECT_mavenCentralUsername`, `ORG_GRADLE_PROJECT_mavenCentralPassword`, `ORG_GRADLE_PROJECT_signingInMemoryKey`, and `ORG_GRADLE_PROJECT_signingInMemoryKeyPassword` environment variables securely, then run:

```shell
RELEASE_SIGNING_ENABLED=true ./gradlew :bitmapji:publishAndReleaseToMavenCentral \
    -PVERSION_NAME=1.0.2 --no-configuration-cache
```

This command publishes a real, immutable release; use `publishToMavenLocal` when checking artifacts instead. Never commit credentials or signing keys.

License
--------

    Copyright 2022 Commit 451

    Licensed under the Apache License, Version 2.0 (the "License");
    you may not use this file except in compliance with the License.
    You may obtain a copy of the License at

       http://www.apache.org/licenses/LICENSE-2.0

    Unless required by applicable law or agreed to in writing, software
    distributed under the License is distributed on an "AS IS" BASIS,
    WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
    See the License for the specific language governing permissions and
    limitations under the License.
