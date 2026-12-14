package org.example.partThree.api.dz.apiTestCaseDesign.Iteration2.apiSenior.requests.steps.repeat;

public class Repeat {
	public static void repeat(int times, Runnable action) {
		for (int i = 0; i < times; i++) {
			action.run();
		}
	}
}
