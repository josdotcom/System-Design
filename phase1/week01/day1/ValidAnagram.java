import java.util.*;

/*
 * Day 1 - Problem 3: Valid Anagram (LeetCode #242, Easy, 15 min)
 *
 * Given two strings s and t, return true if t is an anagram of s, and false otherwise.
 * An anagram uses exactly the same letters, the same number of times, in any order.
 *
 * Example: s = "anagram", t = "nagaram" -> true
 *          s = "rat",     t = "car"     -> false
 *
 * BEFORE CODING, fill these in:
 *   1. Clarifying question(s): nothing to clarify everything is clear
 *   2. Brute force: O(n^2) checking every char of string s to all char of t and if found removing both the char from their respective strings
 *      Better approach, and why it works: use maps for both and then compare both maps space -> O(n) time -> O(n)
 *   3. Time complexity: O(2n) -> for 2 traversal
 *      Space complexity: O(2n) -> for 2 maps - we can remove constant while calculating complexity
 *      Steps when n = 10,000 (brute force vs better): 100000000 -> brute , 10000 -> better
 *
 * Start time: 17:08 (Mon, Dec 28)
 * End time: 17:19
 *
 * Filled in by Claude after the review:
 *   Tests: 8/8 PASS
 *   Time taken: 11 min (17:08 to 17:19)
 *   Status (Solved / Hint / Solution): Hint. Step 1 said "nothing to clarify" (the key question
 *     is which characters can appear). Looking up Map.equals was a Java API lookup, not the approach.
 */
public class ValidAnagram {

    public static boolean isAnagram(String s, String t) {
        // Replace this line with your code
        int sl = s.length();
        int tl = t.length();
        Map<Character, Integer> sm = new HashMap<>();
        Map<Character, Integer> tm = new HashMap<>();

        if(sl != tl) return false;


        for (int i=0; i<sl; i++) {
            sm.put(s.charAt(i), sm.getOrDefault(s.charAt(i), 0) + 1);
            tm.put(t.charAt(i), tm.getOrDefault(t.charAt(i), 0) + 1);
        }

        return sm.equals(tm); // I didnt remembered this func i have googled it forgetton equals method tried compare again and agian sorry for search
        // throw new UnsupportedOperationException("not written yet");
    }

    // ---------- Tests: don't change below this line ----------
    static int passed = 0, total = 0;

    public static void main(String[] args) {
        check("basic anagram", "anagram", "nagaram", true);
        check("different letters", "rat", "car", false);
        check("different lengths", "a", "ab", false);
        check("same letters, different counts", "aacc", "ccac", false);
        check("repeated letters", "aabbcc", "abcabc", true);
        check("single letter", "a", "a", true);
        check("both empty", "", "", true);
        check("same string", "listen", "listen", true);
        System.out.println("\nResult: " + passed + "/" + total + " passed"
                + (passed == total ? "  -> ALL TESTS PASSED" : "  -> SOME TESTS FAILED"));
    }

    static void check(String name, String s, String t, boolean expected) {
        total++;
        String got;
        boolean ok = false;
        try {
            boolean actual = isAnagram(s, t);
            ok = actual == expected;
            got = String.valueOf(actual);
        } catch (RuntimeException e) {
            got = e.toString();
        }
        if (ok) passed++;
        System.out.println((ok ? "PASS  " : "FAIL  ") + name + ": s=\"" + s + "\" t=\"" + t + "\""
                + " expected=" + expected + " got=" + got);
    }
}

/*
 * ---------- Clean version (added by Claude after the review) ----------
 * Your logic was right (count each letter, compare the counts). What changed, and why:
 *   - Length check first, before creating anything: unequal lengths can never be anagrams.
 *   - One int[26] instead of two HashMaps: s adds 1, t subtracts 1, and all zeros means anagram.
 *     No boxing or hashing, and the space is 26 slots, so O(1) and not O(n).
 *     This assumes lowercase a-z only, which is what the clarifying question would have told you.
 *   - Clear names (count) instead of sl / tl / sm / tm.
 *   If any Unicode character can appear, keep a HashMap, but just one, with +1 for s and -1 for t.
 *
 *   public static boolean isAnagram(String s, String t) {
 *       if (s.length() != t.length()) return false;
 *       int[] count = new int[26];                 // count[0] = 'a', ..., count[25] = 'z'
 *       for (int i = 0; i < s.length(); i++) {
 *           count[s.charAt(i) - 'a']++;            // a letter from s adds one
 *           count[t.charAt(i) - 'a']--;            // the same letter from t takes one away
 *       }
 *       for (int c : count) {
 *           if (c != 0) return false;              // some letter appears a different number of times
 *       }
 *       return true;
 *   }
 */
