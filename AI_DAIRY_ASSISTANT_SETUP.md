# AI Dairy Assistant Setup

## 1. Create an OpenAI API key

1. Open the OpenAI platform dashboard.
2. Go to API keys.
3. Create a new secret key.
4. Copy it once and keep it private.

## 2. Add the key securely

Add this line to the project root `local.properties` file:

```properties
OPENAI_API_KEY=your_openai_api_key_here
```

Do not commit `local.properties`. The app reads this value into `BuildConfig.OPENAI_API_KEY` at build time, so the key is not hardcoded in composables or source files.

## 3. Required Gradle dependencies

The feature uses:

- Retrofit for API calls
- Gson converter for JSON serialization
- OkHttp for networking and timeouts
- Kotlin coroutines through the existing Android stack

These are declared in `gradle/libs.versions.toml` and used by `app/build.gradle.kts`.

## 4. Test the feature

1. Add `OPENAI_API_KEY` to `local.properties`.
2. Build and run the app.
3. Sign in.
4. Open Home.
5. Tap `Open AI Dairy Assistant`.
6. Try a quick chip like `Fat percentage tips`.
7. Confirm the app shows a typing indicator and then a short practical dairy answer.
8. Turn off internet and retry to confirm the error card appears.
9. Tap the mic button and confirm the snackbar says `Voice assistant coming soon`.

