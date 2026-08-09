# TBDark

Unlock Taobao's built-in dark mode with Xposed.

TBDark does not recolor Taobao's UI manually. It enables Taobao's existing dark-mode implementation.

## Features

- Follow system
- Always dark
- Version-adaptive hooks using DexKit
- Cached hook resolution
- No modification of the Taobao APK or app data

## Requirements

- A compatible Xposed framework supporting modern API 102
- Taobao
- Module scope enabled for Taobao (`com.taobao.taobao`)

## Usage

1. Install TBDark.
2. Enable the module for Taobao.
3. Select Follow system or Always dark.
4. Restart Taobao.

## Implementation

Follow system unlocks Taobao's internal dark-mode enable state. Always dark additionally forces Taobao's internal system-dark state. DexKit finds these semantic targets dynamically and caches their descriptors by Taobao version and resolver schema; production code does not depend on current obfuscated class or method names.

## Project

[GitHub](https://github.com/byemaxx/TBDark) · Author: byemaxx

TBDark is an independent open-source project and is not affiliated with or endorsed by Taobao or Alibaba.
