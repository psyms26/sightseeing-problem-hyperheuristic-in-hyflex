package com.aim.project.ssp.heuristics;

import com.aim.project.ssp.interfaces.HeuristicInterface;
import com.aim.project.ssp.interfaces.ObjectiveFunctionInterface;
import com.aim.project.ssp.interfaces.SSPSolutionInterface;
import com.aim.project.ssp.solution.SSPSolution;
import com.aim.project.ssp.solution.SolutionRepresentation;

import java.util.Random;

public class SDHCwith2opt extends HeuristicOperators implements HeuristicInterface {

    public SDHCwith2opt(Random random) {
        super(random);
    }

    @Override
    public double apply(SSPSolutionInterface solution, double depthOfSearch, double intensityOfMutation) {
        int[] rep = solution.getSolutionRepresentation().getSolutionRepresentation();
        double currentValue = solution.getObjectiveFunctionValue();
        boolean improved;

        do {
            improved = false;
            int bestI = -1, bestJ = -1;
            double bestValue = currentValue;

            // Try all 2-opt moves
            for (int i = 0; i < rep.length - 1; i++) {
                for (int j = i + 2; j < rep.length; j++) {
                    int[] newRep = rep.clone();
                    // Reverse segment from i+1 to j
                    int left = i + 1;
                    int right = j;
                    while (left < right) {
                        swap(newRep, left, right);
                        left++;
                        right--;
                    }
                    // Create a temporary solution to evaluate
                    SSPSolutionInterface tempSolution = new SSPSolution(new SolutionRepresentation(newRep), (int) currentValue);
                    double newValue = calculateObjectiveValue(tempSolution);
                    if (newValue < bestValue) {
                        bestValue = newValue;
                        bestI = i;
                        bestJ = j;
                        improved = true;
                    }
                }
            }

            if (improved) {
                // Apply the best 2-opt move
                int left = bestI + 1;
                int right = bestJ;
                while (left < right) {
                    swap(rep, left, right);
                    left++;
                    right--;
                }
                currentValue = bestValue;
            }
        } while (improved);

        // Update the solution with the final representation and objective value
        solution.getSolutionRepresentation().setSolutionRepresentation(rep);
        return calculateObjectiveValue(solution);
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