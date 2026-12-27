import sympy as sp
from sympy.parsing.sympy_parser import (
    parse_expr, standard_transformations, implicit_multiplication_application,
    convert_xor, function_exponentiation,
)

_TRANSFORMS = standard_transformations + (
    implicit_multiplication_application, convert_xor, function_exponentiation,
)

def _locals(variable="x"):
    names = {"x", "y", "z", "t", variable}
    env = {name: sp.Symbol(name) for name in names if name and name.isidentifier()}
    env.update({
        "pi": sp.pi, "π": sp.pi, "e": sp.E, "E": sp.E, "I": sp.I,
        "oo": sp.oo, "inf": sp.oo, "Matrix": sp.Matrix,
        "sqrt": sp.sqrt, "sin": sp.sin, "cos": sp.cos, "tan": sp.tan,
        "asin": sp.asin, "acos": sp.acos, "atan": sp.atan,
        "log": sp.log, "ln": sp.log, "exp": sp.exp,
        "Abs": sp.Abs, "abs": sp.Abs, "factorial": sp.factorial,
        "gamma": sp.gamma, "erf": sp.erf,
    })
    return env

def _parse(expression, variable="x"):
    if not isinstance(expression, str) or not expression.strip():
        raise ValueError("Enter a mathematical expression")
    return parse_expr(expression.replace("^", "**"), local_dict=_locals(variable),
                      transformations=_TRANSFORMS, evaluate=True)

def _safe(operation):
    try:
        return str(operation())
    except Exception as exc:
        return "Error: " + str(exc)

def evaluate(expression, variable="x"):
    return _safe(lambda: sp.simplify(_parse(expression, variable)))

def simplify(expression, variable="x"):
    return _safe(lambda: sp.simplify(_parse(expression, variable)))

def factor(expression, variable="x"):
    return _safe(lambda: sp.factor(_parse(expression, variable)))

def expand(expression, variable="x"):
    return _safe(lambda: sp.expand(_parse(expression, variable)))

def differentiate(expression, variable="x"):
    return _safe(lambda: sp.diff(_parse(expression, variable), sp.Symbol(variable)))

def integrate(expression, variable="x"):
    return _safe(lambda: sp.integrate(_parse(expression, variable), sp.Symbol(variable)))

def solve(expression, variable="x"):
    def work():
        if "=" in expression:
            left, right = expression.split("=", 1)
            equation = sp.Eq(_parse(left, variable), _parse(right, variable))
        else:
            equation = _parse(expression, variable)
        return sp.solve(equation, sp.Symbol(variable))
    return _safe(work)

def matrix_det(expression, variable="x"):
    return _safe(lambda: _parse(expression, variable).det())

def matrix_inverse(expression, variable="x"):
    return _safe(lambda: _parse(expression, variable).inv())

def factorint(expression, variable="x"):
    return _safe(lambda: sp.factorint(int(expression.strip())))

def is_prime(expression, variable="x"):
    return _safe(lambda: sp.isprime(int(expression.strip())))
