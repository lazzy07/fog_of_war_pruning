package edu.uky.cs.nil.sabre.lazzy;

import java.io.Serial;
import java.util.BitSet;
import java.util.HashMap;
import java.util.HashSet;

import edu.uky.cs.nil.sabre.Entity;
import edu.uky.cs.nil.sabre.comp.CompiledAction;
import edu.uky.cs.nil.sabre.comp.CompiledProblem;
import edu.uky.cs.nil.sabre.etree.EventSet;
import edu.uky.cs.nil.sabre.logic.Parameter;
import edu.uky.cs.nil.sabre.prog.ProgressionCost;
import edu.uky.cs.nil.sabre.prog.ProgressionCostFactory;
import edu.uky.cs.nil.sabre.util.ImmutableArray;
import edu.uky.cs.nil.sabre.util.Worker.Status;

public abstract class FogOfWarCostFactory implements ProgressionCostFactory {
    @Serial
	private static final long serialVersionUID = 1L;
	protected final ProgressionCostFactory other;
	static HashMap<String, FogOfWarCostFactory.DomainData> domains = new HashMap<String, FogOfWarCostFactory.DomainData>();

    static class DomainData {
		public BitSet initActivation = new BitSet();
		public HashMap<String, Entity> entities = new HashMap<String, Entity>();
		public HashSet<String> protagonists = new HashSet<String>();
		
		public DomainData(CompiledProblem problem) {
			this.setAllEntites(problem);
			this.protagonists = DomainData.getProtagonists(problem.name);
			this.protagonistsToBitSet();
		}
		
        /**
         * Sets all entities from the compiled problem into the entities map.
         * @param problem Compiled problem
         */
		private void setAllEntites(CompiledProblem problem) {
			EventSet<CompiledAction> actions = problem.actions;
			for(CompiledAction action : actions) {
				ImmutableArray<Parameter> arguments = action.getSignature().arguments;
				
				for(Parameter arg : arguments) {
					Entity ent = (Entity)arg;
					entities.put(ent.name, ent);
				}
			}
		}

        /**
         * Converts the set of protagonists into a BitSet for quick access.
         */
        private void protagonistsToBitSet() {
			for(String protagonist : this.protagonists) {
				Entity entity = this.entities.get(protagonist);
				this.initActivation.set(entity.id);
			}
		}
		
        /**
         * Returns the protagonists for a given problem name.
         * @param problemName The name of the problem.
         * @return  A set of protagonist names for the problem.
         * @throws Error if the problem name is unknown.
         */
		public static HashSet<String> getProtagonists(String problemName) {
		    HashSet<String> protagonists = new HashSet<>();

		    if (problemName.contains("aladdin")) { 
		        protagonists.add("Aladdin");
		    } else if (problemName.contains("basketball")) {
		        protagonists.add("Sherlock"); 
		    } else if (problemName.contains("bribery")) { 
		        protagonists.add("Villain");
		    } else if (problemName.contains("deerhunter")) { 
		        protagonists.add("Bubba");
		    } else if (problemName.contains("fantasy")) { 
		        protagonists.add("Talia");
		    } else if (problemName.contains("gramma")) { 
		        protagonists.add("Tom");
		    } else if (problemName.contains("hospital")) { 
		        protagonists.add("Hathaway");
		    } else if (problemName.contains("jailbreak")) { 
		        protagonists.add("Ernest"); 
		        protagonists.add("Roy");
		    } else if (problemName.contains("lovers")) { 
		        protagonists.add("C1");
		    } else if (problemName.contains("macguffin")) { 
		        protagonists.add("Tom");
		    } else if (problemName.contains("raiders")) { 
		        protagonists.add("Jones");
		    } else if (problemName.contains("secretagent")) { 
		        protagonists.add("SecretAgent");
		    } else if (problemName.contains("space")) { 
		        protagonists.add("Zoe");
		    } else if (problemName.contains("treasure")) { 
		        protagonists.add("Hawkins");
		    } else if (problemName.contains("treasurehunt")) { 
		        protagonists.add("Blackbeard");
		    } else if (problemName.contains("western")) { 
		        protagonists.add("Hank");
		    } else {
		        throw new Error("Unknown domain: " + problemName);
		    }

		    return protagonists;
		}
    }

    public FogOfWarCostFactory(ProgressionCostFactory other) {	
		this.other = other;
	}

    public abstract ProgressionCost getCost(CompiledProblem problem, Status status);

    /**
     * Returns a BitSet representing the initial activation of protagonists in the problem.
     * This BitSet is used to track which protagonists are active at the start of the problem.
     * @param problem The compiled problem for which the BitSet is requested.
     * @return A BitSet where each bit corresponds to a protagonist's activation status.
     */
    public BitSet getBitSet(CompiledProblem problem) {
		if(!FogOfWarCostFactory.domains.containsKey(problem.name)) {
			FogOfWarCostFactory.domains.put(problem.name, new DomainData(problem));
		}
		
		return FogOfWarCostFactory.domains.get(problem.name).initActivation;
	}
	
    /**
     * Tester method to ensure that the planner is working correctly.
     * @param problem The compiled problem to test.
     */
	@SuppressWarnings("unused")
    private void tester(CompiledProblem problem) {
		
		BitSet bitSet = getBitSet(problem);

		int bitSetSize = bitSet.cardinality();
		DomainData domainData = FogOfWarCostFactory.domains.get(problem.name);
		int protagonistsSize = domainData.protagonists.size();
		
		if(bitSetSize != protagonistsSize) {
			throw new Error("Something is wrong!!!!!!");
		}
		
		BitSet newSet = new BitSet();
		for(String protagonist : DomainData.getProtagonists(problem.name)) {
			Entity ent = domainData.entities.get(protagonist);
			
			if(ent == null) {
				throw new Error("No entity found! Check");
			}
			newSet.set(ent.id);
		}
		
		newSet.xor(domainData.initActivation);
		
		if(!newSet.isEmpty()) {
			throw new Error("Bit set is compromized");
		}
	}
}
