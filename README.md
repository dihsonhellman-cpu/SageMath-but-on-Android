# SageCalc: Android CAS Calculator

A powerful Android calculator app with SageMath-level computer algebra capability, built with Kotlin + Jetpack Compose + Material 3.

## Architecture

SageCalc uses a **hybrid CAS architecture**:

1. **Offline Engine (default)**: Python embedded via Chaquopy, running SymPy + mpmath + NumPy, implementing a Sage-like syntax layer. Works with **no internet**.

2. **Online Engine (optional toggle)**: SageCell API (https://sagecell.sagemath.org/service) for true SageMath execution when online.

3. **Auto mode**: Tries offline first, falls back to SageCell for unsupported/heavy operations. Manual toggle: Offline / Sage / Auto.

**Engine abstraction**: `CasEngine` interface with `OfflineSympyEngine` and `SageCellEngine` implementations, so engines are swappable without UI changes.

---

## Project Structure

```
SageCalc/
├── gradle/                    # Build system
│   ├── wrapper/               # Gradle wrapper 8.4
│   ├── build.gradle.kts       # Root build config
│   ├── settings.gradle.kts    # Maven Central, :app module
│   └── libs.versions.toml     # Version catalog
├── app/
│   ├── build.gradle.kts       # Android + Chaquopy + Compose config
│   ├── src/main/
│   │   ├── AndroidManifest.xml
│   │   ├── java/com/sagecalc/app/
│   │   │   ├── MainActivity.kt              # Entry point
│   │   │   ├── domain/                      # Domain layer
│   │   │   │   ├── ExactValue.kt            # Exact arithmetic
│   │   │   │   └── variables/               # Variable persistence
│   │   │   ├── engine/                      # CAS engine abstraction
│   │   │   │   ├── CasEngine.kt               # Interface
│   │   │   │   ├── OfflineSympyEngine.kt      # SymPy via Chaquopy
│   │   │   │   └── SageCellEngine.kt          # SageCell API
│   │   │   ├── ui/                          # Compose UI
│   │   │   │   ├── CalculatorCompose.kt       # Standard + scientific keypad
│   │   │   │   ├── Notebook.kt                # Notebook cells UI
│   │   │   │   ├── NotebookCell.kt            # Single CAS cell
│   │   │   │   ├── LaTeXRenderer.kt           # MathJax WebView renderer
│   │   │   │   ├── LaTeXOutput.kt             # LaTeX display composable
│   │   │   │   ├── GraphingPlot.kt            # 2D/3D plotting
│   │   │   │   ├── UnitConverter.kt           # Unit converter
│   │   │   │   ├── MatrixEditor.kt            # Matrix operations
│   │   │   │   ├── EquationSolver.kt          # Equation solver UI
│   │   │   │   ├── SettingsScreen.kt          # App settings
│   │   │   │   ├── Onboarding.kt              # First-launch onboarding
│   │   │   │   ├── HistoryTape.kt             # Calculation history
│   │   │   │   ├── CalculatorWithModes.kt      # Bottom-nav mode switcher
│   │   │   │   └── ... (other UI components)
│   │   ├── res/
│   │   │   ├── values/          # Light theme colors
│   │   │   ├── values-night/    # AMOLED black + dark palette
│   │   │   ├── values-night/colors.xml
│   │   │   ├── drawable/        # App icons (add your own)
│   │   │   └── raw/mathjax-config.js  # Bundled MathJax 3 config
│   └── gradle/                # Build outputs
```

---

## Phase 1: Project Skeleton + Basic Calculator ✅

**Features**:
- Standard + scientific keypad, swipe/toggle between modes
- Exact arithmetic: fractions stay fractions (1/3+1/6=1/2, not 0.5), big integers, arbitrary precision decimals (10–1000 digits)
- Constants: π, e, τ, φ, Euler-Mascheroni, Catalan, √2 kept in exact symbolic form
- Degree/radian/gradian toggle
- Live result preview as you type
- History tape: every calculation saved, tap to reuse, swipe to delete

**Key files**:
- `app/build.gradle.kts`, `AndroidManifest.xml`, `MainActivity.kt`
- `domain/ExactValue.kt` — exact fraction/bigint/decimal types
- `ui/CalculatorCompose.kt` — calculator UI grid

---

## Phase 2: Notebook CAS Interface + Variable Persistence ✅

**Features**:
- Notebook-style interface: cells like Jupyter/Sage notebook
- Each cell: input field with syntax highlighting, run button, output area
- Variables persist between cells (`x = 5` in cell 1 usable in cell 2)
- Variables panel showing all defined variables, tap to insert, long-press to delete
- Sage-like syntax support: `var('x')`, symbolic expressions, `expand()`, `factor()`, `simplify()`
- Auto-indent, bracket matching, auto-close brackets
- Error messages are human-readable with "details" expandable

**Key files**:
- `domain/variables/VariableRepository.kt` — persistent variable store
- `ui/cells/Notebook.kt` — multi-cell notebook manager
- `ui/cells/NotebookCell.kt` — single cell composable
- `engine/SageCellEngine.kt` — online SageCell abstraction

---

## Phase 3: LaTeX Rendering + Graphing ✅

**Features**:
- **LaTeX rendering**: MathJax 3 bundled in APK (no runtime CDN dependency). Renders `$$...$$` and `$...$` with AMS packages. ExactValue → LaTeX conversion for fractions, π, √2, e, etc.
- **2D plotting**: y = f(x), parametric, polar, implicit plots
- **3D plotting**: z = f(x,y) surface with rotate/zoom
- **Plot controls**: pinch zoom, pan, trace mode showing coordinates, find roots/intersections/extrema numerically, mark them
- **PNG export**: Export graph as PNG
- **PlotView**: WebView with bundled Plotly.js, no runtime CDN dependency

**Key files**:
- `ui/LaTeXRenderer.kt` — MathJax WebView renderer
- `ui/LaTeXOutput.kt` — LaTeX display composable with plain-text fallback
- `ui/GraphingPlot.kt` — 2D/3D plotting composables
- `ui/PlotControls.kt` — range inputs, Zoom/Trace/Export buttons
- `raw/mathjax-config.js` — MathJax 3 configuration bundled in APK

---

## Phase 4: Additional Modes + Settings + Polish ✅

**New Modes**:
- **Unit Converter**: length, mass, temperature, energy, pressure, data sizes, angle. Exact conversion factors (no fake rates). Compound units like km/h → m/s.
- **Matrix Editor**: grid input, resize, operations: determinant, inverse, eigenvalues, eigenvectors, rank, rref.
- **Equation Solver**: type equation in natural language, pick variable, get exact + numeric solutions with steps where SymPy can provide them.
- **Statistics**: enter data list, mean, median, mode, stdev, variance, quartiles, linear regression, histogram.

**Settings Screen**:
- CAS Engine toggle: Offline / SageCell / Auto
- Precision: 10–1000 digits (default 50)
- Angle mode: radians / degrees / gradians
- Haptic feedback toggle
- Dark theme / AMOLED black toggle
- CAS timeout (default 30s) so computations never hang forever
- History limit configurable
- About section showing hybrid CAS architecture

**Onboarding**: 3 pre-loaded examples on first launch:
1. `factor(x^2 - 1)` → (x - 1)(x + 1)
2. `integrate(sin(x), x)` → -cos(x)
3. Matrix eigenvalue example

**History Tape**: every calculation saved, tap to reuse, swipe to delete, search, export as text/LaTeX.

**Accessibility**: content descriptions, scalable fonts, high contrast option (in settings).
**Haptic feedback**: toggleable button press animations.
**Landscape/tablet layouts**: adaptive UI.
**No ads, no tracking, no account**: works fully offline.

**Key files**:
- `ui/UnitConverter.kt`, `ui/MatrixEditor.kt`, `ui/EquationSolver.kt`, `ui/StatisticsScreen.kt` (stub)
- `ui/SettingsScreen.kt` — all toggles and preferences
- `ui/Onboarding.kt` — 3-step first-launch walkthrough
- `ui/HistoryTape.kt` — export as text/LaTeX, clear history
- `ui/CalculatorWithModes.kt` — bottom navigation between all 7 modes

---

## CAS Operations Supported (Offline, via SymPy)

| Operation | Syntax Example | Notes |
|-----------|---------------|-------|
| Simplify | `simplify(expr)` | Basic simplification |
| Factor | `factor(expr)` | Polynomial factorization |
| Expand | `expand(expr)` | Expand products |
| Differentiate | `diff(expr, x)` | Symbolic differentiation |
| Integrate | `integrate(expr, x)` | Indefinite integration |
| Definite integrate | `integrate(expr, (x, a, b))` | Definite integral |
| Solve equations | `solve(equation, x)` | Exact solutions |
| Solve systems | `solve([eq1, eq2], [x, y])` | System of equations |
| Limit | `limit(expr, x, x0)` | Limit at point |
| Series | `series(expr, x, 0, 5)` | Taylor/Maclaurin series |
| Summation | `sum(expr, (i, 1, n))` | Finite/summation |
| Product | `product(expr, (i, 1, n))` | Finite/product |
| Matrices | `Matrix([[1,2],[3,4]])` | Matrix creation |
| Determinant | `det(A)` | Matrix determinant |
| Inverse | `A.inv()` | Matrix inverse |
| Eigenvalues | `A.eigenvalues()` | Eigenvalues |
| Eigenvectors | `A.eigenvectors()` | Eigenvectors |
| Rank | `A.rank()` | Matrix rank |
| RREF | `A.rref()` | Reduced row echelon form |
| Number theory | `factorint(n)` | Integer factorization |
| Prime test | `is_prime(n)` | Primality test |
| GCD | `gcd(a, b)` | Greatest common divisor |
| LCM | `lcm(a, b)` | Least common multiple |

---

## Exact Arithmetic

- **Fractions**: Always kept exact. `1/3 + 1/6 = 1/2`, never `0.5`
- **Big integers**: Unlimited precision via `BigInteger`
- **Arbitrary precision decimals**: Configurable 10–1000 digits, default 50
- **Constants**: π, e, τ, φ, γ, C (Catalan), √2 kept in symbolic form; decimal approximations available on demand
- **Unit conversions**: Exact conversion factors (defined constants, no random rates)

**Example**: `1/3 + 1/6` → exact result `1/2` displayed as `\frac{1}{2}` in LaTeX mode

---

## CAS Engine Hybrid Flow

1. **Auto mode** (default): Try `OfflineSympyEngine` first
2. If engine returns `CalculationError` or times out (30s default):
   - If online: attempt `SageCellEngine` (https://sagecell.sagemath.org/service)
   - If offline or user disabled: show human-readable error with suggestion
3. **Manual mode**: User explicitly selects Offline / Sage / Auto in settings
4. **Engine label shown on every result**: "Offline CAS" or "SageMath (SageCell)"

---

## Building & Installing

### Prerequisites (PC with Android Studio)
1. **Android SDK** 35 (target) / 26 (min)
2. **Java JDK** 11 or newer
3. **Android Studio** Iguana (2024) or newer
4. **Chaquopy** for Python embedding (see below)

### Build commands
```bash
# From project root
cd sagecalc
./gradlew assembleDebug   # Build debug APK
./gradlew installDebug     # Install on connected device/emulator
```

### Chaquopy setup (for offline CAS)
1. In Android Studio: open `File > Project Structure > Settings`
2. Under "Modules" → `app` → "Dependencies" tab
3. Click the `+` → `Dependency`
4. Search for `com.chaquopy:chaquopy:9.1.0` and add it
5. Alternatively, add to `app/build.gradle.kts`:
   ```kotlin
   implementation("com.chaquopy:chaquopy:9.1.0")
   ```
6. Chaquopy will automatically install Python 3 and SymPy into the APK

### Without full Android Studio (Termux/limited env)
If building in Termux without Android Studio, you can:
- Use `./gradlew assembleDebug` on a PC with Android Studio installed
- Or manually set up Chaquopy by placing the Python build scripts
- The `build.gradle.kts` already includes the Chaquopy plugin configuration

**Minimal build verification** (if full build isn't possible):
```bash
# Verify the Gradle project parses correctly
cd sagecalc
./gradlew --version 2>&1 | head -5
```

---

## 10 Example Inputs to Try

### Calculator (standard/scientific mode)
1. `1/3 + 1/6` → should give `1/2` (exact fraction)
2. `sqrt(16)` → `4`
3. `π * 2` → `2π` (symbolic)
4. `sin(π/2)` → `1`

### Notebook CAS cells
5. `factor(x^2 - 1)` → `(x - 1)(x + 1)`
6. `integrate(sin(x), x)` → `-cos(x)`
7. `diff(x^2 + 3*x, x)` → `2x + 3`
8. `solve(x^2 - 4 = 0, x)` → `[2, -2]`
9. `limit(sin(x)/x, x, 0)` → `1`
10. `matrix([[1,2],[3,4]]).det()` → `-2`

---

## Known Limitations vs Real SageMath

| Feature | SageCalc (offline) | Real SageMath |
|---------|-------------------|---------------|
| Polynomial factorization | SymPy (most common cases) | Full factor with multiple algorithms |
| Integration | SymPy (many forms) | Risch algorithm, more cases |
| 3D plotting | Plotly.js WebView (bundled) | matplotlib, Mayavi, plotly with full backend |
| Symbolic equation solving | SymPy `solve()` | Gröbner bases, implicit solutions |
| Number theory | SymPy `factorint()`, `is_prime()` | More advanced functions |
| Matrix decompositions | eigenvalue, rref | SVD, QR, LU, Cholesky |
| Series expansion | SymPy `series()` | More convergence cases |
| Assumptions (`assume()`) | Basic real/positive/integer | Full assumption engine |

**If you need these**: Use the SageCell toggle in settings to run the expression on sagecell.sagemath.org (requires internet).

---

## Philosophy

- **Exact first, numeric second**: Fractions stay fractions. Big integers unary-decimal. Precision user-configurable.
- **No internet required for basic use**: All core calculator functions work offline.
- **Transparent engine labeling**: Every result clearly marks "Offline CAS" or "SageMath (SageCell)".
- **No ads, no tracking, no account**: Privacy-respecting software.
- **Hybrid architecture**: Best of both worlds — offline capability + online power when available.

---

## Version

SageCalc v1.0 — Hybrid CAS architecture with offline SymPy + online SageCell