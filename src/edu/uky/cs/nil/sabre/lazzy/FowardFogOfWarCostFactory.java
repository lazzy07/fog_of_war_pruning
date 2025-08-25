package edu.uky.cs.nil.sabre.lazzy;

import edu.uky.cs.nil.sabre.comp.CompiledProblem;
import edu.uky.cs.nil.sabre.prog.ProgressionCost;
import edu.uky.cs.nil.sabre.prog.ProgressionCostFactory;
import edu.uky.cs.nil.sabre.util.Worker;

public class FowardFogOfWarCostFactory extends FogOfWarCostFactory {
    public FowardFogOfWarCostFactory(ProgressionCostFactory other) {
        super(other);
    }

    @Override
    public ProgressionCost getCost(CompiledProblem problem, Worker.Status status) {
        return new FowardFogOfWarCost(this, other.getCost(problem, status));
    }
}
