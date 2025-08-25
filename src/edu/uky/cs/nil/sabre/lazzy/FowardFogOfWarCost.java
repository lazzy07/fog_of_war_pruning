package edu.uky.cs.nil.sabre.lazzy;

import edu.uky.cs.nil.sabre.Entity;
import edu.uky.cs.nil.sabre.comp.CompiledAction;
import edu.uky.cs.nil.sabre.comp.CompiledEvent;
import edu.uky.cs.nil.sabre.logic.Parameter;
import edu.uky.cs.nil.sabre.prog.ProgressionCost;
import edu.uky.cs.nil.sabre.prog.ProgressionNode;
import edu.uky.cs.nil.sabre.ptree.ProgressionTree;
import edu.uky.cs.nil.sabre.util.ImmutableArray;

import java.util.BitSet;

public class FowardFogOfWarCost extends FogOfWarCost {
    public FowardFogOfWarCost(FogOfWarCostFactory factory, ProgressionCost other) {
        super(factory, other);
    }


    @Override
    protected <N> boolean isPlanValid(ProgressionNode<N> startNode, ProgressionTree tree) {
        return !isPlanValidRecurse((long)startNode.getNode(), tree, (BitSet)this.factory.getBitSet(tree.problem).clone(), null).isEmpty();
    }

    protected <N> BitSet isPlanValidRecurse(long currNodeId, ProgressionTree tree, BitSet currentSet, CompiledAction actionToCheck){
        long nextNodeId = tree.getBefore(currNodeId);
        CompiledEvent currEvent = tree.getEvent(currNodeId);

        if(currNodeId == nextNodeId){ // At the root
            return currentSet;
        } else { // We are not at the root
            if(currEvent instanceof CompiledAction currAction && !isDummy(tree, currEvent)){
                ImmutableArray<Parameter> parameters = currAction.signature.arguments;
                if(actionToCheck != null){

                    if (parameters.size() == 0) {
                        return currentSet;
                    }

                    for(Parameter param : parameters){
                        Entity ent = (Entity) param;
                        currentSet.set(ent.id);
                    }

                    return this.isPlanValidRecurse(nextNodeId, tree, currentSet, actionToCheck);
                }else{ //This is the true current action that we need to check.

                    BitSet toTestSet = this.isPlanValidRecurse(nextNodeId, tree, currentSet, currAction);

                    BitSet actionBitSet = new BitSet();
                    for (Parameter param : parameters) {
                        Entity ent = (Entity) param;
                        actionBitSet.set(ent.id);
                    }

                    actionBitSet.and(toTestSet);

                    return actionBitSet;
                }
            }else{
                return this.isPlanValidRecurse(nextNodeId, tree, currentSet, null);
            }
        }
    }
}
