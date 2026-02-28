package com.aim.project.ssp.heuristics;


import java.util.Random;

import com.aim.project.ssp.interfaces.HeuristicInterface;
import com.aim.project.ssp.interfaces.ObjectiveFunctionInterface;
import com.aim.project.ssp.interfaces.SSPSolutionInterface;


/**
 *
 * @author Warren G Jackson
 * @since 17/03/2025
 * 
 * See `COMP2001-Project-2025.docx` for further details.
 *
 */
public class NextDescent extends HeuristicOperators implements HeuristicInterface {
	
	public NextDescent(Random random) {
	
		super(random);
	}

	@Override
	public double apply(SSPSolutionInterface solution, double depthOfSearch, double intensityOfMutation) {
		// Get the solution representation (contains only sight-seeing locations, not hotel or airport)
		int[] representation = solution.getSolutionRepresentation().getSolutionRepresentation();
		int length = representation.length;

		// If the array has fewer than 2 elements, no swap is possible
		if (length < 2) {
			return calculateObjectiveValue(solution); // Return current objective value
		}

		// Calculate the current objective value
		double currentObjectiveValue = calculateObjectiveValue(solution);

		// Determine the number of iterations based on depthOfSearch
		// 1 for [0.0, 0.2), 2 for [0.2, 0.4), 3 for [0.4, 0.6), 4 for [0.6, 0.8), 5 for [0.8, 1.0]
		int numberOfIterations;
		if (depthOfSearch < 0.2) {
			numberOfIterations = 1;
		} else if (depthOfSearch < 0.4) {
			numberOfIterations = 2;
		} else if (depthOfSearch < 0.6) {
			numberOfIterations = 3;
		} else if (depthOfSearch < 0.8) {
			numberOfIterations = 4;
		} else {
			numberOfIterations = 5;
		}

		// Perform the iterations
		for (int iteration = 0; iteration < numberOfIterations; iteration++) {
			// Try adjacent swaps in order (0 and 1, 1 and 2, ..., length-2 and length-1)
			for (int i = 0; i < length - 1; i++) {
				// Create a copy of the representation to test the swap
				int[] tempRepresentation = representation.clone();
				// Perform the adjacent swap on the temporary representation
				swap(tempRepresentation, i, i + 1);

				// Create a temporary solution to evaluate the objective value
				solution.getSolutionRepresentation().setSolutionRepresentation(tempRepresentation);
				double newObjectiveValue = calculateObjectiveValue(solution);

				// If the new objective value is strictly better (lower), accept the swap
				if (newObjectiveValue < currentObjectiveValue) {
					// Update the original representation with the improved solution
					System.arraycopy(tempRepresentation, 0, representation, 0, length);
					solution.getSolutionRepresentation().setSolutionRepresentation(representation);
					return newObjectiveValue; // Return the improved objective value
				}
			}
			// If no improvement is found, the representation remains unchanged
		}

		// If no improvement was found after all iterations, return the original objective value
		solution.getSolutionRepresentation().setSolutionRepresentation(representation);
		return currentObjectiveValue;
	}

	@Override
	public boolean isCrossover() {

		return false;
	}

	@Override
	public boolean usesIntensityOfMutation() {

		return false;
	}

	@Override
	public boolean usesDepthOfSearch() {

		return true;
	}

	@Override
	public void setObjectiveFunction(ObjectiveFunctionInterface objectiveFunction) {
		super.setObjectiveFunction(objectiveFunction);
	}
}
