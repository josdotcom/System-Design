// DSA template (C++17). Practice on LeetCode in "class Solution" form, but keep this
// for contests / OA platforms (HackerRank, CodeSignal) that read from stdin.
#include <bits/stdc++.h>
using namespace std;

using ll  = long long;
using pii = pair<int,int>;
using vi  = vector<int>;
#define all(x) (x).begin(), (x).end()

// ---------- handy snippets (memorize the shape, not the text) ----------
// sort desc:              sort(all(v), greater<int>());
// custom sort:            sort(all(v), [](const auto& a, const auto& b){ return a.second < b.second; });
// min-heap:               priority_queue<int, vector<int>, greater<int>> pq;
// hash map w/ default 0:  unordered_map<int,int> cnt; cnt[x]++;
// ordered map floor:      auto it = m.upper_bound(x); if (it != m.begin()) --it;
// prefix sums:            vector<ll> pre(n+1); for (i) pre[i+1] = pre[i] + a[i];   // sum[l..r] = pre[r+1]-pre[l]
// lower_bound (first >=): int i = lower_bound(all(v), x) - v.begin();
// overflow guard:         use long long for sums/products; mid = lo + (hi - lo) / 2;

void solve() {
    int n; cin >> n;
    vi a(n);
    for (auto& x : a) cin >> x;
    // ...
}

int main() {
    ios::sync_with_stdio(false);
    cin.tie(nullptr);
    int t = 1;
    // cin >> t;
    while (t--) solve();
    return 0;
}
