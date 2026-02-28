package com.aim.project.ssp.heuristics;

import com.aim.project.ssp.interfaces.HeuristicInterface;
import com.aim.project.ssp.interfaces.ObjectiveFunctionInterface;
import com.aim.project.ssp.interfaces.SSPSolutionInterface;

import java.util.Random;

public class ScrambleMutation extends HeuristicOperators implements HeuristicInterface {

    public ScrambleMutation(Random random) {
        super(random);
    }

    @Override
    public double apply(SSPSolutionInterface solution, double depthOfSearch, double intensityOfMutation) {
        int[] rep = solution.getSolutionRepresentation().getSolutionRepresentation();
        int[] newRep = rep.clone();

        // Select a segment to scramble
        int point1 = m_oRandom.nextInt(rep.length);
        int point2 = m_oRandom.nextInt(rep.length);
        if (point1 > point2) {
            int temp = point1;
            point1 = point2;
            point2 = temp;
        }

        // Scramble the segment
        for (int i = point1; i <= point2; i++) {
            int j = point1 + m_oRandom.nextInt(point2 - point1 + 1);
            swap(newRep, i, j);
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
