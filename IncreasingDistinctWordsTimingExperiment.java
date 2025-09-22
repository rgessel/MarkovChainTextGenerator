package comprehensive;


import java.util.ArrayList;
import timing.ArrayListGenerator;
import timing.TimingExperiment;

public class IncreasingDistinctWordsTimingExperiment extends TimingExperiment {
	private static String problemSizeDescription = "Distinct Words";
	private static int problemSizeMin = 10000;
	private static int problemSizeCount = 20;
	private static int problemSizeStep = 10000;
	private static int experimentIterationCount = 500;
	
	private ArrayList<String> list;
	 
	
	public IncreasingDistinctWordsTimingExperiment() {
		super(problemSizeDescription, problemSizeMin, problemSizeCount, problemSizeStep, experimentIterationCount);
	}

	public static void main(String[] args) {
		IncreasingDistinctWordsTimingExperiment timingExperiment = new IncreasingDistinctWordsTimingExperiment();
		timingExperiment.printResults();
	}

	@Override
	protected void setupExperiment(int problemSize) {
		list = ArrayListGenerator.generateAscendingStringArrayList(problemSize);
		list.addFirst("1");
		
		for (int i = 0; i < 200000 - problemSize; i++) {
			list.add("-1");
		}
	}

	@Override
	protected void runComputation() {
		TextMarkovChain mc = new TextMarkovChain(list, "1", 200000, "deterministic");
		mc.toString();
	}
}
