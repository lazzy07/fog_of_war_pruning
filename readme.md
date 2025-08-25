# Fog of War Pruning algorithm

Fog of War is a research-driven extension to the SABRE narrative planning system. SABRE is a state-space narrative planner that uses forward-chaining heuristic search to generate story plans for multiple agents. Fog of War enhances SABRE by introducing a novel pruning mechanism inspired by the "fog of war" concept in strategy games to speed up narrative plan generation.

Fog of War extends SABRE’s progression cost search by preventing the planner from exploring story branches where new characters or entities appear without proper introduction. By pruning these implausible narrative steps, the planner restricts the search space, resulting in faster planning and more coherent storylines.

The Fog of War project builds upon SABRE’s codebase, so it either includes SABRE as a library or as part of its source. Ensure you have access to the SABRE planner code (the extension is packaged under the same namespace).

## Usage

The project’s bench package includes sample usage demonstrating Fog of War. For instance, there may be a class that runs through a set of narrative planning problems twice: once with a normal cost function, and once with that cost function wrapped in Fog of War, and then reports the performance (nodes expanded, time taken, etc.).

## Licence
SABRE is released under the Creative Commons Attribution-NonCommercial 4.0 International License (CC BY-NC 4.0).
Fog of War is expected to follow the same terms.

## Installation
Prerequisites: Java JDK 8 or higher.

1. Clone the repository from GitHub.
2. After build, you will have a JAR file (e.g., `sabre.jar`) including Fog of War.