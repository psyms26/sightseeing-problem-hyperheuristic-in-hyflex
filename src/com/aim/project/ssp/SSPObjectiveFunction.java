package com.aim.project.ssp;

import com.aim.project.ssp.instance.Location;
import com.aim.project.ssp.instance.SSPInstance;
import com.aim.project.ssp.interfaces.ObjectiveFunctionInterface;
import com.aim.project.ssp.interfaces.SolutionRepresentationInterface;

/**
 * @author Warren G. Jackson
 * @since 17/03/2025
 */
public class SSPObjectiveFunction implements ObjectiveFunctionInterface {

	private final SSPInstance oInstance;

	// Cache for distances between sight-seeing locations
	private final int[][] distanceCache;

	// Cache for distances from hotel to sight-seeing locations
	private final int[] hotelDistanceCache;

	// Cache for distances from sight-seeing locations to airport
	private final int[] airportDistanceCache;

	public SSPObjectiveFunction(SSPInstance oInstance) {
		this.oInstance = oInstance;

		// Initialize caches
		int n = oInstance.getNumberOfLocations();
		distanceCache = new int[n][n];
		hotelDistanceCache = new int[n];
		airportDistanceCache = new int[n];

		// Fill caches with -1 to indicate uncalculated distances
		for (int i = 0; i < n; i++) {
			for (int j = 0; j < n; j++) {
				distanceCache[i][j] = -1;
			}
			hotelDistanceCache[i] = -1;
			airportDistanceCache[i] = -1;
		}
	}

	@Override
	public int getObjectiveFunctionValue(SolutionRepresentationInterface oSolution) {
		// Step 1: Get the solution representation (array of indices)
		int[] array = oSolution.getSolutionRepresentation();

		// Step 2: Calculate the total distance
		int totalDistance = 0;

		// From the hotel to the first location
		if (array.length > 0) {
			totalDistance += getCostBetweenHotelAnd(array[0]);
		}

		// From each location to the next
		for (int i = 0; i < array.length - 1; i++) {
			totalDistance += getCost(array[i], array[i + 1]);
		}

		// From the last location to the airport
		if (array.length > 0) {
			totalDistance += getCostBetweenAirportAnd(array[array.length - 1]);
		}

		// Step 3: Return the total distance
		return totalDistance;
	}

	@Override
	public int getCost(int iLocationA, int iLocationB) {
		// Check if the distance is already cached
		if (distanceCache[iLocationA][iLocationB] != -1) {
			return distanceCache[iLocationA][iLocationB];
		}

		// Step 1: Get the two locations
		Location locA = oInstance.getSightseeingLocation(iLocationA);
		Location locB = oInstance.getSightseeingLocation(iLocationB);

		// Step 2: Calculate the Euclidean distance
		double dx = locA.x() - locB.x();
		double dy = locA.y() - locB.y();
		double euclideanDistance = Math.sqrt(dx * dx + dy * dy);

		// Step 3: Apply the ceiling operator and convert to integer
		int distance = (int) Math.ceil(euclideanDistance);

		// Step 4: Cache the distance (symmetric, so cache both directions)
		distanceCache[iLocationA][iLocationB] = distance;
		distanceCache[iLocationB][iLocationA] = distance;

		return distance;
	}

	@Override
	public int getCostBetweenHotelAnd(int iLocation) {
		// Check if the distance is already cached
		if (hotelDistanceCache[iLocation] != -1) {
			return hotelDistanceCache[iLocation];
		}

		// Step 1: Get the hotel location and the sight-seeing location
		Location hotel = oInstance.getHotelLocation();
		Location loc = oInstance.getSightseeingLocation(iLocation);

		// Step 2: Calculate the Euclidean distance
		double dx = hotel.x() - loc.x();
		double dy = hotel.y() - loc.y();
		double euclideanDistance = Math.sqrt(dx * dx + dy * dy);

		// Step 3: Apply the ceiling operator and convert to integer
		int distance = (int) Math.ceil(euclideanDistance);

		// Step 4: Cache the distance
		hotelDistanceCache[iLocation] = distance;

		return distance;
	}

	@Override
	public int getCostBetweenAirportAnd(int iLocation) {
		// Check if the distance is already cached
		if (airportDistanceCache[iLocation] != -1) {
			return airportDistanceCache[iLocation];
		}

		// Step 1: Get the airport location and the sight-seeing location
		Location airport = oInstance.getAirportLocation();
		Location loc = oInstance.getSightseeingLocation(iLocation);

		// Step 2: Calculate the Euclidean distance
		double dx = airport.x() - loc.x();
		double dy = airport.y() - loc.y();
		double euclideanDistance = Math.sqrt(dx * dx + dy * dy);

		// Step 3: Apply the ceiling operator and convert to integer
		int distance = (int) Math.ceil(euclideanDistance);

		// Step 4: Cache the distance
		airportDistanceCache[iLocation] = distance;

		return distance;
	}
}
