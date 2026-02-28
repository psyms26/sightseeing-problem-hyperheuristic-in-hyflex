package com.aim.project.ssp.solution;

import java.util.Arrays;

import com.aim.project.ssp.interfaces.SolutionRepresentationInterface;

/**
 * @author Warren G. Jackson
 * @since 17/03/2025
 */
public class SolutionRepresentation implements SolutionRepresentationInterface {

	private int[] aiSolutionRepresentation;

	public SolutionRepresentation(int[] aiSolutionRepresentation) {
		this.aiSolutionRepresentation = aiSolutionRepresentation;
	}

	@Override
	public int[] getSolutionRepresentation() {
		// Return the array of sight-seeing location indices
		return aiSolutionRepresentation;
	}

	@Override
	public void setSolutionRepresentation(int[] aiRepresentation) {
		// Set the array of sight-seeing location indices
		this.aiSolutionRepresentation = aiRepresentation;
	}

	@Override
	public int getNumberOfLocations() {
		// Return the total number of locations in the route
		// This is the number of sight-seeing locations (aiSolutionRepresentation.length)
		// plus 2 (for the hotel and airport)
		return aiSolutionRepresentation.length + 2;
	}

	@Override
	public SolutionRepresentation clone() {
		// Step 1: Create a deep copy of aiSolutionRepresentation using Arrays.copyOf
		int[] copiedArray = Arrays.copyOf(aiSolutionRepresentation, aiSolutionRepresentation.length);

		// Step 2: Return a new SolutionRepresentation with the copied array
		return new SolutionRepresentation(copiedArray);
	}
}
