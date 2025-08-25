package edu.uky.cs.nil.sabre.bench;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.lang.reflect.Field;
import java.time.LocalDateTime;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

import edu.uky.cs.nil.sabre.Solution;
import edu.uky.cs.nil.sabre.comp.ActionShuffler;
import edu.uky.cs.nil.sabre.comp.CompiledAction;
import edu.uky.cs.nil.sabre.io.DefaultPrinter;
import edu.uky.cs.nil.sabre.io.Printer;
import edu.uky.cs.nil.sabre.lazzy.FogOfWarCostFactory;
import edu.uky.cs.nil.sabre.lazzy.FowardFogOfWarCostFactory;
import edu.uky.cs.nil.sabre.prog.*;
import edu.uky.cs.nil.sabre.prog.ProgressionPlanner.Method;
import edu.uky.cs.nil.sabre.search.Planner;
import edu.uky.cs.nil.sabre.search.Result;
import edu.uky.cs.nil.sabre.util.Worker;
import edu.uky.cs.nil.sabre.util.Worker.Status;
// -Xms256G -Xmx512G -XX:+UseG1GC -XX:+UseStringDeduplication -XX:+ParallelRefProcEnabled -XX:+AlwaysPreTouch
/**
 * Defines the suite of {@link Benchmark benchmark problems} and a set of {@link
 * ProgressionPlanner planners}, runs each planner on each problem, and outputs
 * the results.
 * 
 * @author Stephen G. Ware
 */
public class Main {

	protected final static String fileName = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyMMdd_HHmmss")) + "_sol";

	/** The number of parallel processes to run tests on */
	public static final int THREADS = 12;

	/**
	 * The maximum number of nodes a {@link ProgressionSearch search} may {@link
	 * ProgressionSearch#getVisited() visit} before it fails
	 */
	public static final long SEARCH_LIMIT = 1000000;
	
	/**
	 * The maximum number of nodes a {@link ProgressionSearch search} may
	 * {@link ProgressionSearch#getGenerated() generate} before it fails
	 */
	public static final long SPACE_LIMIT = Planner.UNLIMITED_NODES;
	
	/**
	 * The maximum number of milliseconds a {@link ProgressionSearch search} may
	 * take before it fails
	 */
	public static final long TIME_LIMIT = Planner.UNLIMITED_TIME;
	
	/** The number of times to run each planner on each problem */
	public static final int RUNS = 10;
	
	/**
	 * Whether or not the order of actions should be {@link ActionShuffler
	 * shuffled} between runs
	 */
	public static final boolean SHUFFLE = true;
	
	/**
	 * Returns a list of all the {@link Benchmark benchmark problems} to test.
	 * 
	 * @return a list of benchmark problems
	 */
	private static final List<Benchmark> getProblems() {
		int runType = 3; // 0 - Fast Domains, 1 - Slow Domains, 2 - All Domains, 3 - Tests
		ArrayList<Benchmark> list = new ArrayList<>();
		
		if(runType == 0){
			/*						Name				File				Goal	ATL		CTL		EL  */
			list.add(new Benchmark("bribery", 			"bribery",			1,		5,		5,		2	)); //OK
			list.add(new Benchmark("deerhunter_any",	"deerhunter",		1,		10,		6,		1	)); //OK
			list.add(new Benchmark("secretagent",		"secretagent",		1,		8,		8,		1	)); //OK
			list.add(new Benchmark("hospital_any",		"hospital",			1,		11,		5,		3	)); //OK
			list.add(new Benchmark("basketball_any",	"basketball",		1,		7,		5,		2	)); //OK
			list.add(new Benchmark("fantasy_any",		"fantasy",			1,		9,		3,		2	)); //OK
			list.add(new Benchmark("fantasy_two",		"fantasy",			2,		9,		3,		2	)); //OK
			list.add(new Benchmark("space_any",			"space",			1,		9,		3,		1	)); //OK
			list.add(new Benchmark("space_two",			"space",			2,		9,		3,		1	)); //OK
			list.add(new Benchmark("space_three",		"space",			3,		9,		3,		1	)); //OK
			list.add(new Benchmark("space_four",		"space",			4,		9,		3,		1	)); //OK
			list.add(new Benchmark("space_all",			"space",			5,		9,		3,		1	)); //OK
			list.add(new Benchmark("raiders",			"raiders",			1,		7,		4,		1	)); //OK
			list.add(new Benchmark("treasure",			"treasure",			1,		4,		4,		3	)); //OK
			list.add(new Benchmark("gramma_any",		"gramma",			1,		6,		5,		2	)); //OK
			list.add(new Benchmark("gramma_win",		"gramma",			2,		6,		5,		2	)); //OK
			list.add(new Benchmark("jailbreak_lose",	"jailbreak",		1,		7,		6,		1	)); //OK
			list.add(new Benchmark("jailbreak_escape",	"jailbreak",		3,		7,		6,		1	)); //OK
		} else if (runType == 1) {
			/*						Name				File				Goal	ATL		CTL		EL  */
			list.add(new Benchmark("deerhunter_both",	"deerhunter",		2,		10,		6,		1	)); //Slow
			list.add(new Benchmark("aladdin_any",		"aladdin",			1,		13,		10,		2	)); //Slow
			list.add(new Benchmark("aladdin_both",		"aladdin",			2,		13,		10,		2	)); //Slow
			list.add(new Benchmark("hospital_both",		"hospital",			2,		11,		5,		3	)); //Slow
			list.add(new Benchmark("basketball_both",	"basketball",		2,		7,		5,		2	)); //Slow
			list.add(new Benchmark("western",			"western",			1,		8,		5,		1	)); //Slow
			list.add(new Benchmark("fantasy_all",		"fantasy",			3,		9,		3,		2	)); //Slow
			list.add(new Benchmark("jailbreak_revenge",	"jailbreak",		6,		7,		6,		1	)); //Slow
			list.add(new Benchmark("lovers",			"lovers",			1,		5,		5,		2	)); //Slow
		} else if (runType == 2){
			list.add(new Benchmark("bribery", 			"bribery",			1,		5,		5,		2	)); //OK
			list.add(new Benchmark("deerhunter_any",	"deerhunter",		1,		10,		6,		1	)); //OK
			list.add(new Benchmark("deerhunter_both",	"deerhunter",		2,		10,		6,		1	)); //Slow
			list.add(new Benchmark("secretagent",		"secretagent",		1,		8,		8,		1	)); //OK
			list.add(new Benchmark("aladdin_any",		"aladdin",			1,		13,		10,		2	)); //Slow
			list.add(new Benchmark("aladdin_both",		"aladdin",			2,		13,		10,		2	)); //Slow
			list.add(new Benchmark("hospital_any",		"hospital",			1,		11,		5,		3	)); //OK
			list.add(new Benchmark("hospital_both",		"hospital",			2,		11,		5,		3	)); //Slow
			list.add(new Benchmark("basketball_any",	"basketball",		1,		7,		5,		2	)); //OK
			list.add(new Benchmark("basketball_both",	"basketball",		2,		7,		5,		2	)); //Slow
			list.add(new Benchmark("western",			"western",			1,		8,		5,		1	)); //Slow
			list.add(new Benchmark("fantasy_any",		"fantasy",			1,		9,		3,		2	)); //OK
			list.add(new Benchmark("fantasy_two",		"fantasy",			2,		9,		3,		2	)); //OK
			list.add(new Benchmark("fantasy_all",		"fantasy",			3,		9,		3,		2	)); //Slow
			list.add(new Benchmark("space_any",			"space",			1,		9,		3,		1	)); //OK
			list.add(new Benchmark("space_two",			"space",			2,		9,		3,		1	)); //OK
			list.add(new Benchmark("space_three",		"space",			3,		9,		3,		1	)); //OK
			list.add(new Benchmark("space_four",		"space",			4,		9,		3,		1	)); //OK
			list.add(new Benchmark("space_all",			"space",			5,		9,		3,		1	)); //OK
			list.add(new Benchmark("raiders",			"raiders",			1,		7,		4,		1	)); //OK
			list.add(new Benchmark("treasure",			"treasure",			1,		4,		4,		3	)); //OK
			list.add(new Benchmark("gramma_any",		"gramma",			1,		6,		5,		2	)); //OK
			list.add(new Benchmark("gramma_win",		"gramma",			2,		6,		5,		2	)); //OK
			list.add(new Benchmark("jailbreak_lose",	"jailbreak",		1,		7,		6,		1	)); //OK
			list.add(new Benchmark("jailbreak_escape",	"jailbreak",		3,		7,		6,		1	)); //OK
			list.add(new Benchmark("jailbreak_revenge",	"jailbreak",		6,		7,		6,		1	)); //Slow
			list.add(new Benchmark("lovers",			"lovers",			1,		5,		5,		2	)); //Slow
		} else if (runType == 3) {
			//Do the tests
//			list.add(new Benchmark("space_all",			"space",			5,		9,		3,		1	)); //OK
			list.add(new Benchmark("space_any",			"space",			1,		9,		3,		1	)); //OK
		}

		return list;
	}
	
	/**
	 * Returns a list of {@link ProgressionPlanner progression planners} to test
	 * each problem on.
	 * 
	 * @return a list of planners
	 */
	private static final List<ProgressionPlanner> getPlanners() {
		ArrayList<ProgressionPlanner> list = new ArrayList<>();
		ProgressionCostFactory t = ProgressionCostFactory.TEMPORAL;
		ProgressionCostFactory reach = new RepeatedRootHeuristic.Factory(ReachabilityHeuristic.FACTORY);
		ProgressionCostFactory hplus = new RepeatedRootHeuristic.Factory(GraphHeuristic.SUM);
		ProgressionCostFactory hmax = new RepeatedRootHeuristic.Factory(GraphHeuristic.MAX);
		ProgressionCostFactory rp = new RepeatedRootHeuristic.Factory(RelaxedPlanHeuristic.FACTORY);

		// Fog of war pruning algorithm
		ProgressionCostFactory fow_pruning_recurse = new FowardFogOfWarCostFactory(ProgressionCostFactory.TEMPORAL);
		
		/*					Name		Search Method				Cost	Heuristic	*/
		list.add(getPlanner("BFS",		Method.BEST_FIRST,			t,		reach	));
		list.add(getPlanner("EFS",		Method.EXPLANATION_FIRST,	t,		reach	));
		list.add(getPlanner("GFS",		Method.GOAL_FIRST,			t,		reach	));
		list.add(getPlanner("A* h+",	Method.BEST_FIRST,			t,		hplus	));
		list.add(getPlanner("A* hmax",	Method.BEST_FIRST,			t,		hmax	));
		list.add(getPlanner("A* rp",	Method.BEST_FIRST,			t,		rp		));
		list.add(getPlanner("EFS h+",	Method.EXPLANATION_FIRST,	t,		hplus	));
		list.add(getPlanner("EFS hmax",	Method.EXPLANATION_FIRST,	t,		hmax	));
		list.add(getPlanner("EFS rp",	Method.EXPLANATION_FIRST,	t,		rp		));
		list.add(getPlanner("GFS h+",	Method.GOAL_FIRST,			t,		hplus	));
		list.add(getPlanner("GFS hmax",	Method.GOAL_FIRST,			t,		hmax	));
		list.add(getPlanner("GFS rp",	Method.GOAL_FIRST,			t,		rp		));

		list.add(getPlanner("BFS cus",		Method.BEST_FIRST,			fow_pruning_recurse,		reach	));
		list.add(getPlanner("EFS cus",		Method.EXPLANATION_FIRST,	fow_pruning_recurse,		reach	));
		list.add(getPlanner("GFS cus",		Method.GOAL_FIRST,			fow_pruning_recurse,		reach	));
		list.add(getPlanner("A* h+ cus",	Method.BEST_FIRST,			fow_pruning_recurse,		hplus	));
		list.add(getPlanner("A* hmax cus",	Method.BEST_FIRST,			fow_pruning_recurse,		hmax	));
		list.add(getPlanner("A* rp cus",	Method.BEST_FIRST,			fow_pruning_recurse,		rp		));
		list.add(getPlanner("EFS h+ cus",	Method.EXPLANATION_FIRST,	fow_pruning_recurse,		hplus	));
		list.add(getPlanner("EFS hmax cus",	Method.EXPLANATION_FIRST,	fow_pruning_recurse,		hmax	));
		list.add(getPlanner("EFS rp cus",	Method.EXPLANATION_FIRST,	fow_pruning_recurse,		rp		));
		list.add(getPlanner("GFS h+ cus",	Method.GOAL_FIRST,			fow_pruning_recurse,		hplus	));
		list.add(getPlanner("GFS hmax cus",	Method.GOAL_FIRST,			fow_pruning_recurse,		hmax	));
		list.add(getPlanner("GFS rp cus",	Method.GOAL_FIRST,			fow_pruning_recurse,		rp		));

		return list;
	}
	
	/**
	 * Configures a planner with a given list of settings.
	 * 
	 * @param name the planner's unique name to identify it in the results
	 * @param method the {@link Method search method} the planner will use
	 * @param cost the cost function the planner will use
	 * @param heuristic the heuristic function the planner will use
	 * @return a planner configured with these settings
	 */
	private static final ProgressionPlanner getPlanner(
		String name,
		Method method,
		ProgressionCostFactory cost,
		ProgressionCostFactory heuristic
	) {
		ProgressionPlanner planner = new ProgressionPlanner(name);
		planner.setMethod(method);
		planner.setCost(cost);
		planner.setHeuristic(heuristic);
		planner.setSearchLimit(SEARCH_LIMIT);
		planner.setSpaceLimit(SPACE_LIMIT);
		planner.setTimeLimit(TIME_LIMIT);
		return planner;
	}
	
	/**
	 * Runs every planner on every benchmark problem and outputs the results.
	 * 
	 * @param args not used
	 * @throws Exception if an exception occurs while the tests are running
	 */
	public static void main(String[] args) throws Exception {
		Report report = Worker.get(status -> run(status), 1, TimeUnit.MINUTES);
		System.out.println("\n\n" + report);
		try(TextReportPrinter printer = new TextReportPrinter(new File("results.txt"))) {
			printer.print(report);
		}
		try(HTMLReportPrinter printer = new HTMLReportPrinter(new File("results.html"))) {
			printer.print(report);
		}
		try(CSVReportPrinter printer = new CSVReportPrinter(new File("results/"))) {
			printer.print(report);
		}
	}
	
	/**
	 * Runs every planner on every benchmark problem and returns a {@link Report
	 * report} of the results.
	 * 
	 * @param status a status object to update while tests are running
	 * @return a report of the results
	 * @throws Exception if an exception occurs while the tests are running
	 */
	private static Report run(Status status) throws Exception {
		System.out.println("Sabre Benchmark tests started on " + ZonedDateTime.now());
		Report report = new Report();
		Printer printer = new DefaultPrinter();
		// Read and compile problems.
		List<Benchmark> problems = getProblems();
		for(Benchmark problem : problems) {
			problem.load(status);
			report.addProblem(problem, status);
			System.out.println("\nProblem \"" + problem.name + "\" before compilation:\n\n" + printer.toString(problem.getProblem()));
		}
		// Print the details of each planner.
		List<ProgressionPlanner> planners = getPlanners();
		for(ProgressionPlanner planner : planners) {
			report.addPlanner(planner);
			System.out.println("\nPlanner " + printer.toString(planner));
		}
		// Verify that each planner can solve each problem.
		for(Benchmark problem : problems) {
			for(ProgressionPlanner planner : planners) {
				Solution<CompiledAction> solution = problem.getSolution(planner, status);
				if(solution == null)
					System.out.println("\nWarning: Problem \"" + problem.name + "\" does not have an assoicated solution to verify.");
				else {
					ProgressionCostFactory heuristic = planner.getHeuristic();
					planner.setHeuristic(new VerificationHeuristic.Factory(heuristic, solution));
					ProgressionSearch search = problem.getSearch(planner, 1, status);
					Result<CompiledAction> result = search.get(status);
					if(result.getSuccess())
						System.out.println("\nPlanner \"" + planner.name + "\" verified this solution to problem \"" + problem.name + "\":\n" + result.solution);
					else
						System.out.println("\nWarning: Planner \"" + planner.name + "\" was not able to verify the solution to problem \"" + problem.name + "\": " + result.message);
					planner.setHeuristic(heuristic);
				}
			}
		}
		// Run each planner on each problem.
		TestSuite suite = new TestSuite(problems, planners, report);
		report.setStart();
		suite.run(status);
		report.setEnd();

		Field f = suite.getClass().getDeclaredField("tests");
		f.setAccessible(true);
		TestSuite.Test[] tests = (TestSuite.Test[]) f.get(suite);

		for(TestSuite.Test t: tests) {
			Field field = t.getClass().getDeclaredField("result");
			field.setAccessible(true);
			@SuppressWarnings("unchecked")
			Result<CompiledAction> result = (Result<CompiledAction>)field.get(t);
			if(result != null) {
				if(result.solution != null) {
					appendTextToTimestampedFile(t.problem.name + "_" + t.planner.name, "\n\n****** Start:"+ t.problem.name + " , run: " + t.run + " , planner: " + t.planner.name + " ******\n\n" + result.solution.toString() + "\n***********************************");
				}
			}
		}

		System.out.println("Sabre Benchmark tests ended on " + ZonedDateTime.now());
		return report;
	}

	public static void appendTextToTimestampedFile(String type, String text) {
		String directoryPath = "./results/yielded_solutions/" + Main.fileName;
		File directory = new File(directoryPath);

		if (!directory.exists()) {
			if (directory.mkdirs()) {
				System.out.println("Directory created successfully: " + directoryPath);
			} else {
				System.err.println("Failed to create directory: " + directoryPath);
			}
		} else {
			System.out.println("Directory already exists: " + directoryPath);
		}

		// Append text to file
		String filePath = directoryPath + "/" + type + "_" + Main.fileName + "_sol.txt";


		try (FileWriter writer = new FileWriter(filePath.replaceAll("\\*", "star"), true)) {
			writer.write(text);
			System.out.println("Text appended to: " + Main.fileName);
		} catch (IOException e) {
			System.err.println("Failed to write to file: " + e.getMessage());
		}
	}
}