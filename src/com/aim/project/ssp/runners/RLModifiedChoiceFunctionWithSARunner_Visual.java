package com.aim.project.ssp.runners;

import AbstractClasses.HyperHeuristic;
import com.aim.project.ssp.hyperheuristics.RLModifiedChoiceFunctionWithSA;

public class RLModifiedChoiceFunctionWithSARunner_Visual extends HH_Runner_Visual {

    @Override
    protected HyperHeuristic getHyperHeuristic(long seed) {
        return new RLModifiedChoiceFunctionWithSA(seed);
    }

    public static void main(String[] args) {
        RLModifiedChoiceFunctionWithSARunner_Visual runner = new RLModifiedChoiceFunctionWithSARunner_Visual();
        runner.run();
    }
}