# ShopApp

Native Android shopping-funnel prototype: 100% Jetpack Compose (Material3, Navigation3),
in-memory catalog/cart, simulated checkout, no backend.

## Testing

See [docs/testing.md](docs/testing.md) for the full testing strategy, PRD traceability, and
known gaps.

Quick reference:
- `./gradlew testDebugUnitTest` — local unit tests (business logic)
- `./gradlew connectedDebugAndroidTest` — instrumented UI / navigation / E2E tests (needs an emulator)
- `./gradlew jacocoTestReport` — unit-test coverage report

### Prerequisites

**1. Android SDK location.** Gradle needs the SDK path via a `local.properties` file (gitignored,
per-machine) or an `ANDROID_HOME` environment variable. If you see
`SDK location not found`, create `local.properties` in the module root:

```properties
sdk.dir=/absolute/path/to/Android/sdk   # e.g. ~/Library/Android/sdk on macOS
```

> Note: `local.properties` is **not** copied into git worktrees — each worktree needs its own.

**2. A running device for instrumented tests.** `connectedDebugAndroidTest` runs on an
**already-connected** device — Gradle does **not** auto-start an emulator. `No connected devices!`
means none is attached (`adb devices` is empty). Boot one first:

```bash
# boot a headless emulator and wait until it's ready
"$ANDROID_HOME/emulator/emulator" -avd <avd_name> -no-window -no-audio -no-snapshot &
adb wait-for-device
until [ "$(adb shell getprop sys.boot_completed 2>/dev/null | tr -d '\r')" = 1 ]; do sleep 3; done

./gradlew connectedDebugAndroidTest   # now the 25 instrumented tests run
```

List available AVDs with `emulator -list-avds`. Unit tests (`testDebugUnitTest`) run on the JVM
and need no device.
