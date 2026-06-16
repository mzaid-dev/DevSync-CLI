<div align="center">

<br/>

```
██████╗ ███████╗██╗   ██╗███████╗██╗   ██╗███╗  ██╗ ██████╗
██╔══██╗██╔════╝██║   ██║██╔════╝╚██╗ ██╔╝████╗ ██║██╔════╝
██║  ██║█████╗  ██║   ██║███████╗ ╚████╔╝ ██╔██╗██║██║
██║  ██║██╔══╝  ╚██╗ ██╔╝╚════██║  ╚██╔╝  ██║╚████║██║
██████╔╝███████╗ ╚████╔╝ ███████║   ██║   ██║ ╚███║╚██████╗
╚═════╝ ╚══════╝  ╚═══╝  ╚══════╝   ╚═╝   ╚═╝  ╚══╝ ╚═════╝
```

**The Proof-of-Work Developer Network**

[![Java](https://img.shields.io/badge/Java-17+-orange?style=flat-square&logo=openjdk&logoColor=white)](https://openjdk.org/)
[![CLI](https://img.shields.io/badge/Interface-CLI-222?style=flat-square&logo=gnometerminal&logoColor=white)]()
[![DSA](https://img.shields.io/badge/DSA_Structures-15-6C63FF?style=flat-square)]()
[![No Libraries](https://img.shields.io/badge/Dependencies-Zero-brightgreen?style=flat-square)]()

<br/>

*A graph-based developer network simulator built entirely in Java.*  
*Every command fires a hand-implemented data structure. No databases. No lists. Just algorithms.*

<br/>

> **University of Central Punjab** — Data Structures & Algorithms, Semester 4  
> **Muhammad Zaid** · L1F24BSSE0233

</div>

---

## What is DevSync?

DevSync is a CLI where your **visibility is earned by shipping code**, not by filling in a profile.

- Register with your tech stack → **HashMap + Trie**
- Create projects, log progress, deploy → **DLL + Stack + DAG + Topological Sort**
- Deployment earns **Ship Score** → tracked live by **Max Heap**
- Connect via Sync Requests → **Queue + Priority Queue**
- The network is a **Weighted Graph** — BFS, DFS, Dijkstra, and Union-Find run on it
- Full-text log search via **KMP Algorithm**
- Profile caching via **LRU Cache** (DLL + HashMap)

---

## Data Structures & Algorithms — 15 Implementations

| # | Structure / Algorithm | Where Used | Complexity |
|:---:|---|---|:---:|
| 1 | **HashMap** | Developer & project registry | O(1) |
| 2 | **Trie** | Tech stack prefix search | O(m) |
| 3 | **LRU Cache** (DLL + HashMap) | Profile cache with eviction | O(1) |
| 4 | **Weighted Graph** (Adjacency List) | Developer network | O(V+E) |
| 5 | **BFS** | 1st & 2nd degree connection discovery | O(V+E) |
| 6 | **DFS** | Path tracing between developers | O(V+E) |
| 7 | **Dijkstra's Algorithm** | Strongest collaboration path | O((V+E) log V) |
| 8 | **Union-Find** (Path Compression + Union by Rank) | Circle detection | O(α(n)) |
| 9 | **Doubly Linked List** | Bidirectional project log timeline | O(1) |
| 10 | **Stack** | Per-developer log undo system | O(1) |
| 11 | **DAG** (Directed Acyclic Graph) | Project dependency modeling | O(V+E) |
| 12 | **Topological Sort** (Kahn's Algorithm) | Deployment order validation | O(V+E) |
| 13 | **Max Heap** | Real-time Ship Score leaderboard | O(log n) |
| 14 | **KMP Algorithm** | Full-text search across project logs | O(n+m) |
| 15 | **Queue + Priority Queue** | Standard & VIP sync request inboxes | O(1) / O(log n) |

---

## Project Structure

```
DevSync-CLI/
├── src/
│   ├── Main.java                     # Entry point — starts CLI loop
│   ├── cli/
│   │   └── CLIRouter.java            # Command parser & dispatcher
│   ├── models/
│   │   ├── Developer.java
│   │   ├── Project.java
│   │   └── SyncRequest.java
│   ├── registry/                     # Module 1 — HashMap · Trie · LRU Cache
│   │   ├── DeveloperRegistry.java
│   │   ├── Trie.java
│   │   └── LRUCache.java
│   ├── network/                      # Module 2 — Graph · BFS · DFS · Dijkstra · Union-Find
│   │   ├── DeveloperNetwork.java
│   │   └── UnionFind.java
│   ├── project/                      # Module 3 — DLL · Stack · DAG · Topo Sort
│   │   ├── ProjectEngine.java
│   │   ├── ProjectLog.java
│   │   └── LogNode.java
│   ├── leaderboard/                  # Module 4 — Max Heap
│   │   └── Leaderboard.java
│   ├── search/                       # Module 5 — KMP Algorithm
│   │   └── SearchEngine.java
│   └── sync/                         # Module 6 — Queue · Priority Queue
│       └── SyncSystem.java
└── out/                              # Compiled .class files
```

---

## Getting Started

**Requires:** Java 17+

```bash
# 1. Compile
mkdir -p out
javac -sourcepath src -d out $(find src -name "*.java")

# 2. Run
java -cp out Main
```

---

## Commands

### Registry
```
register <name> <tech1> [tech2 ...]     Register a developer
view <devId>                            View profile (LRU cached)
search <prefix>                         Prefix search on tech stacks  →  Trie O(m)
search-logs "<phrase>"                  Full-text log search  →  KMP O(n+m)
```

### Network
```
network discover <devId>                1st & 2nd degree connections  →  BFS
network path <id1> <id2>                Connection path between devs  →  DFS
network fastest <id1> <id2>             Strongest collaboration path  →  Dijkstra
network circle-check <id1> <id2>        Same collaboration circle?  →  Union-Find
```

### Project
```
project create <devId> <name> [deps]    Create project with dependencies  →  DAG
project log <projectId> "<message>"     Post a log entry  →  DLL append
project log undo <devId>                Undo last log entry  →  Stack pop
project timeline <projectId>            View log  oldest → newest  →  DLL forward
project timeline <projectId> --reverse  View log  newest → oldest  →  DLL backward
project deploy <projectId>              Deploy — validates all deps  →  Topo Sort
```

### Leaderboard
```
leaderboard top <n>                     Top N developers by Ship Score  →  Max Heap
leaderboard full                        Full ranked list  →  Heap Sort
```

### Sync Requests
```
sync send <fromId> <toId> "<goal>"      Send a collaboration request
sync inbox <devId>                      View inbox — VIP Priority Queue shown first
sync accept <requestId>                 Accept → graph edge created + bonus score
sync reject <requestId>                 Reject → removed from queue
```

---

## Demo

```
devsync> register Alice java spring flutter
  ✔  Developer registered: Alice  [ID=1]

devsync> register Bob python django react
  ✔  Developer registered: Bob  [ID=2]

devsync> search fl
  Results for prefix "fl":
  → [1] Alice  |  [java, spring, flutter]  |  Score: 0

devsync> view 1
  [Cache MISS — fetched from registry]
  ID: 1  |  Name: Alice  |  Tech: [java, spring, flutter]  |  Score: 0

devsync> view 1
  [Cache HIT — O(1)]
  ID: 1  |  Name: Alice  |  Tech: [java, spring, flutter]  |  Score: 0

devsync> project create 1 MyApp
  ✔  Project "MyApp" created  [ID=1]

devsync> project log 1 "Added authentication module"
  ✔  Log posted to MyApp

devsync> project deploy 1
  ✔  MyApp deployed successfully!
  ➕ +25 Ship Score → Alice  [Total: 25]

devsync> sync send 2 1 "Build a fintech app together"
  ✔  Sync Request sent: Bob → Alice  [Request ID=1]

devsync> sync accept 1
  ✔  Bob ↔ Alice are now connected.  (+10 Ship Score each)

devsync> network circle-check 1 2
  ✔  Alice and Bob are in the SAME collaboration circle.

devsync> network fastest 1 2
  Dijkstra result:  Alice ──[0.04]──► Bob
```

---

## Architecture

```
                    ┌──────────────────┐
                    │    CLI ROUTER    │
                    └────────┬─────────┘
           ┌─────────────────┼─────────────────┐
           ▼                 ▼                 ▼
      ┌──────────┐     ┌──────────┐     ┌────────────┐
      │ REGISTRY │     │ PROJECT  │     │LEADERBOARD │
      │  1,2,3   │     │  9,10,   │     │    13      │
      └────┬─────┘     │  11,12   │     └────────────┘
           │           └──────────┘
      ┌────▼─────┐     ┌──────────┐     ┌────────────┐
      │  SEARCH  │     │ NETWORK  │◄────┤    SYNC    │
      │    14    │     │ 4,5,6,7,8│     │   15       │
      └──────────┘     └──────────┘     └────────────┘
```

- **Zero circular dependencies** — Registry, Project, Network, Leaderboard are fully isolated
- **Search** delegates prefix queries to Registry (Trie)
- **Sync** calls Network (add edge) and Leaderboard (award score) on accept

---

## Viva One-Liner

> *"DevSync is a graph-based developer network simulator where every feature is powered by a deliberately chosen data structure — not a default list, not a database. The system cannot function without its algorithms."*

---

<div align="center">

University of Central Punjab · Data Structures & Algorithms · Semester 4  
*Built in Java. Custom implementations where required — Java standard library used where permitted.*

</div>
# DevSync-CLI
