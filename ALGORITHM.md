# Algorithm Explanation — Min-Cost Max-Flow (Successive Shortest Paths)

## 1. Problem Definition

Given a directed graph `G = (V, E)` where every edge `(u, v)` has:
- a capacity `cap(u, v)`
- a cost per unit of flow `cost(u, v)`

and two special nodes, `source` and `sink`, find a flow assignment
`flow(u, v)` for every edge such that:
- `0 ≤ flow(u, v) ≤ cap(u, v)` for every edge (capacity constraint)
- total flow leaving `source` is **maximized**
- among all flow assignments that achieve that maximum flow, the
  **total cost** `Σ flow(u, v) × cost(u, v)` is **minimized**

## 2. High-Level Strategy: Successive Shortest Paths (SSP)

The core idea is a greedy-but-provably-optimal loop:

```
while there exists a path from source to sink with spare capacity:
    find the CHEAPEST such path (lowest total cost)
    push as much flow as possible along it (limited by the path's bottleneck capacity)
    add (flow pushed × path cost) to the total cost
```

This is the **Successive Shortest Path algorithm** for min-cost flow. It is
a generalization of Ford–Fulkerson / Edmonds–Karp, except instead of
picking *any* augmenting path (or the *shortest in hop-count*), it always
picks the path that is **cheapest** at the time. A classical result in
network flow theory guarantees that if you always augment along the
cheapest available path, the final flow is not just maximal but also of
**minimum total cost**.

## 3. Why Bellman-Ford (not Dijkstra)?

Finding the "cheapest path" each round is itself a shortest-path problem,
where edge weight = `cost`. Two common choices:

| Algorithm | Handles negative costs? | Complexity per round |
|---|---|---|
| Dijkstra (+ potentials) | Yes, with extra bookkeeping | `O(E log V)` |
| **Bellman-Ford** (used here) | **Yes, directly** | `O(V·E)` |

This program uses **Bellman-Ford** because it directly tolerates negative
edge costs without any extra setup (no need for Johnson's reweighting
trick). The tradeoff is speed: Bellman-Ford is slower per round than a
Dijkstra + potentials approach, but for small/medium graphs this is a
non-issue and the implementation stays much simpler.

## 4. Step-by-Step Walkthrough

1. **Initialize** all flows to `0` and total cost to `0`.
2. **Run Bellman-Ford** from `source`:
   - Computes `dist[v]` = cheapest cost to reach node `v` from `source`,
     using only edges that still have spare capacity (`flow < capacity`).
   - Also records, for each node `v`, which edge (`parent[v]`) was used to
     reach it on the cheapest path — this lets us reconstruct the path
     later.
3. **Check if the sink is reachable** (`dist[sink] != INF`):
   - If **not reachable**, no more augmenting paths exist → max flow has
     been reached → stop.
   - If **reachable**, continue.
4. **Find the bottleneck capacity** of the path: walk backward from `sink`
   to `source` via the `parent[]` pointers, and take the minimum spare
   capacity (`capacity - flow`) among all edges on the path.
5. **Push flow**: walk the path again, increasing `flow` on every edge in
   the path by the bottleneck amount.
6. **Update totals**:
   - `totalCost += bottleneck_flow × dist[sink]` (the path's per-unit cost
     times how much flow was pushed through it)
   - `totalFlow += bottleneck_flow`
7. **Repeat** from step 2 until no augmenting path remains.

## 5. Complexity

- Each round of Bellman-Ford costs `O(V·E)`.
- In the worst case there can be `O(E)` augmenting rounds (bounded by the
  number of distinct cost levels / flow units, depending on capacities).
- Overall worst-case complexity: roughly `O(V·E²)` for this style of
  implementation — acceptable for small to medium graphs, which is the
  intended scale of this program (`MAX_NODES = 100`).

## 6. Correctness Note / Limitation

A textbook MCMF implementation builds **residual (reverse) edges** for
every forward edge, so that flow can be "undone" or rerouted backward if a
cheaper overall solution requires it later. **This implementation does not
create those reverse edges** — it only ever pushes flow forward along the
original edges. This keeps the code simpler and works correctly for graphs
where no backward correction is ever needed, but it is not a fully general
MCMF solver. Adding `Edge(v, u, capacity=0, cost=-cost)` for every input
edge, and updating both directions when pushing flow, would make it fully
correct on all graphs.
