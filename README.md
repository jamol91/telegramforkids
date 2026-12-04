## Unofficial Telegram for Kids

`telegramforkids` is a fork of [Telegram for Android](https://github.com/DrKLO/Telegram). It uses the Telegram API and is part of the Telegram ecosystem. The Android application ID is `org.telegramforkids.messenger`.

The source is distributed under the existing [GNU GPL license](LICENSE).

## Creating your Telegram Application

We welcome all developers to use our API and source code to create applications on our platform.
There are several things we require from **all developers** for the moment.

1. [**Obtain your own api_id**](https://core.telegram.org/api/obtaining_api_id) for your application.
2. Follow the [Telegram API Terms of Service](https://core.telegram.org/api/terms) for third-party app naming and disclosure.
3. Kindly **do not** use our standard logo (white paper plane in a blue circle) as your app's logo.
3. Please study our [**security guidelines**](https://core.telegram.org/mtproto/security_guidelines) and take good care of your users' data and privacy.
4. Please remember to publish **your** code too in order to comply with the licences.

### API, Protocol documentation

Telegram API manuals: https://core.telegram.org/api

MTproto protocol manuals: https://core.telegram.org/mtproto

### Production APK on GitHub Actions

In **Settings → Secrets and variables → Actions**, configure these repository secrets.

| Secret | Value |
| --- | --- |
| `TELEGRAM_API_ID` | Your application's Telegram API ID, a positive 32-bit integer |
| `TELEGRAM_API_HASH` | The corresponding 32-character hexadecimal hash, with at least one nonzero character |
| `ANDROID_KEYSTORE_BASE64` | Base64 of the complete OpenSSL-generated PKCS12 file, without line wrapping |
| `ANDROID_KEYSTORE_PASSWORD` | The shared PKCS12 store and private key entry password |

The keystore must contain a 4096-bit RSA private key and its valid X.509 certificate under the alias `telegramforkids`. Keep a secure backup of the same keystore and password for future updates. Android requires the same signing identity for an in-place update, so existing installs signed with the upstream test key require an uninstall before installing the production APK. Uninstalling removes local app data.

Open **Actions → Build Telegram for Kids APK → Run workflow** and select the branch containing the production workflow. Java 17 validates the keystore before compilation. The workflow builds only the standalone `arm64-v8a` variant, checks the APK signature against the certificate from the supplied keystore, and checks the application ID, upstream version and native libraries. Download the `telegramforkids` artifact from a successful run. It contains `telegramforkids.apk`.

Keep secret values out of source control and logs. The signing key and password stay on the runner and the temporary keystore is removed after compilation or failure. The Telegram API ID and hash are compiled into the app and are extractable from the APK. Telegram validates the credential pair when the app connects. [Obtain Telegram API credentials](https://core.telegram.org/api/obtaining_api_id)

### Local production build

Use Java 17, Android SDK 36, Build Tools 36.0.0, Android NDK 27.2.12479018 and CMake 3.22.1.

1. Clone this repository with its submodules.

   ```bash
   git clone --recursive --shallow-submodules https://github.com/jamol91/telegramforkids.git
   cd telegramforkids
   ```

   For an existing checkout, run `git submodule update --init --recursive --depth=1`.

2. Export `TELEGRAM_API_ID`, `TELEGRAM_API_HASH`, `ANDROID_KEYSTORE_PATH` and `ANDROID_KEYSTORE_PASSWORD` in the build environment. Set `ANDROID_KEYSTORE_PATH` to the absolute path of a readable PKCS12 file kept outside the checkout. Gradle validates the API credential format and requires the permanent signing key for standalone builds.

3. Build the standalone ARM64 APK from that environment.

   ```bash
   ./gradlew --no-daemon --no-build-cache --no-configuration-cache \
     -PtelegramArm64Only=true :TMessagesProj_AppStandalone:assembleAfatStandalone
   ```

   The APK is written to `TMessagesProj_AppStandalone/build/outputs/apk/afat/standalone/telegramforkids.apk`.

For Android Studio builds, launch the IDE from the same environment. For the supplied Docker image, pass the four variables with `--env`, mount the PKCS12 read-only outside the source mount, and set `ANDROID_KEYSTORE_PATH` to the absolute path inside the container.

### Sign-in and notifications

The app requires no Firebase project or `google-services.json`. Use Telegram's standard sign-in, the verification methods Telegram offers to this client, and your two-step verification password when prompted. Google Sign-In, SafetyNet, passkeys, Firebase phone verification, and SMS autofill tied to upstream app signatures are disabled. You can enter verification codes manually.

Telegram's native background connection and foreground synchronization remain enabled. Without Google or Huawei push delivery, Android may delay background message notifications and incoming calls or prevent them from arriving while the app is closed. Open the app to synchronize messages with Telegram. Embedded Google and Huawei maps are unavailable because they require provider credentials.

### Localization

We moved all translations to https://translations.telegram.org/en/android/. Please use it.
