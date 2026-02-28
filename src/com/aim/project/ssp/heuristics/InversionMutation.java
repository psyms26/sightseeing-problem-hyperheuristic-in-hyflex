package com.aim.project.ssp.heuristics;

import com.aim.project.ssp.interfaces.HeuristicInterface;
import com.aim.project.ssp.interfaces.ObjectiveFunctionInterface;
import com.aim.project.ssp.interfaces.SSPSolutionInterface;

import java.util.Random;

public class InversionMutation extends HeuristicOperators implements HeuristicInterface {

    public InversionMutation(Random random) {
        super(random);
    }

    @Override
    public double apply(SSPSolutionInterface solution, double depthOfSearch, double intensityOfMutation) {
        int[] rep = solution.getSolutionRepresentation().getSolutionRepresentation();
        int[] newRep = rep.clone();

        // Select a segment to invert
        int point1 = m_oRandom.nextInt(rep.length);
        int point2 = m_oRandom.nextInt(rep.length);
        if (point1 > point2) {
            int temp = point1;
            point1 = point2;
            point2 = temp;
        }

        // Invert the segment
        int left = point1;
        int right = point2;
        while (left < right) {
            swap(newRep, left, right);
            left++;
            right--;
        }

        solution.getSolutionRepresentation().setSolutionRepresentation(newRep);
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