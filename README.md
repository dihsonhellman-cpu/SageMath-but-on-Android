# SageCalc for Android

SageCalc is an Android symbolic and scientific calculator built with Kotlin, Jetpack Compose, Chaquopy and SymPy.

## Current features

- Offline SymPy symbolic algebra: evaluate, simplify, factor, expand, differentiate, integrate and solve equations.
- A searchable catalog of more than 1,000 callable API entries across SymPy namespaces (the exact count is generated from the installed SymPy version; entries include functions, classes and constructors).
- Stateful notebook cells and offline 2D function plotting.
- Scientific calculator profile selector for fx-991DE CW, fx-991CW, fx-991EX, fx-570CW, fx-570EX and fx-82CW-style workflows.
- DEG/RAD/GRAD scientific modes, complex values, statistics, linear regression, base conversion, function tables, equations, matrix and vector operations, normal CDF and binomial probabilities.
- Online SageMath execution through a configurable SageCell-compatible `/service` endpoint.
- Optional private-server Bearer token stored encrypted with Android Keystore; credentials are sent only to a custom HTTPS endpoint.
- GitHub Actions builds a debug APK and runs Python regression tests.

## SageCell credentials

The public `https://sagecell.sagemath.org` service does not require an API key. The Settings screen supports a custom SageCell-compatible HTTPS server and an optional Bearer token for deployments that configure such authentication. A token does not unlock extra features on the public server. Do not share private credentials in notebook cells or public repositories.

## Calculator model profiles

The model selector changes the educational scientific-calculator profile. These are original, compatible workflows and keypad layouts inspired by common ClassWiz model families; they are not Casio firmware, an official Casio emulator, or a substitute for a licensed emulator. Model-specific behavior is not yet a cycle-accurate hardware emulation.

## Build

```bash
./gradlew assembleDebug
```

The debug APK is written to `app/build/outputs/apk/debug/app-debug.apk`.

## Engine scope

Offline symbolic calculations use SymPy, not a bundled full SageMath runtime. The online SageCell tab sends code to the configured remote SageMath service. Remote execution requires an internet connection and is subject to that server's limits and terms. Notebook cells support symbolic expressions and assignments; they do not execute arbitrary Python scripts.
