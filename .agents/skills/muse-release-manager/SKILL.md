---
name: muse-release-manager
description: Manage the release process for the Muse project, including versioning, changelog generation, and pre-release verification. Use when preparing a new version tag or release for Android/iOS.
agents: [claude, gemini, cursor, copilot]
---

# Muse Release Manager

This skill automates the Standard Operating Procedure (SOP) for releasing new versions of the Muse application.

## Workflow: Prepare Release

Use this workflow to handle versioning and documentation for a new release.

### 1. Update Version Information
The version is controlled in `composeApp/build.gradle.kts` within the `finalizeDsl` block.

- **Action**: Locate `setUpStableVersion` and increment `major`, `minor`, or `patch` based on changes.
- **Action**: Increment `code` (versionCode) by 1.
- **Example**:
  ```kotlin
  extension.defaultConfig.setUpStableVersion(
      major = 0,
      minor = 2,
      patch = 1, // Incremented from 0
      code = 7,   // Incremented from 6
  )
  ```

### 2. Update Muse Module Version (CocoaPods)
In `muse/build.gradle.kts`, ensure the `cocoapods.version` matches the semantic version (`major.minor.patch`).

### 3. Generate Changelog
- **Path**: `fastlane/metadata/android/en-US/changelogs/`
- **Action**: Create a new file named `<versionCode>.txt` (e.g., `7.txt`).
- **Content**: Summarize key changes since the last release. Use `git log` to identify new features and fixes.

### 4. Database Check
Check if any `.sq` files in `muse/src/commonMain/sqldelight/` have changed. If so:
- Ensure the database version in the `sqldelight` config or relevant migration code is updated.

### 5. Sync Design Snapshot
Keep the versioned Open Design prototype in step with the release (see `docs/design/README.md`):
- **Action**: Update `docs/design/version.json` (`versionName`, `versionCode`, `tag`) to the version being released.
- **Action**: `tools/design/sync-from-open-design.sh` to copy the latest prototype into `docs/design/` and refresh the version link (it points at `https://github.com/kkoshin/Muse/releases/tag/<tag>`).
- **Action**: Run the screenshot tests (`MUSE_SCREENSHOT_DIR=build/od-compare/app ./gradlew :muse:testDebugUnitTest --tests '*ScreenshotTest*'`); update `*ScreenshotTest.kt` / `tools/design/pairs.json` when a screen or state changed.
- **Action**: Add a row for this version to the version table in `docs/design/README.md` (version, linked tag, design changes, Open Design run id).

## Workflow: Build & Verification

Use this workflow to ensure the project is stable before tagging.

### 1. Android Unit Tests
Run the Android unit tests only:
```bash
./gradlew :muse:testReleaseUnitTest
```

## Workflow: Finalize & Publish

### 1. Commit Changes
Commit the version updates, changelog and design snapshot together so the release tag carries the matching design:
```bash
git add composeApp/build.gradle.kts muse/build.gradle.kts fastlane/metadata/android/en-US/changelogs/ docs/design/
git commit -m "chore(release): Prepare release version <versionName> (<code>)"
```

### 2. Create Tag & Release Instructions
After pushing to main:
1. Create a Git Tag: `git tag -a v<versionName> -m "Release v<versionName>"`
2. Push Tag: `git push origin v<versionName>`
3. Draft GitHub Release on the repository page.

The release workflow (`.github/workflows/package.yml`) triggers on GitHub Release creation. It automatically attaches the signed F-Droid / GitHub Release APK and its R8 `mapping.txt` to that release (release assets contain only those two files). Manual `workflow_dispatch` runs only produce the `release-artifacts` Actions artifact. Google Play stays manual: the Play AAB is in the separate `play-aab` Actions artifact and is never attached to the GitHub Release.

## Workflow: Publish to Google Play

Google Play uses the signed **AAB** produced by the `package.yml` workflow (manual upload to Play Console; no Play API integration).

The AAB comes from the **`play` build type** (`./gradlew :composeApp:bundlePlay`), not `release`: the `release` variant keeps xcrash for GitHub Releases / F-Droid, while xcrash's prebuilt `.so` files are not 16 KB page aligned and Google Play rejects such bundles. Crash reporting for the Play build therefore comes from Google Play's **Android vitals** instead of the in-app crash log. The workflow asserts the Play AAB contains no xcrash and fails the build if it reappears.

1. Download the `play-aab` artifact from the release workflow run (`Muse-<version>.aab` + `mapping.txt`).
2. Play Console → Testing → Internal testing (first) or Production → create a new release → upload the AAB.
3. Upload `mapping.txt` as the deobfuscation file.
4. Paste release notes from `fastlane/metadata/android/en-US/changelogs/<versionCode>.txt`.
5. Review and roll out.

One-time Play Console setup, required GitHub secrets (`PLAY_KEYSTORE_*`), review tips, and Android developer verification (package-name + signing-key registration — submission is blocked until every signing key of the package name is registered): see [references/play-store-guide.md](references/play-store-guide.md).

## Reference Material
- Full manual checklist: [references/release-guide.md](references/release-guide.md).
- Google Play one-time setup, publish flow & Android developer verification: [references/play-store-guide.md](references/play-store-guide.md).
