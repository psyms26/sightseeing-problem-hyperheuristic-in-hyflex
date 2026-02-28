package com.aim.project.ssp.instance;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;

import com.aim.project.ssp.interfaces.ObjectiveFunctionInterface;
import com.aim.project.ssp.interfaces.SSPInstanceInterface;
import com.aim.project.ssp.interfaces.SSPSolutionInterface;
import com.aim.project.ssp.solution.SSPSolution;
import com.aim.project.ssp.solution.SolutionRepresentation;
import com.aim.project.ssp.SSPObjectiveFunction;

import java.util.Random;

/**
 * @author Warren G. Jackson
 * @since 17/03/2025
 */
public class SSPInstance implements SSPInstanceInterface {

	private final Location[] aoLocations;
	private final Location oHotelLocation;
	private final Location oAirportLocation;
	private final int iNumberOfLocations;
	private final Random oRandom;
	private ObjectiveFunctionInterface f = null;

	public SSPInstance(int iNumberOfLocations, Location[] aoLocations, Location oHotelLocation, Location oAirportLocation, Random random) {

		this.iNumberOfLocations = iNumberOfLocations;
		this.oRandom = random;
		this.aoLocations = aoLocations;
		this.oHotelLocation = oHotelLocation;
		this.oAirportLocation = oAirportLocation;
	}

	@Override
	public SSPSolution createSolution(InitialisationMode mode) {
		// Step 1: Create an array of indices [0, 1, ..., n-1] where n is the number of sight-seeing locations
		int[] indices = new int[iNumberOfLocations];
		for (int i = 0; i < iNumberOfLocations; i++) {
			indices[i] = i;
		}

		// Step 2: Generate the solution based on the mode
		if (mode == InitialisationMode.RANDOM) {
			// Shuffle the array using oRandom
			ArrayList<Integer> indexList = new ArrayList<>();
			for (int index : indices) {
				indexList.add(index);
			}
			Collections.shuffle(indexList, oRandom);
			for (int i = 0; i < indexList.size(); i++) {
				indices[i] = indexList.get(i);
			}
		} else if (mode == InitialisationMode.CONSTRUCTIVE) {
			// Use the nearest neighbor greedy algorithm
			boolean[] visited = new boolean[iNumberOfLocations]; // Track visited locations
			Arrays.fill(visited, false);
			int[] result = new int[iNumberOfLocations];
			int resultIndex = 0;

			// Start at the hotel
			Location currentLocation = oHotelLocation;
			ObjectiveFunctionInterface objFunc = getSSPObjectiveFunction();

			// Repeatedly choose the closest unvisited sight-seeing location
			for (int i = 0; i < iNumberOfLocations; i++) {
				int closestLocationId = -1;
				int minDistance = Integer.MAX_VALUE;

				// Find the closest unvisited location
				for (int j = 0; j < iNumberOfLocations; j++) {
					if (!visited[j]) {
						int distance = objFunc.getCostBetweenHotelAnd(j);
						if (currentLocation != oHotelLocation) {
							distance = objFunc.getCost(j, result[resultIndex - 1]);
						}
						if (distance < minDistance) {
							minDistance = distance;
							closestLocationId = j;
						}
					}
				}

				// Mark the closest location as visited and add it to the result
				visited[closestLocationId] = true;
				result[resultIndex++] = closestLocationId;
				currentLocation = aoLocations[closestLocationId];
			}

			indices = result;
		}

		// Step 3: Create a SolutionRepresentation with the array
		SolutionRepresentation representation = new SolutionRepresentation(indices);

		// Step 4: Create an SSPSolution with the representation and its objective value
		ObjectiveFunctionInterface objFunc = getSSPObjectiveFunction();
		int objectiveValue = objFunc.getObjectiveFunctionValue(representation);
		SSPSolution solution = new SSPSolution(representation, objectiveValue);

		// Step 5: Return the SSPSolution
		return solution;
	}

	@Override
	public ObjectiveFunctionInterface getSSPObjectiveFunction() {
		// Return the f field; if null, initialize it as a new SSPObjectiveFunction
		if (f == null) {
			f = new SSPObjectiveFunction(this);
		}
		return f;
	}

	@Override
	public int getNumberOfLocations() {
		// Return the number of sight-seeing locations
		return iNumberOfLocations;
	}

	@Override
	public Location getSightseeingLocation(int iLocationId) {
		// Return the location at the given ID
		return aoLocations[iLocationId];
	}

	@Override
	public Location getHotelLocation() {
		// Return the hotel location
		return oHotelLocation;
	}

	@Override
	public Location getAirportLocation() {
		// Return the airport location
		return oAirportLocation;
	}

	@Override
	public ArrayList<Location> getSolutionAsListOfLocations(SSPSolutionInterface oSolution) {
		// Step 1: Get the solution representation (array of indices)
		int[] representation = oSolution.getSolutionRepresentation().getSolutionRepresentation();

		// Step 2: Create an ArrayList<Location> starting with the hotel location
		ArrayList<Location> locationList = new ArrayList<>();
		locationList.add(oHotelLocation);

		// Step 3: For each index in the array, add the corresponding sight-seeing location
		for (int index : representation) {
			locationList.add(aoLocations[index]);
		}

		// Step 4: Add the airport location at the end
		locationList.add(oAirportLocation);

		// Step 5: Return the list
		return locationList;
	}
}

