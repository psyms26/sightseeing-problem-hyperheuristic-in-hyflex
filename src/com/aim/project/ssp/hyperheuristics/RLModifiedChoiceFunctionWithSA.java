package com.aim.project.ssp.hyperheuristics;

import AbstractClasses.HyperHeuristic;
import AbstractClasses.ProblemDomain;
import com.aim.project.ssp.SightseeingProblemDomain;

import java.util.Arrays;
import java.util.Random;

public class RLModifiedChoiceFunctionWithSA extends HyperHeuristic {

    private final Random random;
    private SightseeingProblemDomain problem;

    // Choice Function and RL parameters
    private final int numHeuristics = 3; // SDHCwith2opt, ScrambleMutation, InversionMutation
    private double[] f1; // Recent improvement for each heuristic
    private double[] f2; // Time since last used
    private double[] scores; // RL scores for each heuristic
    private int[] lastUsed; // Iteration when each heuristic was last used
    private final double alpha = 0.2; // RL learning rate
    private final double w1 = 0.5; // Weight for f1
    private final double w2 = 0.5; // Weight for f2

    // Simulated Annealing parameters
    private final double initialTemperature = 1000.0;

    public RLModifiedChoiceFunctionWithSA(long seed) {
        super(seed);
        this.random = new Random(seed);
    }

    @Override
    protected void solve(ProblemDomain problemDomain) {
        this.problem = (SightseeingProblemDomain) problemDomain;

        // Initialize memory
        problem.setMemorySize(2); // Only need current and candidate solutions
        problem.initialiseSolution(0); // Current solution

        // Initialize choice function and RL parameters
        f1 = new double[numHeuristics];
        f2 = new double[numHeuristics];
        scores = new double[numHeuristics];
        lastUsed = new int[numHeuristics];
        Arrays.fill(f1, 0.0);
        Arrays.fill(f2, 0.0);
        Arrays.fill(scores, 1.0);
        Arrays.fill(lastUsed, 0);

        int currentSolutionIndex = 0;
        int bestSolutionIndex = 0;
        double bestObjectiveValue = problem.getFunctionValue(currentSolutionIndex);
        int iteration = 0;

        while (!hasTimeExpired()) {
            // Update f2 (time since last used)
            for (int i = 0; i < numHeuristics; i++) {
                f2[i] = iteration - lastUsed[i];
            }

            // Select heuristic using choice function
            int heuristicIndex = selectHeuristic();

            // Apply heuristic (no crossover heuristics)
            double currentObjectiveValue = problem.getFunctionValue(currentSolutionIndex);
            double newObjectiveValue = problem.applyHeuristic(heuristicIndex, currentSolutionIndex, currentSolutionIndex);

            // Simulated Annealing acceptance
            double temperature = initialTemperature * (1.0 - (double) getElapsedTime() / getTimeLimit());
            double delta = newObjectiveValue - currentObjectiveValue;
            if (delta < 0 || random.nextDouble() < Math.exp(-delta / temperature)) {
                // Accept the new solution
                double improvement = -delta; // Positive if better
                f1[heuristicIndex] = improvement;
                // Update RL score
                scores[heuristicIndex] += alpha * (improvement - scores[heuristicIndex]);
            } else {
                // Revert to current solution
                problem.copySolution(currentSolutionIndex, currentSolutionIndex);
                f1[heuristicIndex] = 0.0; // No improvement
            }

            // Update last used
            lastUsed[heuristicIndex] = iteration;

            // Update best solution
            newObjectiveValue = problem.getFunctionValue(currentSolutionIndex);
            if (newObjectiveValue < bestObjectiveValue) {
                bestObjectiveValue = newObjectiveValue;
                bestSolutionIndex = currentSolutionIndex;
            }

            iteration++;
        }

        // Copy best solution to index 0
        if (bestSolutionIndex != 0) {
            problem.copySolution(bestSolutionIndex, 0);
        }
    }

    private int selectHeuristic() {
        double[] choiceValues = new double[numHeuristics];
        double maxValue = Double.NEGATIVE_INFINITY;
        int bestHeuristic = 0;

        for (int i = 0; i < numHeuristics; i++) {
            choiceValues[i] = w1 * f1[i] + w2 * f2[i] + scores[i];
            if (choiceValues[i] > maxValue) {
                maxValue = choiceValues[i];
                bestHeuristic = i;
            }
        }

        return bestHeuristic;
    }

    @Override
    public String toString() {
        return "RL-Modified Choice Function with Simulated Annealing Style Acceptance: Learning Hyper-heuristic";
    }
}