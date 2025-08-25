package edu.uky.cs.nil.sabre.lazzy;

import java.io.FileWriter;
import java.io.IOException;
import java.lang.reflect.Field;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.BitSet;
import java.util.HashSet;

import edu.uky.cs.nil.sabre.Entity;
import edu.uky.cs.nil.sabre.comp.CompiledAction;
import edu.uky.cs.nil.sabre.comp.CompiledEvent;
import edu.uky.cs.nil.sabre.comp.CompiledProblem;
import edu.uky.cs.nil.sabre.logic.Parameter;
import edu.uky.cs.nil.sabre.lazzy.FogOfWarCostFactory.DomainData;
import edu.uky.cs.nil.sabre.prog.ProgressionCost;
import edu.uky.cs.nil.sabre.prog.ProgressionNode;
import edu.uky.cs.nil.sabre.prog.ProgressionSpace;
import edu.uky.cs.nil.sabre.ptree.ProgressionTree;
import edu.uky.cs.nil.sabre.ptree.ProgressionTreeSpace;
import edu.uky.cs.nil.sabre.util.ImmutableArray;

public abstract class FogOfWarCost implements ProgressionCost {

    protected final ProgressionCost other;
    protected FogOfWarCostFactory factory;
    protected final static String fileName = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyMMdd_HHmmss")) + "_log.txt";
	
    public FogOfWarCost(FogOfWarCostFactory factory, ProgressionCost other){
        this.other = other;
        this.factory = factory;
    }

    @Override
    public <N> double evaluate(ProgressionNode<N> node) {

        this.factory.getBitSet(node.getProblem());
        DomainData d = FogOfWarCostFactory.domains.get(node.getProblem().name);

        boolean isValidPlan = this.isValidPlan(node);

        return isValidPlan ? other.evaluate(node) : Double.POSITIVE_INFINITY;
    }

    protected <N> boolean isValidPlan(ProgressionNode<N> currentNode) {
		ProgressionSpace<N> space = currentNode.getSpace();
		
		ProgressionTreeSpace treeSpace = (ProgressionTreeSpace) space;
		
		Field f;
		try {
			f = treeSpace.getClass().getDeclaredField("tree");
			f.setAccessible(true);
			ProgressionTree tree = (ProgressionTree) f.get(treeSpace);
			return isPlanValid(currentNode, tree);
		} catch (Exception e) {
			e.printStackTrace();
		}
		return false;
	}

    protected final boolean isDummy(ProgressionTree tree, CompiledEvent event) {
		return event.getID() >= ((CompiledProblem) tree.problem).events.size();
	}

    /**
     * Check if the plan is valid
     */
    protected abstract <N> boolean isPlanValid(ProgressionNode<N> startNode, ProgressionTree tree);
}
