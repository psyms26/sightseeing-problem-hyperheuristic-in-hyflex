package com.aim.project.ssp.heuristics;

import com.aim.project.ssp.interfaces.HeuristicInterface;
import com.aim.project.ssp.interfaces.ObjectiveFunctionInterface;
import com.aim.project.ssp.interfaces.SSPSolutionInterface;

import java.util.Random;

/**
 * @author Warren G. Jackson
 * @since 17/03/2025
 */
public class DavissHillClimbing extends HeuristicOperators implements HeuristicInterface {

	public DavissHillClimbing(Random random) {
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
			// Keep track of the best improvement in this iteration
			double bestObjectiveValue = currentObjectiveValue;
			int[] bestRepresentation = representation.clone();
			int bestSwapIndex = -1;

			// Try all possible adjacent swaps in order
			for (int i = 0; i < length - 1; i++) {
				// Create a copy of the representation to test the swap
				int[] tempRepresentation = representation.clone();
				// Perform the adjacent swap on the temporary representation
				swap(tempRepresentation, i, i + 1);

				// Update the solution with the temporary representation to evaluate
				solution.getSolutionRepresentation().setSolutionRepresentation(tempRepresentation);
				double newObjectiveValue = calculateObjectiveValue(solution);

				// If this swap gives a better (lower) objective value, update the best
				if (newObjectiveValue < bestObjectiveValue) {
					bestObjectiveValue = newObjectiveValue;
					bestRepresentation = tempRepresentation.clone();
					bestSwapIndex = i;
				}
			}

			// If an improvement was found, accept the best swap
			if (bestSwapIndex != -1) {
				// Update the original representation with the best solution found
				System.arraycopy(bestRepresentation, 0, representation, 0, length);
				solution.getSolutionRepresentation().setSolutionRepresentation(representation);
				currentObjectiveValue = bestObjectiveValue;
			} else {
				// No improvement found, restore the original representation
				solution.getSolutionRepresentation().setSolutionRepresentation(representation);
				break; // No further improvements possible, stop iterating
			}
		}

		// Return the final objective value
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
