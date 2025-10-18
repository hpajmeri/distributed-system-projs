# Distributed Bcrypt Service

A scalable cryptographic service that distributes password hashing across frontend and backend nodes to eliminate single-machine CPU bottlenecks and enable horizontal scaling.

## Architecture

**Frontend-Backend Model:**
- Frontend (FE) node exposes a Thrift service interface for bcrypt operations.
- FE accepts incoming requests and distributes them across multiple Backend (BE) nodes.
- Each BE node performs independent bcrypt computations in parallel.
- FE aggregates results and returns responses to clients.

**Request Flow:**
1. Client submits hash request (plaintext + cost factor) to FE.
2. FE selects an available BE node and forwards the request.
3. BE computes bcrypt(plaintext, costFactor) using jBCrypt library.
4. BE returns hashed password to FE.
5. FE returns result to client.

**Concurrency Model:**
- FE maintains thread pools for handling concurrent client connections and forwarding requests to BEs.
- BE threads pool requests to maximize throughput across multiple hashing operations.
- Adaptive load balancing: FE monitors BE availability and routes around slow/failed nodes.

## Key Implementation Details

- **CPU-Bounded Work Distribution:** By distributing hashing across multiple processes and machines, avoids single-node CPU saturation.
- **Cost-Factor Tuning:** Supports variable bcrypt iterations (cost factors) for security vs. performance trade-offs; higher costs increase brute-force resistance but reduce throughput.
- **Thrift Protocol:** Language-agnostic RPC definition ensures clients written in any language can interact with the service.
- **Stateless Design:** Each BE node is independently stateless; new BE nodes can join without coordination, enabling dynamic scaling.

## Technology Stack

- Apache Thrift — RPC framework and code generation
- jBCrypt 0.4 — password hashing implementation
- Java 11+ — runtime
- Concurrent thread pools for I/O and compute

## Build

```bash
./build.sh build
```

Produces: compiled `.class` files in `bin/` directory, ready for execution.
