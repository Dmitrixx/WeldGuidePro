# Android release signing

This project keeps release signing material outside Git. The Gradle release build reads a local `keystore.properties` file; the signed-release GitHub Actions workflow creates that file temporarily from repository secrets.

## Files and secrets

The separately delivered `WeldGuidePro-release-signing-package.zip` contains the private JKS keystore, its passwords, Base64 value and certificate information. Do not commit or share this archive.

In GitHub, open **Settings → Secrets and variables → Actions → New repository secret** and add these four repository secrets using the values from `credentials.txt`:

- `ANDROID_KEYSTORE_BASE64`
- `ANDROID_KEYSTORE_PASSWORD`
- `ANDROID_KEY_ALIAS`
- `ANDROID_KEY_PASSWORD`

The Base64 value is a single long line. Do not add quotes or line breaks.

## Build a signed release

After the four repository secrets are saved, run **Actions → Signed Android Release → Run workflow**, push a version tag such as `v1.7.2`, or merge a release-request commit into `main` with `[release]` in its commit title. Ordinary commits to `main` do not start a release build. The pipeline creates only Release APK/AAB artifacts; the Debug APK workflow has been removed.

The workflow builds both:
- signed APK: `app/build/outputs/apk/release/`
- signed Android App Bundle: `app/build/outputs/bundle/release/`

It verifies the APK signature with `apksigner`, verifies the AAB signature with `jarsigner`, calculates SHA-256 checksums and uploads the artifacts to the workflow run. It does not publish to Google Play.

## Local release build

Place `weldguidepro-release.jks` in the repository root, then create `keystore.properties` there using the local section in `credentials.txt`. Run:

```bash
./gradlew assembleRelease bundleRelease
```

The `.gitignore` file excludes the properties file and common keystore file extensions.

## Key protection

Keep at least two encrypted offline backups of the JKS file and the credentials. Never regenerate this key casually: an app installed from a release signed with a different certificate may reject an update signed with this new key. If this application has already been distributed under another signing certificate, confirm the existing update/signing arrangement before distributing a build signed with this key.
