package com.aim.project.ssp.heuristics;

import com.aim.project.ssp.interfaces.HeuristicInterface;
import com.aim.project.ssp.interfaces.ObjectiveFunctionInterface;
import com.aim.project.ssp.interfaces.SSPSolutionInterface;

import java.util.Random;

/**
 * @author Warren G. Jackson
 * @since 17/03/2025
 */
public class AdjacentSwap extends HeuristicOperators implements HeuristicInterface {

	public AdjacentSwap(Random random) {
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

		// Determine the number of swaps based on intensityOfMutation
		// 1 for [0.0, 0.2), 2 for [0.2, 0.4), 3 for [0.4, 0.6), 4 for [0.6, 0.8), 5 for [0.8, 1.0]
		int numberOfSwaps;
		if (intensityOfMutation < 0.2) {
			numberOfSwaps = 1;
		} else if (intensityOfMutation < 0.4) {
			numberOfSwaps = 2;
		} else if (intensityOfMutation < 0.6) {
			numberOfSwaps = 4;
		} else if (intensityOfMutation < 0.8) {
			numberOfSwaps = 8; // Corrected from 18 to 8
		} else if (intensityOfMutation < 1.0) {
			numberOfSwaps = 16;
		} else { // intensityOfMutation == 1.0
			numberOfSwaps = 32;
		}

		// Perform the swaps
		for (int i = 0; i < numberOfSwaps; i++) {
			// Randomly select an index from 0 to length-2
			// - Index 0 is the first sight-seeing location (after the hotel, which isn't in the array)
			// - Index length-1 is the last sight-seeing location (before the airport, which isn't in the array)
			// - Selecting from 0 to length-2 ensures we swap with the next element (i+1),
			//   so the last swap is between length-2 and length-1
			// This ensures:
			// - We only swap adjacent sight-seeing locations
			// - We don't swap the first sight-seeing location with the hotel (hotel isn't in the array)
			// - We don't swap the last sight-seeing location with the airport (airport isn't in the array)
			// - We don't swap the first and last sight-seeing locations with each other (they aren't adjacent)
			int index = m_oRandom.nextInt(length - 1);
			swap(representation, index, index + 1);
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