# Min-Cost Max-Flow Solver 

A Java implementation of the **Min-Cost Max-Flow (MCMF)** problem using the
**Successive Shortest Paths (SSP)** algorithm, with **Bellman-Ford** as the
shortest-path subroutine (so negative edge costs are supported).

The program reads a directed graph (edges with capacity and cost) from the
console, then computes the maximum flow from a chosen source to a chosen
sink, along with the minimum total cost required to achieve that flow.

---

## 📌 Project Description

Given a flow network where every edge has:
- a **capacity** (maximum units of flow it can carry), and
- a **cost** (price per unit of flow sent through it),

the goal is to push the **maximum possible flow** from a `source` node to a
`sink` node while **minimizing the total cost** of that flow.

This is a classic combinatorial optimization problem used in:
- Network routing and bandwidth allocation
- Transportation and logistics planning
- Assignment problems (matching workers to jobs at minimum cost)
- Supply chain and distribution optimization

This implementation builds the graph interactively from console input and
prints the resulting **maximum flow value** and its **minimum cost**.

---

## ⚙️ Algorithm Used

**Successive Shortest Paths (SSP) algorithm**, repeatedly:
1. Find the cheapest (shortest-cost) path from `source` to `sink` in the
   current residual graph using **Bellman-Ford**.
2. Push as much flow as possible along that path (bottleneck capacity).
3. Add `flow × path_cost` to the running total cost.
4. Repeat until no more augmenting path exists (Bellman-Ford fails to reach
   the sink).

Bellman-Ford is used instead of Dijkstra because it correctly handles
**negative edge costs**, at the cost of higher time complexity
(`O(V·E)` per iteration instead of `O(E log V)`).

See [`ALGORITHM.md`](ALGORITHM.md) for the full breakdown.

---

## 🗂️ Repository Structure

| File | Purpose |
|---|---|
| `MinCostMaxFlow.java` | Main source code (the program) |
| `README.md` | This file — project overview, usage, build/run steps |
| `ALGORITHM.md` | Detailed explanation of the algorithm and its complexity |
| `CODE_EXPLANATION.md` | Section-by-section walkthrough of the code |
| `sample_input.txt` | Example input you can feed to the program |
| `sample_output.txt` | Expected output for `sample_input.txt` |
| `.gitignore` | Ignores compiled `.class` files and IDE folders |

---

## 🛠️ Requirements

- Java JDK 8 or higher (tested with OpenJDK 21)

---

## ▶️ How to Build and Run

```bash
# Compile
javac MinCostMaxFlow.java

# Run
java MinCostMaxFlow
```

You can also pipe a prepared input file directly into the program:

```bash
java MinCostMaxFlow < sample_input.txt
```

---

## 📥 Usage

The program asks for:
1. **Number of edges**
2. For each edge: `u` (start node), `v` (end node), `capacity`, `cost`
3. **Source** and **sink** node IDs (must be between `0` and `99`)

Node IDs and edges are entered as a **directed edge list** — edge `u → v`
means flow can only travel from `u` to `v` (not the reverse), up to
`capacity` units, at `cost` per unit.

---

## 🧪 Example: Input & Output

**Input** (`sample_input.txt`):
```
5
0 1 2 1
0 2 1 2
1 2 1 1
1 3 1 3
2 3 2 1
0 3
```
This describes a network with 5 directed edges:
- `0 → 1` (capacity 2, cost 1)
- `0 → 2` (capacity 1, cost 2)
- `1 → 2` (capacity 1, cost 1)
- `1 → 3` (capacity 1, cost 3)
- `2 → 3` (capacity 2, cost 1)

with source `0` and sink `3`.

**Output:**
```
The minimum cost of the maximum flow is: 10.0
The maximum flow is: 3
```

**Explanation:** the source can emit at most `2 + 1 = 3` units, and the sink
can absorb at most `1 + 2 = 3` units, so max flow = `3`. To push all 3 units,
every edge ends up fully saturated, giving a total cost of
`(2×1) + (1×2) + (1×1) + (1×3) + (2×1) = 10`.

More details in [`CODE_EXPLANATION.md`](CODE_EXPLANATION.md).

---

## ⚠️ Known Limitation

This implementation does **not** create reverse residual edges when pushing
flow. This means it cannot "undo" or reroute flow backward through an edge
once it's been sent — a real limitation compared to a textbook MCMF
implementation. It works correctly on graphs (like the example above) where
no backward rerouting is needed to reach the optimal solution, but is not
guaranteed to find the true minimum cost on every graph.

---

👨‍💻 Author
SU Gowtham

GitHub: [@sugowtham]https://github.com/gowthamsu0309
