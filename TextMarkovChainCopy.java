package comprehensive;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Random;

/**
 * Represents a Markov chain of Strings.
 * 
 * @author Nathan Pruetting and Ryan Gessel
 * @version 04-12-25
 */
public class TextMarkovChainCopy {

	private ArrayList<String> strings;
	private HashMap<String, WordCopy> markovChain;
	private String seed;
	private int k;
	private String type;

	/**
	 * Constructor that creates a Markov chain of Strings.
	 * 
	 * @param strings - list of Strings to generate Markov chain
	 * @param seed    - seed Word to generate text from
	 * @param k       - number of Strings used to generate text for deterministic
	 *                and random types that is greater than 0
	 * @param type    - probable, deterministic, or random generation of text
	 */
	public TextMarkovChainCopy(ArrayList<String> strings, String seed, int k, String type) {
		this.strings = strings;
		this.markovChain = new HashMap<String, WordCopy>();
		this.seed = seed;
		this.k = k;
		this.type = type;
	}

	/**
	 * Generates a Markov chain by counting the frequency of each successor for
	 * every String in strings.
	 */
	private void generateMarkovChain() {
		for (int i = 0; i < strings.size() - 1; i++) {
			String str = strings.get(i);
			WordCopy w1 = markovChain.get(str);

			// Checks if Word is already in chain, otherwise creates a new Word
			if (w1 == null) {
				w1 = new WordCopy(str);
			}
			
			if (str.equals("and") && strings.get(i + 1).equals("the")) {
				int x = 0;
			}
			
			WordCopy w2 = new WordCopy(strings.get(i + 1));
			boolean y = w1.adjMap.containsKey(w2);
			Object z = w1.adjMap.get(w2);
			int a = w2.compareTo(new WordCopy("the"));
			Integer collCount = w1.adjMap.put(w2, 0);
			
			// Checks for collision, increments collisions accordingly
			if (collCount != null) {
				w1.adjMap.remove(w2);
				w2.collisions = collCount + 1;
				w1.adjMap.put(w2, collCount + 1);
			} 

			markovChain.put(str, w1);
		}

		// If the last String doesn't already exist in words, add it to the Markov chain
		if (markovChain.get(strings.get(strings.size() - 1)) == null) {
			markovChain.put(strings.get(strings.size() - 1), new WordCopy(strings.get(strings.size() - 1)));
		}
	}

	/**
	 * Method that returns a String representation of text using the Markov chain
	 * based on the seed, k value, and type.
	 * 
	 * @return String representation of text using the Markov chain
	 */
	public String toString() {
		generateMarkovChain();
		String str = "";

		switch (type) {
		case "probable":
			str = probable(markovChain.get(seed), k);
			break;
		case "deterministic":
			str = deterministic(markovChain.get(seed), k);
			break;
		case "random":
			str = random(markovChain.get(seed), k);
			break;
		}

		return str;
	}

	/**
	 * Private helper that outputs the k most probable Words that could come after
	 * the seed Word, in descending order from most probable to least where ties for
	 * probability are broken lexicographically. If there are fewer than k possible
	 * next words for the seed, then only the amount of words in the map will be
	 * printed.
	 * 
	 * @param seed - Word whose map is returned in descending order
	 * @param k    - number of probable words to return
	 * @return String of probable words after the seed in descending order,
	 *         separated by spaces
	 */
	private String probable(WordCopy seed, int k) {
		StringBuilder str = new StringBuilder();
		Object[] arr = seed.adjMap.keySet().toArray();

		// If k is too large, uses array length instead
		if (k > arr.length) {
			k = arr.length;
		}

		for (int i = 0; i < k; i++) {
			WordCopy e = (WordCopy) arr[i];
			str.append(e.text + " ");
		}

		return str.toString();
	}

	/**
	 * Private helper that always selects the succeeding Word with the greatest
	 * frequency. Ties for probability are broken lexicographically. If there is no
	 * possible succeeding Word for the current Word while k still has iterations,
	 * the next Word is the seed.
	 * 
	 * @param seed - first Word used to determine the following k words
	 * @param k    - number of Words to generate
	 * @return String of deterministic Words after the seed, separated by spaces
	 */
	private String deterministic(WordCopy seed, int k) {
		StringBuilder str = new StringBuilder();
		WordCopy word = seed;
		Object[] arr = word.adjMap.keySet().toArray();

		// If the seed Word has no successor words
		if (arr.length == 0) {
			for (int i = 0; i < k; i++) {
				str.append(word.text + " ");
			}
			
			return str.toString();
		}

		for (int i = 0; i < k; i++) {
			arr = word.adjMap.keySet().toArray();
			str.append(word.text + " ");
			
			// If current Word has no successor words
			if (arr.length == 0) {
				word = seed;
				arr = word.adjMap.keySet().toArray();
				continue;
			}
			
			WordCopy nextWord = (WordCopy) arr[0];
			word = markovChain.get(nextWord.text);
		}

		return str.toString();
	}

	/**
	 * Private helper that selects the succeeding Word based on the weighted
	 * probabilities of Words in the current Word's map. If there is no possible
	 * succeeding Word for the current Word while k still has iterations, the next
	 * Word is the seed.
	 * 
	 * @param seed - first Word used to determine the following k words
	 * @param k    - number of Words to generate
	 * @return String of random Words after the seed, separated by spaces
	 */
	private String random(WordCopy seed, int k) {
		Random rng = new Random();
		StringBuilder str = new StringBuilder();
		WordCopy word = seed;
		Object[] arr;

		for (int i = 0; i < k; i++) {
			str.append(word.text + " ");
			arr = adjMapToWeightedArray(word);

			// If current Word has no successor Words
			if (arr.length == 0) {
				word = seed;
				continue;
			}

			// Chooses random Word from the array with higher frequency Words occurring more
			// often
			WordCopy nextWord = ((WordCopy) arr[rng.nextInt(0, arr.length)]);
			word = markovChain.get(nextWord.text);
		}

		return str.toString();
	}

	/**
	 * Private helper that converts the Word's adjacency map into an array with the
	 * frequency of each Word in the adjacency map being the amount of times it
	 * occurs in the array.
	 * 
	 * @param word - Word whose adjacency map is being converted into an array
	 * @return the weighted array representing the Word's adjacency map
	 */
	private Object[] adjMapToWeightedArray(WordCopy word) {
		Object[] arr = word.adjMap.keySet().toArray();
		ArrayList<WordCopy> list = new ArrayList<WordCopy>();

		for (int i = 0; i < arr.length; i++) {
			int value = ((WordCopy) arr[i]).collisions;
			WordCopy key = ((WordCopy) arr[i]);

			// Puts the key in the list the the number of times it occurs in the adjacency
			// map so that more frequent keys are more
			// likely to be selected from list
			for (int j = 0; j < value; j++) {
				list.add(key);
			}
		}

		return list.toArray();
	}
}