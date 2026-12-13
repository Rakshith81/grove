# Releasing Grove

Grove is distributed as a signed APK through GitHub Releases. Obtainium watches
the releases page and notifies the phone when a new version appears.

## Signing

- Release keystore: `../keys/grove-release.jks` (outside this repository).
- Passwords and alias: `keystore.properties` in the project root (git-ignored).
- Certificate SHA-256: `83:B0:1F:BB:79:25:8A:90:79:AD:2B:38:F3:CC:1B:30:2E:7C:55:74:7A:CD:17:D2:5B:28:71:DD:C1:40:2C:D9`
- Keep an offline backup of the keystore and password. Losing them means the
  next release cannot be installed as an update, and uninstalling wipes the
  local Room database because `allowBackup` is disabled.

`app/build.gradle.kts` loads the keystore only when `keystore.properties` exists.
Without it, release builds are unsigned.

## Publishing an update

1. Bump `versionCode` (must always increase) and `versionName` in
   `app/build.gradle.kts`.
2. Build and verify:

   ```powershell
   .\gradlew.bat assembleRelease
   & "$env:LOCALAPPDATA\Android\Sdk\build-tools\36.0.0\apksigner.bat" `
     verify --print-certs app\build\outputs\apk\release\app-release.apk
   ```

   The SHA-256 digest must match the fingerprint above.

3. Commit and push the source changes.
4. Create a release with the APK attached:

   ```powershell
   Copy-Item app\build\outputs\apk\release\app-release.apk "$env:TEMP\Grove-1.1.0.apk"
   gh release create v1.1.0 "$env:TEMP\Grove-1.1.0.apk" `
     --title "Grove 1.1.0" --notes "What changed"
   ```

Do not commit APKs, `outputs/`, `keystore.properties`, or `*.jks`.

R8 optimization is intentionally disabled for release builds: AGP 9's
`optimization { enable = true; packageScope = ... }` produced an
`IllegalAccessError` in Kotlin collections at launch. Re-enable only after
testing a release build on a real device.

## Installing on the phone

- First install: uninstall any earlier debug build first (different signature).
- Updates: install the new APK over the old one; the database is preserved.
- Obtainium: add the repository, enable background checks, and allow
  "install unknown apps". For a private repository, provide a fine-grained
  GitHub token with **Contents: Read-only** and **Metadata: Read-only** access.
