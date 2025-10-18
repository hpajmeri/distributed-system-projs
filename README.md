# Distributed Systems Projects

A collection of **four advanced distributed systems projects** exploring fundamental challenges in building scalable, fault-tolerant systems: distributed consensus, cryptographic service scaling, big-data processing, and high-performance matrix multiplication across clusters.

---

## Project Overview

### 1. Zookeeper-KeyValue-Store — Distributed Coordination & Fault Tolerance
**Problem:** Build a fault-tolerant key-value storage system using distributed consensus.

**Technologies:**
- Apache ZooKeeper 3.4.13 — distributed coordination and leader election
- Apache Curator 4.3.0 — higher-level abstractions over ZooKeeper
- Apache Thrift — language-neutral RPC framework
- Java 11

**Architecture:**
The system uses ZooKeeper's ephemeral sequential znodes for primary-backup leader election. A primary node accepts read/write operations and replicates state to backup replicas. On primary failure, ZooKeeper triggers automatic failover to the next backup in the election queue. Clients connect to any available node; backups redirect writes to the primary.

**Key Concepts:**
- **Leader Election:** Replicas create ephemeral sequential znodes at `/leader/node_*`. The node with the smallest suffix becomes primary.
- **Watch Mechanism:** Replicas watch for the primary's deletion (session termination or crash) and compete to assume leadership.
- **State Replication:** Primary propagates updates via direct connections or broadcasting.

**Implementation Highlights:**
- **Leader Election via Ephemeral Znodes:** Replicas compete for leadership by creating sequential nodes at `/leader/node_*`, with ZooKeeper atomically assigning the smallest suffix as primary.
- **Automatic Failover:** Watch mechanisms detect primary failure immediately; backups re-elect without manual intervention.
- **Linearizable Consistency:** All operations respect strict ordering; reads always reflect the latest committed state.
- **Thrift RPC Layer:** Language-agnostic service definition enables polyglot clients while maintaining protocol compatibility.

---

### 2. Distributed-Bcrypt-Service — Scalable Cryptographic Operations
**Problem:** Scale password hashing across distributed frontend/backend nodes to avoid bottlenecks.

**Technologies:**
- Apache Thrift — service RPC and code generation
- jBCrypt 0.4 — password hashing algorithm
- Java (11+)
- Multithreading for concurrent request handling

**Architecture:**
A **Frontend (FE) Node** exposes a Thrift service interface for bcrypt operations. It distributes incoming hashing requests across multiple **Backend (BE) Nodes** for parallel computation, then aggregates results. This design alleviates CPU contention on a single machine and allows horizontal scaling.

**Key Concepts:**
- **Bcrypt Workload:** jBCrypt with configurable cost factors (log rounds) for adaptive difficulty.
- **Load Balancing:** FE assigns requests to available BE nodes (round-robin or least-loaded).
- **Thread Pools:** Both FE and BE use thread pools to handle concurrent requests.

**Implementation Highlights:**
- **CPU-Bounded Work Distribution:** FE node intelligently routes bcrypt requests to available BE nodes, eliminating single-machine CPU bottlenecks.
- **Adaptive Concurrency:** Thread pools on both FE and BE scale with system load, enabling high-throughput password verification under concurrent requests.
- **Service Abstraction via Thrift:** Protocol definition ensures compatibility across language boundaries while maintaining clear RPC boundaries.
- **Cost-Factor Tuning:** Support for variable bcrypt iterations allows security/performance trade-offs (e.g., adaptive difficulty for brute-force resistance).

---

### 3. Spark-Movie-Ratings — Big Data Analytics with Apache Spark
**Problem:** Analyze large datasets of movie ratings using distributed computing to uncover patterns and aggregations.

**Technologies:**
- Apache Spark 2.4+ — distributed data processing framework
- Scala — functional programming language for Spark jobs
- sbt — Scala build tool

**Tasks:**
1. **Task1.scala** — Data ingestion and schema validation
2. **Task2.scala** — Aggregations: average ratings per movie, genre, or user
3. **Task3.scala** — Joins and complex queries (e.g., top-rated movies by genre)
4. **Task4.scala** — Time-series analysis or window functions on temporal data

**Architecture:**
Each task implements an independent Spark application that:
- Reads CSV or Parquet input from `examples/smalldata.txt`
- Applies transformations using DataFrames/RDDs
- Writes results to output directories or logs

**Implementation Highlights:**
- **Distributed Query Execution:** DataFrames automatically partition across worker nodes; joins trigger shuffle operations optimized for network topology.
- **Lazy Evaluation:** Transformations build execution DAGs; only terminal actions trigger actual computation, enabling aggressive optimization.
- **Multi-Task Analysis Pipeline:** Four independent analytics tasks demonstrate progressive complexity: basic aggregation → complex joins → temporal analysis.
- **Schema Inference & Validation:** Automatically detects data types; enforces constraints early to catch corrupted records.

---

### 4. Cannon-MPI — Distributed Matrix Multiplication
**Problem:** Implement Cannon's algorithm for efficient distributed matrix multiplication across a cluster using MPI.

**Technologies:**
- Open MPI 4.x — message-passing interface for cluster computing
- C++17 — high-performance matrix operations
- numpy (Python) — ground-truth generation and validation

**Algorithm:**
**Cannon's algorithm** partitions two $n \times n$ matrices into $p^2$ blocks (for a $\sqrt{p} \times \sqrt{p}$ process grid). Each process:
1. **Performs skew:** Circularly shifts rows and columns to align submatrices for initial local multiplication.
2. **Iterates $\sqrt{p}$ times:** Each iteration computes a partial result (local multiply-accumulate) and communicates with neighbors.
3. **Aggregates results:** After all iterations, processes hold the corresponding output block.

**Complexity:** $O(n^3 / p^{3/2})$ computation time with optimal asymptotic communication complexity (minimizing total volume and latency).

**Implementation Highlights:**
- **Communication-Optimal Algorithm:** $O(n^3/p^{1.5})$ computation with minimal data movement—each process sends/receives $O(n^2/\sqrt{p})$ data over the course of execution.
- **Skew-Based Alignment:** Pre-multiplication circular shifts ensure aligned block pairs for each computation phase without redundant communication rounds.
- **Ring Topology Communication:** Row and column shifts use MPI's communicator abstraction for efficient nearest-neighbor exchanges on distributed clusters.
- **Scalability Analysis:** Demonstrates how algorithmic design critically outperforms naive $O(n^3/p)$ approaches on large-scale HPC systems (e.g., 256-node clusters).

---

## System Design & Trade-offs

| Project | Consistency Model | Fault Tolerance | Scalability | Use Case |
|---------|-------------------|-----------------|-------------|----------|
| **ZooKeeper KV-Store** | Strong (linearizable) | Quorum-based leader election | Limited by ZooKeeper cluster | Critical metadata & configuration |
| **Distributed Bcrypt** | Eventual | Retries on BE failure | Linear with # of BE nodes | High-throughput password hashing |
| **Spark Movie Ratings** | Batch semantics | Checkpointing & recomputation | Scales to 1000s of nodes | Analytics & ad-hoc queries |
| **Cannon MPI** | Synchronous | None (HPC context) | Optimal O(n³/p^{1.5}) | Dense matrix operations |

---

## Learning Outcomes

1. **Distributed Coordination:** Master distributed coordination frameworks for consensus, leader election, and fault tolerance.
2. **Service Scaling:** Design and implement distributed services with load balancing and horizontal scaling.
3. **Big Data Processing:** Leverage distributed computing frameworks for analytics on large datasets.
4. **High-Performance Computing:** Implement and optimize communication-optimal algorithms for cluster computing.

---

## References

- Apache ZooKeeper: https://zookeeper.apache.org/
- Apache Thrift: https://thrift.apache.org/
- Apache Spark: https://spark.apache.org/
- Open MPI: https://www.open-mpi.org/
- Cannon's Algorithm: Cannon, L. E. (1969). "A cellular computer to implement the Kalman filter algorithm."

---

**Last Updated:** October 2025
