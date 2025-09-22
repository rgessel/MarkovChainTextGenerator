package comprehensive;

import java.util.ArrayList;

import timing.ArrayListGenerator;
import timing.TimingExperiment;

public class IncreasingLengthSmallDistinctTimingExperiment extends TimingExperiment{
	private static String problemSizeDescription = "Distinct Words";
	private static int problemSizeMin = 10000;
	private static int problemSizeCount = 20;
	private static int problemSizeStep = 10000;
	private static int experimentIterationCount = 200;
	
	private ArrayList<String> list;
	private int problemSize;
	 
	
	public IncreasingLengthSmallDistinctTimingExperiment() {
		super(problemSizeDescription, problemSizeMin, problemSizeCount, problemSizeStep, experimentIterationCount);
	}

	public static void main(String[] args) {
		IncreasingLengthSmallDistinctTimingExperiment timingExperiment = new IncreasingLengthSmallDistinctTimingExperiment();
		timingExperiment.printResults();
	}

	@Override
	protected void setupExperiment(int problemSize) {
		this.problemSize = problemSize;
		list = ArrayListGenerator.generateStringArrayListFewDistinct(problemSize);
	}

	@Override
	protected void runComputation() {
		TextMarkovChain mc = new TextMarkovChain(list, "1", problemSize, "deterministic");
		mc.toString();
	}
}
