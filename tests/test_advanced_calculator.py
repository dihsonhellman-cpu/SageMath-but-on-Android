import json
import unittest
import sagecalc

class AdvancedCalculatorTests(unittest.TestCase):
    def test_callable_catalog_exceeds_one_thousand(self):
        self.assertGreater(int(sagecalc.function_catalog_count()), 1000)
        self.assertTrue(json.loads(sagecalc.function_catalog("bessel", "50")))

    def test_scientific_angle_modes(self):
        self.assertAlmostEqual(float(sagecalc.scientific_eval("sin(30)", "DEG")), 0.5, places=10)
        self.assertAlmostEqual(float(sagecalc.scientific_eval("sin(pi/2)", "RAD")), 1.0, places=10)
        self.assertAlmostEqual(float(sagecalc.scientific_eval("sin(100)", "GRAD")), 1.0, places=10)
        self.assertAlmostEqual(float(sagecalc.scientific_eval("asin(1)", "DEG")), 90.0, places=10)

    def test_core_symbolic_operations(self):
        self.assertEqual(sagecalc.factor("x^2 - 1"), "(x - 1)*(x + 1)")
        self.assertEqual(sagecalc.differentiate("sin(x)"), "cos(x)")
        self.assertEqual(sagecalc.integrate("2*x"), "x**2")
        self.assertEqual(sagecalc.solve("x^2 - 4 = 0"), "[-2, 2]")

    def test_statistics_and_regression(self):
        result = sagecalc.statistics_summary("1,2,3,4,5")
        self.assertIn("Mean: 3.0", result)
        self.assertIn("Median: 3.0", result)
        self.assertIn("Slope: 2.0", sagecalc.linear_regression("1,2,3", "3,5,7"))

    def test_base_conversion(self):
        self.assertEqual(sagecalc.base_convert("FF", "16", "10"), "255")
        self.assertEqual(sagecalc.base_convert("1010", "2", "16"), "A")

    def test_function_table(self):
        self.assertIn("1.0", sagecalc.table_values("x^2", "x", "0", "2", "1"))

    def test_matrix_and_vector_modes(self):
        self.assertEqual(sagecalc.matrix_transpose("Matrix([[1,2],[3,4]])"), "Matrix([[1, 3], [2, 4]])")
        self.assertEqual(sagecalc.vector_operation("[1,2,3]", "[4,5,6]", "dot"), "32")

    def test_probability_modes(self):
        self.assertAlmostEqual(float(sagecalc.normal_cdf("0", "0", "1")), 0.5, places=8)
        self.assertAlmostEqual(float(sagecalc.binomial_probability("4", "2", "0.5")), 0.375, places=10)

if __name__ == "__main__":
    unittest.main()
