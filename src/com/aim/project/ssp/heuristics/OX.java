package com.aim.project.ssp.heuristics;

import com.aim.project.ssp.interfaces.SSPSolutionInterface;
import com.aim.project.ssp.interfaces.ObjectiveFunctionInterface;
import com.aim.project.ssp.interfaces.XOHeuristicInterface;

import java.util.Random;
import java.util.HashSet;
import java.util.Set;

/**
 * @author Warren G. Jackson
 * @since 17/03/2025
 */
public class OX extends HeuristicOperators implements XOHeuristicInterface {

	public OX(Random random) {
		super(random);
	}

	@Override
	public double apply(SSPSolutionInterface solution, double depthOfSearch, double intensityOfMutation) {
		// This method is not used for crossover heuristics
		return -1.0;
	}

	@Override
	public double apply(SSPSolutionInterface p1, SSPSolutionInterface p2, SSPSolutionInterface c, double depthOfSearch, double intensityOfMutation) {
		// Get the representations of the parents and child
		int[] parent1 = p1.getSolutionRepresentation().getSolutionRepresentation();
		int[] parent2 = p2.getSolutionRepresentation().getSolutionRepresentation();
		int[] child = c.getSolutionRepresentation().getSolutionRepresentation();
		int length = parent1.length;

		// If the array has fewer than 2 elements, copy parent1 to child (no meaningful crossover possible)
		if (length < 2) {
			System.arraycopy(parent1, 0, child, 0, length);
			c.getSolutionRepresentation().setSolutionRepresentation(child);
			return calculateObjectiveValue(c);
		}

		// Randomly select two cut points (ensure not all locations are between them)
		int cut1, cut2;
		do {
			cut1 = m_oRandom.nextInt(length);
			cut2 = m_oRandom.nextInt(length);
			if (cut1 > cut2) {
				int temp = cut1;
				cut1 = cut2;
				cut2 = temp;
			}
		} while (cut1 == 0 && cut2 == length - 1); // Ensure not all locations are in the segment

		// Copy the segment between cut1 and cut2 from parent1 to child
		Set<Integer> segmentLocations = new HashSet<>();
		for (int i = cut1; i <= cut2; i++) {
			child[i] = parent1[i];
			segmentLocations.add(parent1[i]);
		}

		// Fill the remaining positions in child with locations from parent2, preserving their order
		int childIndex = (cut2 + 1) % length; // Start filling after cut2
		int parent2Index = 0;

		// Fill until we reach cut1 (wrapping around if necessary)
		while (parent2Index < length) {
			// Skip locations that are already in the segment
			if (!segmentLocations.contains(parent2[parent2Index])) {
				child[childIndex] = parent2[parent2Index];
				childIndex = (childIndex + 1) % length;
			}
			parent2Index++;
		}

		// Update the child's solution representation
		c.getSolutionRepresentation().setSolutionRepresentation(child);

		// Calculate and return the new objective value
		return calculateObjectiveValue(c);
	}

	@Override
	public boolean isCrossover() {
		return true;
	}

	@Override
	public boolean usesIntensityOfMutation() {
		return false;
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