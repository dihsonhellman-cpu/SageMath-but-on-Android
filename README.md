# SageCalc for Android

SageCalc is an Android computer-algebra app built with Kotlin, Jetpack Compose, Chaquopy and SymPy.

## Current working core
- Offline SymPy evaluation and simplification
- Polynomial factorization and expansion
- Symbolic differentiation, integration and equation solving
- Matrix determinant and inverse
- Integer factorization and primality testing
- Calculation history

The active application is under `app/src/main`. The original 19-file Kotlin UI/domain implementation has been preserved under `oldcode/` for reference; it was not buildable as committed, so it is not included in the active Gradle source set. The current launcher uses a clean Compose UI and a real embedded SymPy module.

## Build

```bash
./gradlew assembleDebug
```

The debug APK is written to `app/build/outputs/apk/debug/app-debug.apk`.

## Important scope note

SymPy is an offline computer algebra system, not a full SageMath runtime. Online SageCell support is not yet implemented. The app must not label SymPy results as results from SageMath.
