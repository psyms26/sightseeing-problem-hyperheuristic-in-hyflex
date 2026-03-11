# Solving the Sightseeing Problem with Hyper-heuristics in HyFlex

## Overview

This project provides a Java-based solution for the Sightseeing Problem (SSP), a variant of the Traveling Salesperson Problem (TSP). It is implemented within the HyFlex (Hyper-heuristics Flexible) framework. The primary goal is to find the shortest possible route that starts at a hotel, visits a set of predefined points of interest exactly once, and ends at an airport. The repository features various low-level heuristics and a sophisticated selection hyper-heuristic that combines a Reinforcement Learning-based choice function with a Simulated Annealing acceptance criterion.

## The Sightseeing Problem (SSP)

The SSP is an NP-hard optimization problem. Given a set of locations (a hotel, an airport, and several points of interest), the objective is to determine the optimal sequence of visiting these points to minimize the total travel distance. The journey must begin at the hotel and conclude at the airport. This project uses the ceiling of the Euclidean distance to calculate the cost between any two locations.

## Project Structure

The codebase is organized into several key packages:
*   `src/com/aim/project/ssp/`: The root package for the SSP implementation.
    *   `instance/`: Contains classes for loading and representing SSP instances from `.ssp` files.
    *   `solution/`: Defines the data structures for representing a tour (a potential solution).
    *   `heuristics/`: Implements a variety of low-level search operators (mutations, local search, and crossovers).
    *   `hyperheuristics/`: Contains the high-level hyper-heuristic strategies for selecting and applying low-level heuristics.
    *   `runners/`: Provides executable classes to run the hyper-heuristics and visualize the resulting tour.
    *   `visualiser/`: Includes a simple GUI to display the best-found route graphically.
*   `instances/ssp/`: A collection of `.ssp` files representing different problem instances, from small-scale examples to larger, more complex scenarios based on real-world data.

## Implemented Heuristics

The framework includes a set of low-level heuristics that operate on a solution to explore the search space.

### Local Search Heuristics
*   **Steepest Descent Hill Climbing with 2-opt (`SDHCwith2opt`)**: An iterative improvement heuristic that repeatedly applies the best 2-opt move until no further improvement can be made.
*   **Davis's Hill Climbing (`DavissHillClimbing`)**: A hill-climbing algorithm that evaluates all possible adjacent swaps and applies the one with the greatest improvement.
*   **Next Descent (`NextDescent`)**: A local search heuristic that applies the *first* improving adjacent swap it finds in a sequential scan.

### Mutation Heuristics
*   **Scramble Mutation (`ScrambleMutation`)**: Randomly shuffles a subsection of the tour.
*   **Inversion Mutation (`InversionMutation`)**: Reverses the order of a randomly selected subsequence of the tour.
*   **Adjacent Swap (`AdjacentSwap`)**: Performs a set number of swaps between adjacent locations in the tour.
*   **Reinsertion (`Reinsertion`)**: Moves one location to a different position within the tour.

### Crossover Heuristics
*   **Order Crossover (OX) (`OX`)**: A crossover operator that preserves the relative order of locations from one parent while incorporating information from a second parent.
*   **Partially-Mapped Crossover (PMX) (`PMXCrossover`)**: Creates an offspring by combining segments from two parent solutions while maintaining the validity of the tour.

## Implemented Hyper-heuristics

*   **`SR_IE_HH`**: A Simple Random hyper-heuristic that randomly selects a low-level heuristic at each step and accepts the new solution if its quality is Improving or Equal (IE) to the current one.
*   **`RLModifiedChoiceFunctionWithSA`**: A sophisticated selection hyper-heuristic that embodies the core of this project. It features:
    *   **Reinforcement Learning (RL) Choice Function**: Selects a heuristic based on a weighted combination of its recent performance (improvement), the time elapsed since it was last used, and a dynamically updated RL score.
    *   **Simulated Annealing (SA) Acceptance Criterion**: Decides whether to accept a new solution (even a worse one) based on a probability function that decreases over time, allowing the search to escape local optima.

## Getting Started

### Dependencies
This project requires the HyFlex framework JAR. The IntelliJ project is configured to look for `HyFlex_1.0.0_ThreadTimer.jar` in the parent directory of the project folder.

### Running the Solver
You can run the different hyper-heuristics by executing the `main` method in the corresponding runner class located in the `src/com/aim/project/ssp/runners/` directory.

1.  **Set up your IDE**: Import the project into an IDE like IntelliJ IDEA or Eclipse. Ensure the `HyFlex_1.0.0_ThreadTimer.jar` is added to the project's build path.
2.  **Choose a Runner**:
    *   To see the advanced RL-based hyper-heuristic in action, run `RLModifiedChoiceFunctionWithSARunner_Visual.java`.
    *   To run the simple random hyper-heuristic, execute `SR_IE_VisualRunner.java`.
    *   To test the initial solution generation, use `InitialisationTest_Runner.java`.

Running a visual runner will execute the chosen hyper-heuristic on a default problem instance for a set time limit. After completion, it will print the initial and best-found solutions to the console and display the best route in a graphical window. You can change the instance loaded by modifying the `problem.loadInstance(INSTANCE_ID)` line in the `HH_Runner_Visual.java` file.

## Problem Instances

The `instances/ssp/` directory contains several problem instances, including:
*   `square.ssp`: A simple geometric problem.
*   `libraries-15.ssp`: 15 library locations in Nottingham.
*   `carparks-40.ssp`: 40 car park locations in Nottingham.
*   `tramstops-85.ssp`: 85 tram stop locations in Nottingham.
*   `grid.ssp`, `clustered.ssp`: Artificially generated instances with specific structures.
*   `chatgpt-instance-100.ssp`: An instance with 100 locations generated by ChatGPT.
