// DSA template (Java 21). Practice on LeetCode in "class Solution" form, but keep this
// for contests / OA platforms (HackerRank, CodeSignal) that read from stdin.
// Run it without compiling first:  java templates/dsa_template.java
import java.io.*;
import java.util.*;

class Main {
    // ---------- handy snippets (memorize the shape, not the text) ----------
    // sort ints:              Arrays.sort(a);                       // int[]: ascending only, no comparator
    // sort desc:              list.sort(Comparator.reverseOrder()); // needs Integer, not int
    // custom sort:            Arrays.sort(pairs, (x, y) -> Integer.compare(x[1], y[1]));   // int[][]; never x[1] - y[1]
    // min-heap / max-heap:    new PriorityQueue<Integer>()  /  new PriorityQueue<Integer>(Collections.reverseOrder())
    // stack / queue:          Deque<Integer> st = new ArrayDeque<>();  push, pop, peek  /  offer, poll, peek
    // count in a map:         cnt.merge(x, 1, Integer::sum);        // read with getOrDefault(x, 0)
    // ordered map floor:      Integer k = treeMap.floorKey(x);      // null if there's none
    // prefix sums:            long[] pre = new long[n + 1]; pre[i + 1] = pre[i] + a[i];   // sum[l..r] = pre[r+1] - pre[l]
    // build a string:         StringBuilder sb; sb.append(c); sb.toString();   // never s += c in a loop
    // overflow guard:         long for sums/products, (long) a * b; mid = lo + (hi - lo) / 2;

    static void solve(FastReader in, PrintWriter out) throws IOException {
        int n = in.nextInt();
        int[] a = new int[n];
        for (int i = 0; i < n; i++) a[i] = in.nextInt();
        // ... replace this example with your solution
        long sum = 0;
        for (int x : a) sum += x;
        out.println(sum);
    }

    public static void main(String[] args) throws IOException {
        FastReader in = new FastReader();
        PrintWriter out = new PrintWriter(new BufferedWriter(new OutputStreamWriter(System.out)));
        int t = 1;
        // t = in.nextInt();
        while (t-- > 0) solve(in, out);
        out.flush();                       // without this, nothing is printed
    }

    // Scanner is too slow for 10^5+ numbers. This reads whole lines and splits them.
    static class FastReader {
        private final BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
        private StringTokenizer st = new StringTokenizer("");

        String next() throws IOException {
            while (!st.hasMoreTokens()) st = new StringTokenizer(br.readLine());
            return st.nextToken();
        }
        int nextInt() throws IOException { return Integer.parseInt(next()); }
        long nextLong() throws IOException { return Long.parseLong(next()); }
    }
}
