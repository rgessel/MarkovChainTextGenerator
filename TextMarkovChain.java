package comprehensive;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map.Entry;
import java.util.Random;

/**
 * Represents a Markov chain of Strings.
 * 
 * @author Nathan Pruetting and Ryan Gessel
 * @version 04-12-25
 */
public class TextMarkovChain {

	/**
	 * Private class that represents a Word with a String and a map of its
	 * succeeding words.
	 */
	private class Word {
		public String text;
		public HashMap<Word, Integer> adjMap;

		/**
		 * Constructor that creates a Word with given text and an empty map.
		 */
		public Word(String text) {
			this.text = text;
			this.adjMap = new HashMap<Word, Integer>();
		}

		/**
		 * Generates a hash code based on the text.
		 */
		@Override
		public int hashCode() {
			return text.hashCode();
		}

		/**
		 * Determines if this Word is equivalent to another Word by checking the text
		 * length and the contents of text.
		 */
		@Override
		public boolean equals(Object other) {
			if (!(other instanceof Word)) {
				return false;
			}

			Word word = (Word) other;
			return text.equals(word.text);
		}
	}

	private ArrayList<String> strings;
	private HashMap<String, Word> markovChain;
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
	public TextMarkovChain(ArrayList<String> strings, String seed, int k, String type) {
		this.strings = strings;
		this.markovChain = new HashMap<String, Word>();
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
			Word w1;

			// Checks if Word is already in chain, otherwise creates a new Word
			if (markovChain.get(str) != null) {
				w1 = markovChain.get(str);
			} else {
				w1 = new Word(str);
			}

			Word w2 = new Word(strings.get(i + 1));

			// Checks for collisions
			Integer prevValue = w1.adjMap.put(w2, 1);
			if (prevValue != null) {
				w1.adjMap.put(w2, prevValue + 1);
			}

			markovChain.put(str, w1);
		}

		// If the last String doesn't already exist in words, add it to the Markov chain
		if (markovChain.get(strings.get(strings.size() - 1)) == null) {
			markovChain.put(strings.get(strings.size() - 1), new Word(strings.get(strings.size() - 1)));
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
			str = probable();
			break;
		case "deterministic":
			str = deterministic();
			break;
		case "random":
			str = random();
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
	@SuppressWarnings("unchecked")
	private String probable() {
		StringBuilder str = new StringBuilder();
		Object[] arr = adjMapToArray(markovChain.get(seed));

		// If k is too large, uses array length instead
		if (k > arr.length) {
			k = arr.length;
		}

		for (int i = 0; i < k; i++) {
			Entry<Word, Integer> e = (Entry<Word, Integer>) arr[i];
			str.append(e.getKey().text + " ");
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
	@SuppressWarnings("unchecked")
	private String deterministic() {
		StringBuilder str = new StringBuilder();
		Word word = markovChain.get(seed);
		Object[] arr = adjMapToArray(word);

		// If the seed Word has no successor words
		if (arr.length == 0) {
			for (int i = 0; i < k; i++) {
				str.append(word.text + " ");
			}
			
			return str.toString();
		}

		for (int i = 0; i < k; i++) {
			arr = adjMapToArray(word);
			str.append(word.text + " ");
			
			// If current Word has no successor words
			if (arr.length == 0) {
				word = markovChain.get(seed);
				continue;
			}
			
			Word nextWord = ((Entry<Word, Integer>) arr[0]).getKey();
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
	private String random() {
		Random rng = new Random();
		StringBuilder str = new StringBuilder();
		Word word = markovChain.get(seed);

		for (int i = 0; i < k; i++) {
			str.append(word.text + " ");
			Object[] arr = adjMapToWeightedArray(word);

			// If current Word has no successor Words
			if (arr.length == 0) {
				word = markovChain.get(seed);
				continue;
			}

			// Chooses random Word from the array with higher frequency Words occurring more
			// often
			Word nextWord = ((Word) arr[rng.nextInt(0, arr.length)]);
			word = markovChain.get(nextWord.text);
		}

		return str.toString();
	}
	
	/**
	 * Private helper that converts the Word's adjacency map into a sorted array in
	 * descending order from most probable to least. Ties for probability are broken
	 * lexicographically.
	 * 
	 * @param word - Word whose adjacency map is being converted into a sorted array
	 * @return the sorted array representing the Word's adjacency map
	 */
	@SuppressWarnings("unchecked")
	private Object[] adjMapToArray(Word word) {
		Object[] arr = word.adjMap.entrySet().toArray();

		Arrays.sort(arr, (o1, o2) -> {
			Entry<Word, Integer> e1 = (Entry<Word, Integer>) o1;
			Entry<Word, Integer> e2 = (Entry<Word, Integer>) o2;

			Integer val1 = e1.getValue();
			Integer val2 = e2.getValue();

			if (val1.equals(val2)) {
				return e1.getKey().text.compareTo(e2.getKey().text);
			}

			return val2 - val1;
		});

		return arr;
	}

	/**
	 * Private helper that converts the Word's adjacency map into an array with the
	 * frequency of each Word in the adjacency map being the amount of times it
	 * occurs in the array.
	 * 
	 * @param word - Word whose adjacency map is being converted into an array
	 * @return the weighted array representing the Word's adjacency map
	 */
	@SuppressWarnings("unchecked")
	private Object[] adjMapToWeightedArray(Word word) {
		Object[] arr = word.adjMap.entrySet().toArray();
		ArrayList<Word> list = new ArrayList<Word>();

		for (int i = 0; i < arr.length; i++) {
			int value = ((Entry<Word, Integer>) arr[i]).getValue();
			Word key = ((Entry<Word, Integer>) arr[i]).getKey();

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