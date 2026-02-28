package com.aim.project.ssp;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;

import AbstractClasses.ProblemDomain;
import com.aim.project.ssp.heuristics.*;
import com.aim.project.ssp.instance.Location;
import com.aim.project.ssp.instance.SSPInstance;
import com.aim.project.ssp.instance.reader.SSPInstanceReader;
import com.aim.project.ssp.interfaces.*;
import com.aim.project.ssp.solution.SSPSolution;
import com.aim.project.ssp.instance.InitialisationMode;

public class SightseeingProblemDomain extends ProblemDomain implements Visualisable, InLabPracticalExamInterface {

	public SSPInstance m_oInstance;

	public SSPSolutionInterface[] m_aoMemory;

	public SSPSolutionInterface m_oBestSolution;

	public SSPSolutionInterface m_oInitialSolution;

	public final HeuristicInterface[] m_aoHeuristics;

	private final SDHCwith2opt sdhcWith2opt;
	private final ScrambleMutation scrambleMutation;
	private final InversionMutation inversionMutation;

	public SightseeingProblemDomain(long seed) {
		super(seed);

		setMemorySize(2);

		// Initialize heuristics
		sdhcWith2opt = new SDHCwith2opt(rng);
		scrambleMutation = new ScrambleMutation(rng);
		inversionMutation = new InversionMutation(rng);

		m_aoHeuristics = new HeuristicInterface[] {
				sdhcWith2opt,     // 0
				scrambleMutation, // 1
				inversionMutation // 2
		};
	}

	@Override
	public void setMemorySize(int size) {
		m_aoMemory = new SSPSolutionInterface[size];
	}

	@Override
	public void loadInstance(int instanceId) {
		String fileName;
		switch (instanceId) {
			case 0: fileName = "square.ssp"; break;
			case 1: fileName = "libraries-15.ssp"; break;
			case 2: fileName = "carparks-40.ssp"; break;
			case 3: fileName = "tramstops-85.ssp"; break;
			case 4: fileName = "grid.ssp"; break;
			case 5: fileName = "clustered.ssp"; break;
			case 6: fileName = "chatgpt-instance-100.ssp"; break;
			default: throw new IllegalArgumentException("Invalid instance ID: " + instanceId);
		}

		SSPInstanceReader reader = new SSPInstanceReader();
		Path path = Paths.get("instances", "ssp", fileName);
		m_oInstance = (SSPInstance) reader.readSSPInstance(path, rng);

		if (m_oInstance == null) {
			throw new RuntimeException("Failed to load SSP instance: " + fileName);
		}

		ObjectiveFunctionInterface objFunc = m_oInstance.getSSPObjectiveFunction();
		for (HeuristicInterface heuristic : m_aoHeuristics) {
			heuristic.setObjectiveFunction(objFunc);
		}

		m_oBestSolution = null;
		m_oInitialSolution = null;
	}

	@Override
	public void initialiseSolution(int index) {
		SSPSolutionInterface solution = m_oInstance.createSolution(InitialisationMode.CONSTRUCTIVE);
		m_aoMemory[index] = solution;

		if (index == 0) {
			m_oInitialSolution = solution.clone();
		}

		if (m_oBestSolution == null || solution.getObjectiveFunctionValue() < m_oBestSolution.getObjectiveFunctionValue()) {
			m_oBestSolution = solution.clone();
		}
	}

	@Override
	public double applyHeuristic(int hIndex, int currentIndex, int candidateIndex) {
		HeuristicInterface heuristic = m_aoHeuristics[hIndex];
		SSPSolutionInterface currentSolution = m_aoMemory[currentIndex];

		double depthOfSearch = 0.5;
		double intensityOfMutation = 0.5;
		SSPSolutionInterface candidateSolution = currentSolution.clone();
		double newObjectiveValue = heuristic.apply(candidateSolution, depthOfSearch, intensityOfMutation);

		m_aoMemory[candidateIndex] = candidateSolution;

		if (m_oBestSolution == null || newObjectiveValue < m_oBestSolution.getObjectiveFunctionValue()) {
			m_oBestSolution = candidateSolution.clone();
		}

		return newObjectiveValue;
	}

	@Override
	public double applyHeuristic(int hIndex, int parent1Index, int parent2Index, int candidateIndex) {
		XOHeuristicInterface heuristic = (XOHeuristicInterface) m_aoHeuristics[hIndex];
		SSPSolutionInterface parent1 = m_aoMemory[parent1Index];
		SSPSolutionInterface parent2 = m_aoMemory[parent2Index];

		double depthOfSearch = 0.5;
		double intensityOfMutation = 0.5;
		SSPSolutionInterface child = parent1.clone();
		double newObjectiveValue = heuristic.apply(parent1, parent2, child, depthOfSearch, intensityOfMutation);

		m_aoMemory[candidateIndex] = child;

		if (m_oBestSolution == null || newObjectiveValue < m_oBestSolution.getObjectiveFunctionValue()) {
			m_oBestSolution = child.clone();
		}

		return newObjectiveValue;
	}

	@Override
	public double getBestSolutionValue() {
		if (m_oBestSolution == null) {
			return Double.POSITIVE_INFINITY;
		}
		return m_oBestSolution.getObjectiveFunctionValue();
	}

	@Override
	public double getFunctionValue(int index) {
		return m_aoMemory[index].getObjectiveFunctionValue();
	}

	@Override
	public int getNumberOfHeuristics() {
		return 3; // SDHCwith2opt, ScrambleMutation, InversionMutation
	}

	@Override
	public int getNumberOfInstances() {
		return 7;
	}

	@Override
	public int[] getHeuristicsOfType(HeuristicType type) {
		switch (type) {
			case MUTATION:
				return new int[] {1, 2}; // ScrambleMutation, InversionMutation
			case LOCAL_SEARCH:
				return new int[] {0}; // SDHCwith2opt
			case CROSSOVER:
				return new int[] {}; // No crossover heuristics
			default:
				return new int[] {};
		}
	}

	@Override
	public int[] getHeuristicsThatUseDepthOfSearch() {
		return new int[] {0}; // SDHCwith2opt
	}

	@Override
	public int[] getHeuristicsThatUseIntensityOfMutation() {
		return new int[] {1, 2}; // ScrambleMutation, InversionMutation
	}

	@Override
	public void copySolution(int a, int b) {
		m_aoMemory[b] = m_aoMemory[a].clone();
	}

	@Override
	public boolean compareSolutions(int iIndex1, int iIndex2) {
		return m_aoMemory[iIndex1].getObjectiveFunctionValue() == m_aoMemory[iIndex2].getObjectiveFunctionValue();
	}

	@Override
	public String bestSolutionToString() {
		if (m_oBestSolution == null) {
			return "No best solution available";
		}
		ArrayList<Location> route = m_oInstance.getSolutionAsListOfLocations(m_oBestSolution);
		return formatRoute(route);
	}

	@Override
	public String solutionToString(int index) {
		if (m_aoMemory[index] == null) {
			return "No solution at index " + index;
		}
		ArrayList<Location> route = m_oInstance.getSolutionAsListOfLocations(m_aoMemory[index]);
		return formatRoute(route);
	}

	@Override
	public String toString() {
		return "[YourUsername]'s SSP Domain";
	}

	@Override
	public SSPInstanceInterface getLoadedInstance() {
		return m_oInstance;
	}

	@Override
	public Location[] getRouteOrderedByLocations() {
		if (m_oBestSolution == null) {
			return new Location[0];
		}
		ArrayList<Location> routeList = m_oInstance.getSolutionAsListOfLocations(m_oBestSolution);
		return routeList.toArray(new Location[0]);
	}

	@Override
	public void printBestSolutionFound() {
		if (m_oBestSolution == null) {
			System.out.println("No best solution available");
			return;
		}
		ArrayList<Location> route = m_oInstance.getSolutionAsListOfLocations(m_oBestSolution);
		System.out.println(formatRoute(route));
	}

	@Override
	public void printObjectiveValueOfTheSolutionFound() {
		if (m_oBestSolution == null) {
			System.out.println("No best solution available");
		} else {
			System.out.println(m_oBestSolution.getObjectiveFunctionValue());
		}
	}

	@Override
	public void printInitialSolution() {
		if (m_oInitialSolution == null) {
			System.out.println("No initial solution available");
		} else {
			ArrayList<Location> route = m_oInstance.getSolutionAsListOfLocations(m_oInitialSolution);
			System.out.println(formatRoute(route));
		}
	}

	@Override
	public void printObjectiveValueOfTheInitialSolution() {
		if (m_oInitialSolution == null) {
			System.out.println("No initial solution available");
		} else {
			System.out.println(m_oInitialSolution.getObjectiveFunctionValue());
		}
	}

	public SSPSolution getSolution(int index) {
		return (SSPSolution) m_aoMemory[index];
	}

	public SSPSolution getBestSolution() {
		return (SSPSolution) m_oBestSolution;
	}

	private String formatRoute(ArrayList<Location> route) {
		StringBuilder sb = new StringBuilder();
		for (int i = 0; i < route.size(); i++) {
			Location loc = route.get(i);
			sb.append("(").append(loc.x()).append(",").append(loc.y()).append(")");
			if (i < route.size() - 1) {
				sb.append(" - ");
			}
		}
		return sb.toString();
	}
}