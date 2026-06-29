# Code Explanation — `MinCostMaxFlow.java`

This document walks through the code section by section.

---

## 1. Constants

```java
static final int MAX_NODES = 100;
static final int INF = 1000000;
```
- `MAX_NODES` — the largest node ID allowed (`0` to `99`). Also used to
  size every per-node array.
- `INF` — a large "infinity" stand-in for unreachable distances.

---

## 2. `Edge` class

```java
static class Edge {
    int u, v;
    int capacity;
    int flow;
    double cost;
}
```
Represents one directed edge `u → v`:
- `capacity` — max units of flow allowed
- `flow` — units currently flowing (starts at `0`, updated as the
  algorithm runs)
- `cost` — price per unit of flow on this edge

---

## 3. `bellmanFord(...)`

```java
static boolean bellmanFord(int source, int sink, int n, Edge[] edges, int edgeCount,
                            int[] parent, double[] dist)
```

**Purpose:** find the cheapest path from `source` to every other node,
using only edges with spare capacity.

- `dist[i] = INF` for all nodes initially, then `dist[source] = 0`.
- Runs `n - 1` relaxation rounds. In each round, every edge `(u, v)` is
  checked:
  ```java
  if (e.flow < e.capacity && dist[e.u] + e.cost < dist[e.v]) {
      dist[e.v] = dist[e.u] + e.cost;
      parent[e.v] = j;   // remember which edge index reached v cheapest
  }
  ```
  This only relaxes through edges that **still have spare capacity**
  (`flow < capacity`) — fully-used edges are skipped, just like in
  residual-graph based max-flow algorithms.
- Returns `true` if the sink ended up reachable (`dist[sink] != INF`),
  `false` otherwise — this is the loop's stopping condition.

`parent[v]` doesn't store the previous **node**, it stores the previous
**edge index** in the `edges[]` array — so `edges[parent[v]].u` is the
node you came from, which is how the path gets reconstructed later.

---

## 4. `minCostMaxFlow(...)`

```java
static double minCostMaxFlow(int source, int sink, int n, Edge[] edges, int edgeCount, int[] totalFlowOut)
```

This is the main driving loop (the Successive Shortest Paths algorithm).

> **Note on the Java conversion:** the original C++ version returned both
> `totalCost` and `totalFlow` via reference parameters (`double&`,
> `int&`), which Java doesn't support for primitives. Here, `totalCost` is
> returned directly, and `totalFlow` is written into `totalFlowOut[0]` — a
> single-element array used purely as an output parameter.

```java
while (bellmanFord(source, sink, n, edges, edgeCount, parent, dist)) {
```
Keep going as long as there's still a path with spare capacity from
source to sink.

```java
int flow = INF;
for (int v = sink; v != source; v = edges[parent[v]].u) {
    flow = Math.min(flow, edges[parent[v]].capacity - edges[parent[v]].flow);
}
```
Walks backward from `sink` to `source` along the `parent[]` chain,
finding the **bottleneck** — the smallest amount of spare capacity among
all edges on the path. That's the most flow this path can carry in one
pass.

```java
for (int v = sink; v != source; v = edges[parent[v]].u) {
    edges[parent[v]].flow += flow;
}
```
Walks the same path again, actually adding `flow` units to every edge
along it.

```java
totalCost += flow * dist[sink];
totalFlow += flow;
```
`dist[sink]` is the **per-unit cost** of this path (computed by
Bellman-Ford). Multiplying by how much flow was pushed gives the cost
contributed by this round.

---

## 5. `main(...)`

Handles all I/O:

1. Asks how many edges (`n`), then reads `u`, `v`, `capacity`, `cost` for
   each one into the `edges[]` array, initializing `flow = 0`.
2. Reads `source` and `sink`, validates they're within `[0, MAX_NODES-1]`.
3. Calls `minCostMaxFlow(...)`, passing `MAX_NODES` as the node count `n`
   (not the number of *edges* entered — this matches the original
   program's behavior, even though it means Bellman-Ford always runs its
   full `MAX_NODES - 1` rounds regardless of the actual graph size).
4. Prints the resulting minimum cost and maximum flow.

---

## 6. Java-specific notes vs. the original C++

| Aspect | C++ | Java |
|---|---|---|
| Output parameters | `double&`, `int&` | return value + `int[1]` array |
| Input | `cin >>` | `Scanner` |
| Fixed-size arrays | `Edge edges[MAX_NODES]` (uninitialized structs) | `Edge[MAX_NODES]`, each slot explicitly `new Edge()`'d as it's filled |
| Struct vs. class | `struct Edge` | `static class Edge` (nested static class) |

Everything else — variable names, control flow, and the core algorithm —
is a direct, line-for-line translation.
