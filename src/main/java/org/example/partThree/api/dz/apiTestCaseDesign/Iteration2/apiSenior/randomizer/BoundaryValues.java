package org.example.partThree.api.dz.apiTestCaseDesign.Iteration2.apiSenior.randomizer;

public enum BoundaryValues {
	BALANCE_5000_00(5000.00),
	BALANCE_4999_99(4999.99),
	BALANCE_0_01(0.01),
	BALANCE_0_00(0.00),
	BALANCE_9999_99(9999.99),
	BALANCE_10000_00(10000.00);

	private final double BoundaryValue;

	BoundaryValues(double boundaryValue) {
		BoundaryValue = boundaryValue;
	}

	public double getBoundaryValue() {
		return BoundaryValue;
	}
}
