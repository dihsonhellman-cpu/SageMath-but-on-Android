# SageCalc for Android

SageCalc is an Android computer-algebra application built with Kotlin, Jetpack Compose, Chaquopy and SymPy.

## Current features
- Offline SymPy evaluation, simplification, factorization and expansion
- Symbolic differentiation, integration and equation solving
- Matrix determinant and inverse; integer factorization and primality testing
- Stateful notebook cells with symbolic assignments, run-cell and run-all
- Offline 2D function plotting with sampled curves and configurable x range
- Optional online code execution through the public SageCell service
- Android debug APK built by GitHub Actions

## Build

```bash
./gradlew assembleDebug
```

The debug APK is written to `app/build/outputs/apk/debug/app-debug.apk`.

## Engine scope and privacy

Offline symbolic calculations use SymPy, not a bundled full SageMath runtime. The SageCell tab sends code to the public SageCell service over HTTPS; do not submit passwords, API keys, or private data. Notebook cells support symbolic expressions and assignments; they do not execute arbitrary Python scripts. The original 19-file legacy UI/domain source is preserved under `oldcode/` as a reference and is not part of the active build because that implementation did not compile.
