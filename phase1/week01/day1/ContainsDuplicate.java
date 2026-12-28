import java.util.*;

/*
 * Day 1 - Problem 2: Contains Duplicate (LeetCode #217, Easy, 15 min)
 *
 * Given an int array nums, return true if any value appears at least twice.
 * Return false if every value is different.
 *
 * Example: [1, 2, 3, 1] -> true
 *          [1, 2, 3, 4] -> false
 *
 * BEFORE CODING, fill these in:
 *   1. Clarifying question(s): if there is any no appearing twice we have to flag the array as it contains duplicate
 *   2. Brute force: O(n^2) checking every no against every no
 *      Better approach, and why it works: better is sorting then checking which reduce the time complexity to O(nlogn + n) and best approach is to use hashset which reduces time complexity to O(n) by using extra O(n) space
 *   3. Time complexity: O(n)
 *      Space complexity: O(n)
 *      Steps when n = 10,000 (brute force vs better): 100000000 -> brute , 10000 -> best
 *
 * Start time: 17:02 (Mon, Dec 28)
 * End time: 17:07
 *
 * Filled in by Claude after the review:
 *   Tests: 7/7 PASS
 *   Time taken: 5 min (17:02 to 17:07)
 *   Status (Solved / Hint / Solution): Hint. Code, approach and complexity were all yours, but
 *     step 1 restates the problem instead of asking a question.
 */
public class ContainsDuplicate {

    public static boolean containsDuplicate(int[] nums) {
        // Replace this line with your code
        int n = nums.length;
        Set<Integer> set = new HashSet<>();
        for(int i=0; i<n; i++){
            if(set.contains(nums[i])) return true;
            set.add(nums[i]);
        }
        return false;
        // throw new UnsupportedOperationException("not written yet");
    }

    // ---------- Tests: don't change below this line ----------
    static int passed = 0, total = 0;

    public static void main(String[] args) {
        check("duplicate far apart", new int[]{1, 2, 3, 1}, true);
        check("all different", new int[]{1, 2, 3, 4}, false);
        check("many duplicates", new int[]{1, 1, 1, 3, 3, 4, 3, 2, 4, 2}, true);
        check("single element", new int[]{7}, false);
        check("empty array", new int[]{}, false);
        check("negative numbers", new int[]{-5, 5, -5}, true);
        check("large values", new int[]{1000000000, 3, 1000000000}, true);
        System.out.println("\nResult: " + passed + "/" + total + " passed"
                + (passed == total ? "  -> ALL TESTS PASSED" : "  -> SOME TESTS FAILED"));
    }

    static void check(String name, int[] nums, boolean expected) {
        total++;
        String got;
        boolean ok = false;
        try {
            boolean actual = containsDuplicate(nums);
            ok = actual == expected;
            got = String.valueOf(actual);
        } catch (RuntimeException e) {
            got = e.toString();
        }
        if (ok) passed++;
        System.out.println((ok ? "PASS  " : "FAIL  ") + name + ": nums=" + Arrays.toString(nums)
                + " expected=" + expected + " got=" + got);
    }
}
