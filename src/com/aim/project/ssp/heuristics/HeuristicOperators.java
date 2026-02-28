package com.aim.project.ssp.heuristics;

import com.aim.project.ssp.interfaces.ObjectiveFunctionInterface;
import com.aim.project.ssp.interfaces.SSPSolutionInterface;

import java.util.Random;

/**
 * @author Warren G Jackson
 * @since 17/03/2025
 *
 * TODO implement any common functionality here so that your heuristics can reuse them.
 *	E.g.  you may want to implement the swapping of two sight-seeing locations here.
 *
 */
public class HeuristicOperators {

	protected ObjectiveFunctionInterface m_oObjectiveFunction;

	protected Random m_oRandom;


	protected void swap(int[] array, int i, int j) {
		if (i < 0 || i >= array.length || j < 0 || j >= array.length) {
			throw new IllegalArgumentException("Invalid indices for swap: i=" + i + ", j=" + j + ", array length=" + array.length);
		}
		int temp = array[i];
		array[i] = array[j];
		array[j] = temp;
	}

	/**
	 * Calculates the objective value of the given solution using the objective function.
	 * Updates the solution's objective value and returns it.
	 *
	 * @param solution The solution whose objective value is to be calculated.
	 * @return The objective value of the solution.
	 */
	protected double calculateObjectiveValue(SSPSolutionInterface solution) {
		if (m_oObjectiveFunction == null) {
			throw new IllegalStateException("Objective function not set");
		}
		if (solution == null) {
			throw new IllegalArgumentException("Solution cannot be null");
		}

		// Calculate the objective value using the objective function
		double objectiveValue = m_oObjectiveFunction.getObjectiveFunctionValue(solution.getSolutionRepresentation());

		// Update the solution's objective value
		solution.setObjectiveFunctionValue((int) objectiveValue);

		return objectiveValue;
	}

	public HeuristicOperators(Random oRandom) {

		m_oRandom = oRandom;
	}

	public void setObjectiveFunction(ObjectiveFunctionInterface f) {

		m_oObjectiveFunction = f;
	}

}
