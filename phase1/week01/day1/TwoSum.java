import java.util.*;

/*
 * Day 1 - Problem 1: Two Sum (LeetCode #1, Easy, 15 min)
 *
 * Return the indices of the two numbers that add up to target.
 * Exactly one solution exists. You can't use the same element twice.
 * The array can be in any order and can contain duplicates.
 *
 * BEFORE CODING, complete this:
 *   At each number x, I look up target - x in the map.
 *   If it's there, I return index of x.
 *
 * Time complexity: O(N)
 * Space complexity: O(N)
 *
 * Status (Solved / Hint / Solution): Hint (re-solve from scratch on Dec 26)
 * Time taken: ~6 min (09:26 to 09:32)
 * Tests: 4/4 PASS
 */
public class TwoSum {

    public static int[] twoSum(int[] nums, int target) {
        int n = nums.length;

        Map<Integer,Integer> map = new HashMap<>();

        for(int i=0; i<n; i++){
            if(map.get(target - nums[i]) != null) return new int[]{i,map.get(target - nums[i])};
            map.put(nums[i],i);
        }

        return new int[0];
    }

    // ---------- Tests: don't change below this line ----------
    public static void main(String[] args) {
        check(new int[]{2, 7, 11, 15}, 9, new int[]{0, 1});
        check(new int[]{3, 3}, 6, new int[]{0, 1});
        check(new int[]{3, 2, 4}, 6, new int[]{1, 2});
        check(new int[]{-1, -2, -3, -4}, -6, new int[]{1, 3});
    }

    static void check(int[] nums, int target, int[] expected) {
        int[] actual = twoSum(nums, target);
        int[] sorted = actual == null ? null : actual.clone();
        if (sorted != null) Arrays.sort(sorted); // the indices can be in either order
        String result = Arrays.equals(sorted, expected) ? "PASS" : "FAIL";
        System.out.println(result + "  nums=" + Arrays.toString(nums) + " target=" + target
                + " expected=" + Arrays.toString(expected) + " got=" + Arrays.toString(actual));
    }
}
