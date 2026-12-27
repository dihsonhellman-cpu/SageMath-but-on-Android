import json
import math
import re
import importlib
import sympy as sp
from sympy.parsing.sympy_parser import (
    parse_expr, standard_transformations, implicit_multiplication_application,
    convert_xor, function_exponentiation,
)

_TRANSFORMS = standard_transformations + (
    implicit_multiplication_application, convert_xor, function_exponentiation,
)
_NOTEBOOK = {}

def _locals(variable="x"):
    names = {"x", "y", "z", "t", variable}
    env = {name: sp.Symbol(name) for name in names if name and name.isidentifier()}
    env.update(_NOTEBOOK)
    for _name in dir(sp):
        if not _name.startswith("_"):
            try:
                _value = getattr(sp, _name)
                if callable(_value): env.setdefault(_name, _value)
            except Exception:
                pass
    env.update({"sympy": sp, "pi": sp.pi, "π": sp.pi, "e": sp.E, "E": sp.E, "I": sp.I,
        "oo": sp.oo, "inf": sp.oo, "Matrix": sp.Matrix, "sqrt": sp.sqrt,
        "sin": sp.sin, "cos": sp.cos, "tan": sp.tan, "asin": sp.asin,
        "acos": sp.acos, "atan": sp.atan, "log": sp.log, "ln": sp.log,
        "exp": sp.exp, "Abs": sp.Abs, "abs": sp.Abs,
        "factorial": sp.factorial, "gamma": sp.gamma, "erf": sp.erf,
        "erfc": sp.erfc, "besselj": sp.besselj, "bessely": sp.bessely,
        "airyai": sp.airyai, "airybi": sp.airybi, "zeta": sp.zeta,
        "polylog": sp.polylog, "floor": sp.floor, "ceiling": sp.ceiling,
        "sign": sp.sign, "Min": sp.Min, "Max": sp.Max,
        "Piecewise": sp.Piecewise, "Heaviside": sp.Heaviside,
        "DiracDelta": sp.DiracDelta, "atan2": sp.atan2,
        "acot": sp.acot, "asec": sp.asec, "acsc": sp.acsc,
        "sinh": sp.sinh, "cosh": sp.cosh, "tanh": sp.tanh,
        "asinh": sp.asinh, "acosh": sp.acosh, "atanh": sp.atanh,
        "binomial": sp.binomial, "nCr": sp.binomial,
        "gcd": sp.gcd, "lcm": sp.lcm, "Mod": sp.Mod,
        "permutations": sp.functions.combinatorial.factorials.rf,
        "Rational": sp.Rational, "Float": sp.Float})
    return env

def _parse(expression, variable="x"):
    if not isinstance(expression, str) or not expression.strip():
        raise ValueError("Enter a mathematical expression")
    return parse_expr(expression.replace("^", "**"), local_dict=_locals(variable),
                      transformations=_TRANSFORMS, evaluate=True)

def _safe(operation):
    try: return str(operation())
    except Exception as exc: return "Error: " + str(exc)

def evaluate(expression, variable="x"): return _safe(lambda: sp.simplify(_parse(expression, variable)))
def simplify(expression, variable="x"): return _safe(lambda: sp.simplify(_parse(expression, variable)))
def factor(expression, variable="x"): return _safe(lambda: sp.factor(_parse(expression, variable)))
def expand(expression, variable="x"): return _safe(lambda: sp.expand(_parse(expression, variable)))
def differentiate(expression, variable="x"): return _safe(lambda: sp.diff(_parse(expression, variable), sp.Symbol(variable)))
def integrate(expression, variable="x"): return _safe(lambda: sp.integrate(_parse(expression, variable), sp.Symbol(variable)))

def solve(expression, variable="x"):
    def work():
        if "=" in expression:
            left, right = expression.split("=", 1)
            equation = sp.Eq(_parse(left, variable), _parse(right, variable))
        else: equation = _parse(expression, variable)
        return sp.solve(equation, sp.Symbol(variable))
    return _safe(work)

def matrix_det(expression, variable="x"): return _safe(lambda: _parse(expression, variable).det())
def matrix_inverse(expression, variable="x"): return _safe(lambda: _parse(expression, variable).inv())
def factorint(expression, variable="x"): return _safe(lambda: sp.factorint(int(expression.strip())))
def is_prime(expression, variable="x"): return _safe(lambda: sp.isprime(int(expression.strip())))

def notebook_cell(code, variable="x"):
    try:
        text = code.strip()
        if not text: return ""
        # Notebook assignment support; only symbolic expressions are evaluated.
        match = re.fullmatch(r"([A-Za-z_]\w*)\s*=\s*(.+)", text, re.S)
        if match:
            name, rhs = match.group(1), match.group(2)
            if name in {"pi", "e", "I", "sin", "cos", "log"}:
                raise ValueError("That name is reserved")
            value = _parse(rhs, variable)
            _NOTEBOOK[name] = value
            return f"{name} = {value}"
        return str(_parse(text, variable))
    except Exception as exc: return "Error: " + str(exc)

def _number(value):
    try:
        value = complex(value)
        if abs(value.imag) > 1e-8 or not math.isfinite(value.real): return None
        return float(value.real)
    except Exception: return None

def plot2d(expression, variable="x", minimum="-10", maximum="10", samples="401"):
    try:
        lo, hi, count = float(minimum), float(maximum), max(2, min(2000, int(samples)))
        if not math.isfinite(lo) or not math.isfinite(hi) or lo >= hi: raise ValueError("Invalid x range")
        symbol = sp.Symbol(variable)
        fn = sp.lambdify(symbol, _parse(expression, variable), modules=["math"])
        points = []
        for i in range(count):
            x = lo + (hi-lo)*i/(count-1)
            try: y = _number(fn(x))
            except Exception: y = None
            points.append([x, y])
        return json.dumps(points, allow_nan=False)
    except Exception as exc: return "Error: " + str(exc)


_CATALOG_MODULES = (
    "sympy.assumptions", "sympy.calculus", "sympy.categories", "sympy.codegen",
    "sympy.combinatorics", "sympy.concrete", "sympy.core", "sympy.discrete",
    "sympy.functions", "sympy.geometry", "sympy.integrals", "sympy.logic",
    "sympy.matrices", "sympy.matrices.expressions", "sympy.ntheory", "sympy.parsing",
    "sympy.physics", "sympy.physics.mechanics", "sympy.physics.optics",
    "sympy.physics.quantum", "sympy.physics.units", "sympy.physics.vector",
    "sympy.polys", "sympy.series", "sympy.sets", "sympy.simplify",
    "sympy.solvers", "sympy.stats", "sympy.tensor", "sympy.utilities", "sympy.vector",
)

def _catalog_entries():
    entries = set()
    for module_name in _CATALOG_MODULES:
        try:
            module = importlib.import_module(module_name)
            for name in dir(module):
                if name.startswith("_"):
                    continue
                try:
                    if callable(getattr(module, name)):
                        entries.add(module_name + "." + name)
                except Exception:
                    pass
        except Exception:
            pass
    for name in dir(sp):
        if not name.startswith("_"):
            try:
                if callable(getattr(sp, name)):
                    entries.add("sympy." + name)
            except Exception:
                pass
    return sorted(entries)

_CATALOG_CACHE = None

def function_catalog_count():
    global _CATALOG_CACHE
    if _CATALOG_CACHE is None:
        _CATALOG_CACHE = _catalog_entries()
    return str(len(_CATALOG_CACHE))

def function_catalog(query="", limit="100"):
    global _CATALOG_CACHE
    if _CATALOG_CACHE is None:
        _CATALOG_CACHE = _catalog_entries()
    q = str(query).strip().lower()
    try: count = max(1, min(250, int(limit)))
    except Exception: count = 100
    found = [name for name in _CATALOG_CACHE if not q or q in name.lower()]
    return json.dumps([{"name": name} for name in found[:count]])

def scientific_eval(expression, angle_unit="DEG", model="fx-991CW"):
    try:
        unit = str(angle_unit).upper()
        env = _locals("x")
        source = str(expression)
        if unit == "DEG":
            env.update({"asind": lambda a: sp.asin(a)*180/sp.pi,
                        "acosd": lambda a: sp.acos(a)*180/sp.pi,
                        "atand": lambda a: sp.atan(a)*180/sp.pi})
            source = source.replace("asin(", "asind(")
            source = source.replace("acos(", "acosd(")
            source = source.replace("atan(", "atand(")
            source = source.replace("^", "**")
            value = parse_expr(source, local_dict=env, transformations=_TRANSFORMS, evaluate=True)
            value = value.replace(sp.sin, lambda a: sp.sin(a * sp.pi / 180))
            value = value.replace(sp.cos, lambda a: sp.cos(a * sp.pi / 180))
            value = value.replace(sp.tan, lambda a: sp.tan(a * sp.pi / 180))
        elif unit == "GRAD":
            env.update({"asing": lambda a: sp.asin(a)*200/sp.pi,
                        "acosg": lambda a: sp.acos(a)*200/sp.pi,
                        "atang": lambda a: sp.atan(a)*200/sp.pi})
            source = source.replace("asin(", "asing(")
            source = source.replace("acos(", "acosg(")
            source = source.replace("atan(", "atang(")
            source = source.replace("^", "**")
            value = parse_expr(source, local_dict=env, transformations=_TRANSFORMS, evaluate=True)
            value = value.replace(sp.sin, lambda a: sp.sin(a * sp.pi / 200))
            value = value.replace(sp.cos, lambda a: sp.cos(a * sp.pi / 200))
            value = value.replace(sp.tan, lambda a: sp.tan(a * sp.pi / 200))
        else:
            value = _parse(source, "x")
        return str(sp.N(value, 14))
    except Exception as exc:
        return "Error: " + str(exc)

def statistics_summary(values):
    try:
        import statistics
        data = [float(v.strip()) for v in str(values).replace(';', ',').split(',') if v.strip()]
        if not data: raise ValueError("Enter comma-separated numeric values")
        if len(data) < 1: raise ValueError("At least one value is required")
        lines = [f"Count: {len(data)}", f"Mean: {statistics.mean(data)}", f"Median: {statistics.median(data)}",
                 f"Minimum: {min(data)}", f"Maximum: {max(data)}"]
        if len(data) > 1:
            lines += [f"Sample variance: {statistics.variance(data)}", f"Sample standard deviation: {statistics.stdev(data)}"]
        return "\n".join(lines)
    except Exception as exc: return "Error: " + str(exc)

def base_convert(number, source_base="10", target_base="16"):
    try:
        a, b = int(source_base), int(target_base)
        if a not in (2, 8, 10, 16) or b not in (2, 8, 10, 16): raise ValueError("Choose base 2, 8, 10 or 16")
        n = int(str(number).strip(), a)
        digits = "0123456789ABCDEF"
        if n == 0: return "0"
        sign = "-" if n < 0 else ""
        n = abs(n); out = ""
        while n:
            out = digits[n % b] + out; n //= b
        return sign + out
    except Exception as exc: return "Error: " + str(exc)

def table_values(expression, variable="x", start="-5", end="5", step="1"):
    try:
        lo, hi, delta = float(start), float(end), float(step)
        if delta == 0 or (hi-lo)*delta < 0: raise ValueError("Step must move from start toward end")
        if abs((hi-lo)/delta) > 500: raise ValueError("Limit table to 501 rows")
        x = sp.Symbol(variable)
        fn = sp.lambdify(x, _parse(expression, variable), modules=["math"])
        rows = [f"{variable}\tf({variable})"]
        value = lo
        while (value <= hi + 1e-12 if delta > 0 else value >= hi - 1e-12):
            try: y = fn(value); y = str(y)
            except Exception: y = "undefined"
            rows.append(f"{value:g}\t{y}")
            value += delta
        return "\n".join(rows)
    except Exception as exc: return "Error: " + str(exc)

def matrix_transpose(expression, variable="x"):
    return _safe(lambda: _parse(expression, variable).T)

def normal_cdf(x_value="0", mean="0", sd="1"):
    try:
        x, mu, sigma = float(x_value), float(mean), float(sd)
        if sigma <= 0: raise ValueError("Standard deviation must be positive")
        z = (x-mu)/(sigma*math.sqrt(2))
        return str(0.5*(1+math.erf(z)))
    except Exception as exc: return "Error: " + str(exc)


def vector_operation(left, right, operation="dot"):
    try:
        a, b = sp.Matrix(_parse(left)), sp.Matrix(_parse(right))
        op = str(operation).lower()
        if op == "dot": return str(a.dot(b))
        if op == "cross": return str(a.cross(b))
        if op == "add": return str(a + b)
        if op == "subtract": return str(a - b)
        if op == "norm": return str(sp.sqrt(a.dot(a)))
        raise ValueError("Choose dot, cross, add, subtract or norm")
    except Exception as exc: return "Error: " + str(exc)

def binomial_probability(n="10", k="3", probability="0.5"):
    try:
        n, k, p = int(n), int(k), float(probability)
        if n < 0 or k < 0 or k > n or not 0 <= p <= 1: raise ValueError("Require n ≥ 0, 0 ≤ k ≤ n and 0 ≤ p ≤ 1")
        return str(sp.N(sp.binomial(n, k) * p**k * (1-p)**(n-k), 14))
    except Exception as exc: return "Error: " + str(exc)


def linear_regression(x_values, y_values):
    try:
        import statistics
        xs = [float(v.strip()) for v in str(x_values).replace(';', ',').split(',') if v.strip()]
        ys = [float(v.strip()) for v in str(y_values).replace(';', ',').split(',') if v.strip()]
        if len(xs) != len(ys) or len(xs) < 2: raise ValueError("Enter matching lists with at least two values")
        result = statistics.linear_regression(xs, ys)
        return f"Slope: {result.slope}\nIntercept: {result.intercept}"
    except Exception as exc: return "Error: " + str(exc)
