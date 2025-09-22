package comprehensive;

import java.io.File;
import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.Scanner;

/**
 * Driver class for TextGenerator. This class generates text based on 4 user
 * given command line inputs.
 * 
 * @author Nathan Pruetting and Ryan Gessel
 * @version 04-12-25
 */
public class TextGenerator {
	public static void main(String[] args) throws FileNotFoundException {
		String fileName = args[0];
		String seed = args[1];
		int k = Integer.parseInt(args[2]);
		String type = args[3];
	
		ArrayList<String> strings = readFile(fileName);
		TextMarkovChain markovChain = new TextMarkovChain(strings, seed, k, type);
		System.out.println(markovChain.toString());
	}

	/**
	 * Private helper that reads input from a given text file and returns an array of all the Strings
	 * with valid characters. Characters must be either a lowercase letter, a digit
	 * 0-9, an underscore, or an apostrophe. The Strings are divided by invalid
	 * punctuation.
	 * 
	 * @param fileName - path of file to read input from
	 * @return array of Strings containing all valid Strings in file
	 * @throws FileNotFoundException if file does not exist
	 */
	private static ArrayList<String> readFile(String fileName) throws FileNotFoundException {
		File file = new File(fileName);
		Scanner sc = new Scanner(file);
		ArrayList<String> strings = new ArrayList<String>();

		while (sc.hasNext()) {
			String nextString = sc.next().toLowerCase();
			int subIndex = 0;

			for (int i = 0; i < nextString.length(); i++) {
				int nextChar = (int) nextString.charAt(i);

				// Ensures that nextChar is either a lowercase letter, a digit 0-9, an
				// underscore, or an apostrophe
				if (!((nextChar > 96 && nextChar < 123) || (nextChar > 47 && nextChar < 58) || nextChar == 39
						|| nextChar == 95)) {

					// Checks that a string needs to be added to the list
					if (subIndex != i) {
						strings.add(nextString.substring(subIndex, i));
					}
					subIndex = i + 1;
				}
			}

			// Checks that a string needs to be added to the list
			if (subIndex != nextString.length()) {
				if (subIndex != 0) {
					strings.add(nextString.substring(subIndex, nextString.length()));
				} else {
					strings.add(nextString);
				}
			}
		}

		sc.close();
		return strings;
	}
}