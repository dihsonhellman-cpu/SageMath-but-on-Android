import sympy as sp
x, y, z, t = sp.symbols('x y z t')
def evaluate(expr):
    try:
        e = sp.sympify(expr, locals={'x':x,'y':y,'z':z,'t':t,'pi':sp.pi,'e':sp.E,'I':sp.I})
        return str(sp.simplify(e))
    except Exception as ex:
        return "Error: " + str(ex)
