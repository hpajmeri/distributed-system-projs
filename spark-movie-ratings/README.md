# Spark Movie Ratings Analytics

A suite of distributed analytics tasks on movie rating datasets, showcasing Apache Spark's DataFrame API, transformations, aggregations, and multi-stage data processing pipelines.

## Overview

Four progressive analytics tasks demonstrate core Spark capabilities:

**Task 1 — Data Ingestion & Validation**
- Load rating records from CSV input
- Infer schema and validate data types
- Filter out malformed records
- Output cleaned dataset ready for analysis

**Task 2 — Aggregation & Grouping**
- Compute aggregate statistics: average rating per movie, per genre, per user
- Use DataFrame groupBy and agg operations
- Demonstrate window functions for ranking top-rated items

**Task 3 — Complex Joins & Filtering**
- Join multiple tables (movies, ratings, genres)
- Apply multi-condition filters
- Identify patterns (e.g., highest-rated movies by genre)
- Sort and limit results for top-N queries

**Task 4 — Time-Series & Advanced Analytics**
- Temporal aggregations on rating records
- Windowed computations (e.g., weekly/monthly trends)
- Advanced SQL operations (HAVING clauses, nested subqueries)

## Key Implementation Details

- **Lazy Evaluation:** Transformations build execution DAGs; only terminal actions trigger computation, enabling Spark to optimize the full pipeline.
- **Distributed Query Execution:** DataFrames automatically partition across worker nodes; joins trigger shuffle operations optimized for network topology.
- **Schema Inference:** Spark automatically infers column types from data; enforces constraints early to catch corrupted records.
- **Functional Composition:** Tasks combine map, filter, groupBy, join, and window operations to express complex analytics with concise Scala code.

## Technology Stack

- Apache Spark 2.4+ — distributed data processing framework
- Scala — functional programming with JVM interop
- sbt — build tool for Scala projects

## Build

```bash
sbt package
```

Produces: compiled JAR in `target/scala-2.11/spark-movie-ratings_2.11-1.0.jar`.
