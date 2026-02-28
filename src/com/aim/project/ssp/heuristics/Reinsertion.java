package com.aim.project.ssp.heuristics;

import com.aim.project.ssp.interfaces.HeuristicInterface;
import com.aim.project.ssp.interfaces.ObjectiveFunctionInterface;
import com.aim.project.ssp.interfaces.SSPSolutionInterface;

import java.util.Random;

/**
 * @author Warren G. Jackson
 * @since 17/03/2025
 */
public class Reinsertion extends HeuristicOperators implements HeuristicInterface {

	public Reinsertion(Random random) {
		super(random);
	}

	@Override
	public double apply(SSPSolutionInterface solution, double depthOfSearch, double intensityOfMutation) {
		// Get the solution representation (contains only sight-seeing locations, not hotel or airport)
		int[] representation = solution.getSolutionRepresentation().getSolutionRepresentation();
		int length = representation.length;

		// If the array has fewer than 2 elements, reinsertion won't change the solution
		if (length < 2) {
			return calculateObjectiveValue(solution); // Return current objective value
		}

		// Determine the number of reinsertions based on intensityOfMutation
		// 1 for [0.0, 0.2), 2 for [0.2, 0.4), 3 for [0.4, 0.6), 4 for [0.6, 0.8), 5 for [0.8, 1.0]
		int numberOfReinsertions;
		if (intensityOfMutation < 0.2) {
			numberOfReinsertions = 1;
		} else if (intensityOfMutation < 0.4) {
			numberOfReinsertions = 2;
		} else if (intensityOfMutation < 0.6) {
			numberOfReinsertions = 3;
		} else if (intensityOfMutation < 0.8) {
			numberOfReinsertions = 4;
		} else {
			numberOfReinsertions = 5;
		}

		// Perform the reinsertions
		for (int i = 0; i < numberOfReinsertions; i++) {
			// Randomly select an index to remove a location (any sight-seeing location)
			int removeIndex = m_oRandom.nextInt(length);

			// Randomly select a new position to insert the location (different from removeIndex)
			int insertIndex;
			do {
				insertIndex = m_oRandom.nextInt(length);
			} while (insertIndex == removeIndex);

			// Store the location to reinsert
			int locationToReinsert = representation[removeIndex];

			// Remove the location by shifting elements
			if (removeIndex < insertIndex) {
				// Shift elements left between removeIndex and insertIndex
				for (int j = removeIndex; j < insertIndex; j++) {
					representation[j] = representation[j + 1];
				}
				// Insert the location at insertIndex
				representation[insertIndex] = locationToReinsert;
			} else {
				// Shift elements right between insertIndex and removeIndex
				for (int j = removeIndex; j > insertIndex; j--) {
					representation[j] = representation[j - 1];
				}
				// Insert the location at insertIndex
				representation[insertIndex] = locationToReinsert;
			}
		}

		// Update the solution representation
		solution.getSolutionRepresentation().setSolutionRepresentation(representation);

		// Calculate and return the new objective value
		return calculateObjectiveValue(solution);
	}

	@Override
	public boolean isCrossover() {
		return false;
	}

	@Override
	public boolean usesIntensityOfMutation() {
		return true;
	}

	@Override
	public boolean usesDepthOfSearch() {
		return false;
	}

	@Override
	public void setObjectiveFunction(ObjectiveFunctionInterface objectiveFunction) {
		super.setObjectiveFunction(objectiveFunction);
	}
}
