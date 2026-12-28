import java.util.*;

/*
 * Day 1 - Re-solve: Two Sum (LeetCode #1, Easy, 15 min)
 *
 * Given an int array nums and an int target, return the indices of the two
 * numbers that add up to target. Exactly one solution exists.
 * You can't use the same element twice. Return the indices in any order.
 *
 * Example: nums = [2, 7, 11, 15], target = 9 -> [0, 1]
 *
 * BEFORE CODING, fill these in:
 *   1. Clarifying question(s): 
 *   2. Brute force: time  O n^2 by running two loops and checking every number with every other number
 *      Better approach, and why it works: hashing as it reduces time O(n^2) -> O(n) by trading of O(n) space which is in my case OK
 *   3. Time complexity: O(n)
 *      Space complexity: O(n)
 *      Steps when n = 10,000 (brute force vs better): 100000000 in brute 10000 in hashing
 *
 * Start time: 16:52 (Mon, Dec 28)
 * End time: 16:58
 *
 * Filled in by Claude after the review:
 *   Tests: 6/6 PASS
 *   Time taken: 6 min (16:52 to 16:58)
 *   Status (Solved / Hint / Solution): Hint. You wrote the code alone with no hints, but
 *     step 1 is blank, step 2 doesn't say what goes in the map, and steps 2-3 were written after the code.
 */
public class TwoSum {

    public static int[] twoSum(int[] nums, int target) {
        // Replace this line with your code
        int n = nums.length;
        Map<Integer,Integer> mpp = new HashMap<>();
        for(int i =0; i<n; i++){
            int compliment = mpp.getOrDefault(target - nums[i], -1);
            if(compliment != -1)
                return new int[]{i,compliment};

            mpp.put(nums[i], i);
        }

        return new int[]{-1,-1};

        // throw new UnsupportedOperationException("not written yet");
    }

    // ---------- Tests: don't change below this line ----------
    static int passed = 0, total = 0;

    public static void main(String[] args) {
        check("basic", new int[]{2, 7, 11, 15}, 9, new int[]{0, 1});
        check("same value twice", new int[]{3, 3}, 6, new int[]{0, 1});
        check("can't reuse one element", new int[]{3, 2, 4}, 6, new int[]{1, 2});
        check("negative numbers", new int[]{-1, -2, -3, -4}, -6, new int[]{1, 3});
        check("answer at the end", new int[]{1, 5, 8, 4, 6}, 10, new int[]{3, 4});
        check("zero and target 0", new int[]{0, 4, 3, 0}, 0, new int[]{0, 3});
        System.out.println("\nResult: " + passed + "/" + total + " passed"
                + (passed == total ? "  -> ALL TESTS PASSED" : "  -> SOME TESTS FAILED"));
    }

    static void check(String name, int[] nums, int target, int[] expected) {
        total++;
        String got;
        boolean ok = false;
        try {
            int[] actual = twoSum(nums, target);
            got = Arrays.toString(actual);
            if (actual != null) {
                int[] sorted = actual.clone();
                Arrays.sort(sorted); // the indices can be in either order
                ok = Arrays.equals(sorted, expected);
            }
        } catch (RuntimeException e) {
            got = e.toString();
        }
        if (ok) passed++;
        System.out.println((ok ? "PASS  " : "FAIL  ") + name + ": nums=" + Arrays.toString(nums)
                + " target=" + target + " expected=" + Arrays.toString(expected) + " got=" + got);
    }
}
