Project notes for publishing

- Repository name: spark-movie-ratings
- Purpose: small Spark examples and assignment solutions for movie-rating analytics
- How to publish: `git init`, add remote, push to GitHub. Consider adding a short description and tags: "Scala", "Spark", "data-processing".
- Recommended additions before publishing:
  - Add GitHub Actions that runs `sbt test` and `run_example.sh` using a small docker image with Spark (or skip Spark runtime and only run compilation).
  - Add CONTRIBUTING.md and CODE_OF_CONDUCT if you plan to accept contributions.
