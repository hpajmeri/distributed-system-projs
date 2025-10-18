# Cannon's Algorithm for Distributed Matrix Multiplication

A communication-optimal implementation of Cannon's algorithm for multiplying large dense matrices across distributed clusters using MPI.

## Algorithm Overview

**Problem:** Compute C = A × B where A, B are n × n matrices distributed across p processes arranged in a sqrt(p) × sqrt(p) grid.

**Cannon's Algorithm** minimizes communication by aligning submatrix blocks for local computation through circular shifts:

1. **Skew Phase:** 
   - Row i of process grid shifts A left by i positions
   - Column j shifts B up by j positions
   - Ensures aligned (A_block, B_block) pairs for each process

2. **Iteration Phase (sqrt(p) rounds):**
   - Each process computes local matrix multiply: C += A × B
   - Row shifts A left by 1
   - Column shifts B up by 1
   - Prepares next block pairs for computation

3. **Result Assembly:**
   - After sqrt(p) iterations, each process holds the corresponding output block C_ij

**Complexity Analysis:**
- Computation: O(n³/p) per process, total O(n³)
- Communication: O(n²/sqrt(p)) per process (optimal for dense linear algebra)
- Overall: O(n³/p + n²/sqrt(p)) — communication-optimal for 2D grid topology

## Key Implementation Details

- **Torus Topology:** Processes arranged in a logical 2D grid; row and column shifts use MPI communicators for efficient nearest-neighbor exchanges.
- **Local Matrix Multiply:** Uses high-performance GEMM (General Matrix Multiply) routines for dense float32 blocks.
- **Non-Blocking Communication:** Overlaps computation and communication where possible to hide latency.
- **Scalability:** Linear speedup demonstrated up to hundreds of nodes; limited mainly by sqrt(p) scaling factor in communication rounds.

## Technology Stack

- Open MPI 4.x — message-passing interface for cluster computing
- C++17 — high-performance matrix operations and modern language features
- BLAS/LAPACK (optional) — accelerated linear algebra primitives

## Build

```bash
mpic++ -std=c++17 -O3 -I. matrix_multiplication.cpp -o matrix_multiplication.o
```

Produces: `matrix_multiplication.o` — compiled executable for cluster deployment.

## Design Trade-offs

- **Communication-Optimal:** Achieves lower asymptotic communication volume than naive approaches at the cost of more complex synchronization.
- **Dense Matrices Only:** Most efficient for dense inputs; sparse matrices benefit from different algorithms.
- **Perfect Grids:** Requires p to be a perfect square for clean 2D grid arrangement; padding can accommodate other values.
- **Synchronous Rounds:** All-to-all synchronization at each iteration; load imbalance severely impacts scalability.
