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

The `app` module is a Jetpack Compose + Material 3 sample. It displays the bitmap
created by `Bitmapji.create` and draws that same bitmap in a Compose `Canvas`
confetti animation, with system light/dark themes. The library itself remains
independent of Compose.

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
