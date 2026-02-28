package com.aim.project.ssp.heuristics;

import com.aim.project.ssp.interfaces.ObjectiveFunctionInterface;
import com.aim.project.ssp.interfaces.SSPSolutionInterface;
import com.aim.project.ssp.interfaces.XOHeuristicInterface;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;


public class PMXCrossover extends HeuristicOperators implements XOHeuristicInterface {

    public PMXCrossover(Random random) {
        super(random);
    }

    @Override
    public double apply(SSPSolutionInterface solution, double depthOfSearch, double intensityOfMutation) {
        // Not used for crossover heuristics
        return -1.0;
    }

    @Override
    public double apply(SSPSolutionInterface p1, SSPSolutionInterface p2, SSPSolutionInterface c, double depthOfSearch, double intensityOfMutation) {
        int[] parent1 = p1.getSolutionRepresentation().getSolutionRepresentation().clone();
        int[] parent2 = p2.getSolutionRepresentation().getSolutionRepresentation().clone();
        int[] child = new int[parent1.length];
        int length = parent1.length;

        if (length < 2) {
            System.arraycopy(parent1, 0, child, 0, length);
            c.getSolutionRepresentation().setSolutionRepresentation(child);
            return calculateObjectiveValue(c);
        }

        // Select two crossover points
        int cut1 = m_oRandom.nextInt(length);
        int cut2 = m_oRandom.nextInt(length);
        if (cut1 > cut2) {
            int temp = cut1;
            cut1 = cut2;
            cut2 = temp;
        }
        if (cut1 == cut2) {
            cut2 = Math.min(cut1 + 1, length - 1);
        }

        // Copy the segment from parent1 to child
        for (int i = cut1; i <= cut2; i++) {
            child[i] = parent1[i];
        }

        // Create mappings between parent1 and parent2 for the segment
        Map<Integer, Integer> mapping = new HashMap<>();
        for (int i = cut1; i <= cut2; i++) {
            mapping.put(parent1[i], parent2[i]);
            mapping.put(parent2[i], parent1[i]);
        }

        // Fill the remaining positions using parent2 and the mappings
        for (int i = 0; i < length; i++) {
            if (i < cut1 || i > cut2) {
                int value = parent2[i];
                while (mapping.containsKey(value)) {
                    value = mapping.get(value);
                }
                child[i] = value;
            }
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
    public void setObjectiveFunction(ObjectiveFunctionInterface oObjectiveFunction) {
        super.setObjectiveFunction(oObjectiveFunction);
    }
}