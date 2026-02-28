package com.aim.project.ssp.solution;

import com.aim.project.ssp.interfaces.SSPSolutionInterface;
import com.aim.project.ssp.interfaces.SolutionRepresentationInterface;

/**
 * @author Warren G. Jackson
 * @since 17/03/2025
 */
public class SSPSolution implements SSPSolutionInterface {

	private final SolutionRepresentation oRepresentation;

	private int iObjectiveFunctionValue;

	public SSPSolution(SolutionRepresentation oRepresentation, int iObjectiveFunctionValue) {
		this.oRepresentation = oRepresentation;
		this.iObjectiveFunctionValue = iObjectiveFunctionValue;
	}

	@Override
	public int getObjectiveFunctionValue() {
		// Return the objective value of this solution
		return iObjectiveFunctionValue;
	}

	@Override
	public void setObjectiveFunctionValue(int objectiveFunctionValue) {
		// Set the objective value of this solution
		this.iObjectiveFunctionValue = objectiveFunctionValue;
	}

	@Override
	public SolutionRepresentationInterface getSolutionRepresentation() {
		// Return the solution representation
		return oRepresentation;
	}

	@Override
	public int getNumberOfLocations() {
		// Delegate to oRepresentation.getNumberOfLocations()
		return oRepresentation.getNumberOfLocations();
	}

	@Override
	public SSPSolution clone() {
		// Step 1: Clone the oRepresentation using its clone() method
		SolutionRepresentation clonedRepresentation = oRepresentation.clone();

		// Step 2: Create a new SSPSolution with the cloned representation and the same iObjectiveFunctionValue
		return new SSPSolution(clonedRepresentation, iObjectiveFunctionValue);
	}
}