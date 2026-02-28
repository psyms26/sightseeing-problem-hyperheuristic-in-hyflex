package com.aim.project.ssp.instance.reader;

import java.nio.file.Path;
import java.nio.file.Files;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import com.aim.project.ssp.instance.Location;
import com.aim.project.ssp.instance.SSPInstance;
import com.aim.project.ssp.interfaces.SSPInstanceInterface;
import com.aim.project.ssp.interfaces.SSPInstanceReaderInterface;

/**
 * @author Warren G. Jackson
 * @since 17/03/2025
 */
public class SSPInstanceReader implements SSPInstanceReaderInterface {

	@Override
	public SSPInstanceInterface readSSPInstance(Path path, Random random) {
		try {
			// Step 1: Read all lines from the file into a list of strings
			List<String> lines = Files.readAllLines(path);

			// Step 2: Parse the file line by line
			int lineIndex = 0;

			// Line 1: NAME : <instance name>
			String nameLine = lines.get(lineIndex++).trim();
			if (!nameLine.startsWith("NAME :")) {
				throw new IllegalArgumentException("Expected 'NAME :' at line 1");
			}

			// Line 2: COMMENT : <some comment(s)>
			String commentLine = lines.get(lineIndex++).trim();
			if (!commentLine.startsWith("COMMENT :")) {
				throw new IllegalArgumentException("Expected 'COMMENT :' at line 2");
			}

			// Line 3: HOTEL_LOCATION
			String hotelLocationLine = lines.get(lineIndex++).trim();
			if (!hotelLocationLine.equals("HOTEL_LOCATION")) {
				throw new IllegalArgumentException("Expected 'HOTEL_LOCATION' at line 3");
			}

			// Line 4: Hotel coordinates (x y)
			String[] hotelCoords = lines.get(lineIndex++).trim().split("\\s+");
			if (hotelCoords.length != 2) {
				throw new IllegalArgumentException("Expected two coordinates for HOTEL_LOCATION");
			}
			int hotelX = Integer.parseInt(hotelCoords[0]);
			int hotelY = Integer.parseInt(hotelCoords[1]);
			Location hotelLocation = new Location(hotelX, hotelY);

			// Line 5: AIRPORT_LOCATION
			String airportLocationLine = lines.get(lineIndex++).trim();
			if (!airportLocationLine.equals("AIRPORT_LOCATION")) {
				throw new IllegalArgumentException("Expected 'AIRPORT_LOCATION' at line 5");
			}

			// Line 6: Airport coordinates (x y)
			String[] airportCoords = lines.get(lineIndex++).trim().split("\\s+");
			if (airportCoords.length != 2) {
				throw new IllegalArgumentException("Expected two coordinates for AIRPORT_LOCATION");
			}
			int airportX = Integer.parseInt(airportCoords[0]);
			int airportY = Integer.parseInt(airportCoords[1]);
			Location airportLocation = new Location(airportX, airportY);

			// Line 7: POINTS_OF_INTEREST
			String pointsOfInterestLine = lines.get(lineIndex++).trim();
			if (!pointsOfInterestLine.equals("POINTS_OF_INTEREST")) {
				throw new IllegalArgumentException("Expected 'POINTS_OF_INTEREST' at line 7");
			}

			// Lines 8+: Sight-seeing locations until EOF
			ArrayList<Location> sightSeeingLocations = new ArrayList<>();
			while (lineIndex < lines.size()) {
				String line = lines.get(lineIndex++).trim();
				if (line.equals("EOF")) {
					break;
				}
				String[] coords = line.split("\\s+");
				if (coords.length != 2) {
					throw new IllegalArgumentException("Expected two coordinates for sight-seeing location at line " + lineIndex);
				}
				int x = Integer.parseInt(coords[0]);
				int y = Integer.parseInt(coords[1]);
				sightSeeingLocations.add(new Location(x, y));
			}

			// Step 3: Convert the list of sight-seeing locations to an array
			Location[] locationsArray = sightSeeingLocations.toArray(new Location[0]);
			int numberOfLocations = locationsArray.length;

			// Step 4: Create and return a new SSPInstance
			return new SSPInstance(numberOfLocations, locationsArray, hotelLocation, airportLocation, random);

		} catch (IOException e) {
			System.err.println("Error reading SSPInstance file: " + e.getMessage());
			return null;
		} catch (NumberFormatException e) {
			System.err.println("Error parsing coordinates in SSPInstance file: " + e.getMessage());
			return null;
		} catch (IllegalArgumentException e) {
			System.err.println("Invalid SSPInstance file format: " + e.getMessage());
			return null;
		}
	}
}