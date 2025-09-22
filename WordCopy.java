package comprehensive;

import java.util.TreeMap;

/**
 * 
 */
public class WordCopy implements Comparable<WordCopy> {
	public String text;
	public int collisions;
	public TreeMap<WordCopy, Integer> adjMap;

	/**
	 * Constructor that creates a Word with given text and an empty map.
	 */
	public WordCopy(String text) {
		this.text = text;
		this.collisions = 0;
		this.adjMap = new TreeMap<WordCopy, Integer>();
	}
	
	/**
	 * Constructor that creates a Word with given text, collisions, and an empty map.
	 */
	public WordCopy(String text, int collisions) {
		this.text = text;
		this.collisions = collisions;
		this.adjMap = new TreeMap<WordCopy, Integer>();
	}

	/**
	 * Generates a hash code based on the weighted value of each character from the
	 * text of the Word.
	 */
	@Override
	public int hashCode() {
		int hashVal = 0;

		for (int i = 0; i < text.length(); i++) {
			hashVal = (hashVal * 128 + text.charAt(i));
		}

		return hashVal;
	}

	/**
	 * Determines if this Word is equivalent to another Word by checking the text
	 * length and the contents of text.
	 */
	@Override
	public boolean equals(Object other) {
		if (!(other instanceof WordCopy)) {
			return false;
		}

		WordCopy otherWord = (WordCopy) other;
		return text.compareTo(otherWord.text) == 0;
	}

	@Override
	public int compareTo(WordCopy o) {
		// Check if text is the same, otherwise compare via collisions
		if (text.compareTo(o.text) == 0) {
			return 0;
		}
		
		// This doesn't work!

		return o.collisions - collisions;
	}
}