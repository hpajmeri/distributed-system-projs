# ZooKeeper-backed Primary/Backup KV Store

Production-quality packaging of a replicated key-value service. The project exposes a fault-tolerant key-value store over Apache Thrift and relies on ZooKeeper (via Curator) for leader election and replication topology.

## Architecture

**Core Design:**
- Nodes register as ephemeral sequential znodes under a parent path; ZooKeeper's total ordering ensures the lexicographically smallest znode becomes primary.
- The primary maintains authoritative in-memory state and replicates writes to the backup via direct RPC.
- Automatic failover: when the primary's session terminates, the next-ranked backup detects the event through watch mechanisms, assumes leadership, and bootstraps state from the previous primary's snapshot.
- All operations are linearizable: clients see a single, consistent view of the key-value space regardless of which replica they contact.

**Thrift RPC Interface:**
The `KeyValueService` exposes three core operations:
- `put(key, value)` — atomically updates state on the primary; blocks until acknowledged by the backup.
- `get(key)` — reads from the local replica (primary or backup).
- `getAllData()` — returns the entire map for state transfer during failover.

**Replication Strategy:**
- Primary forwards all mutations synchronously to the designated backup.
- Backup acknowledges receipt; primary commits the operation.
- On failover, the new primary issues `getAllData()` to recover the exact previous state.
- Clients use Curator watchers to track primary address changes and reconnect transparently.

## Key Implementation Details

- **Leader Election via Sequential Znodes:** Each replica creates `/leader/node_XXXX` (ephemeral); the smallest sequence number wins primary status.
- **Watch-Triggered Promotion:** Replicas watch the current primary's znode; deletion triggers automatic re-election logic.
- **Synchronous Replication:** Primary blocks on backup acknowledgment before returning to client, ensuring durability.
- **Java 11 Compatibility:** Carefully targets ZooKeeper 3.4.13 which has JDK version constraints; newer JDKs break due to class name conflicts (`org.apache.jute.Record` vs. `java.lang.Record`).

## Technology Stack

- Apache ZooKeeper 3.4.13 — distributed consensus and group coordination.
- Apache Curator 4.3.0 — high-level abstractions for ZooKeeper patterns.
- Apache Thrift — language-neutral RPC and code generation.
- Maven — dependency management and build orchestration.
- Java 11 — runtime target.

## Build

```bash
./build.sh  # wraps: mvn -B package -DskipTests
```

Produces: `target/zookeeper-keyvalue-store-0.1.0.jar` with all dependencies resolved and Thrift-generated sources compiled.
