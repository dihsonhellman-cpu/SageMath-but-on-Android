import json
import unittest
import sagecalc

class SageCalcEngineTests(unittest.TestCase):
    def test_factor(self):
        self.assertEqual(sagecalc.factor("x^2 - 1"), "(x - 1)*(x + 1)")

    def test_expand(self):
        self.assertEqual(sagecalc.expand("(x + 1)^3"), "x**3 + 3*x**2 + 3*x + 1")

    def test_calculus(self):
        self.assertEqual(sagecalc.differentiate("sin(x)", "x"), "cos(x)")
        self.assertEqual(sagecalc.integrate("2*x", "x"), "x**2")

    def test_solve(self):
        self.assertEqual(sagecalc.solve("x^2 - 4 = 0", "x"), "[-2, 2]")

    def test_notebook_assignment(self):
        self.assertEqual(sagecalc.notebook_cell("sagecalc_test_value = x + 3"), "sagecalc_test_value = x + 3")
        self.assertEqual(sagecalc.notebook_cell("sagecalc_test_value^2"), "(x + 3)**2")

    def test_plot_data(self):
        points = json.loads(sagecalc.plot2d("x^2", "x", "-1", "1", "5"))
        self.assertEqual(len(points), 5)
        self.assertEqual(points[0], [-1.0, 1.0])
        self.assertEqual(points[-1], [1.0, 1.0])

if __name__ == "__main__":
    unittest.main()
