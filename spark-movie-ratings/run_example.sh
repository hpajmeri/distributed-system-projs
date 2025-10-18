#!/bin/zsh
set -e

projroot=$(cd "$(dirname "$0")" && pwd)
JAR=$(sbt -no-colors -batch "show package" 2>&1 | awk -F" " '/\[info\] / && /package/ {print $NF}' | tail -n1)

if [ -z "$JAR" ]; then
  echo "Packaging with sbt..."
  sbt package
  JAR=$(ls target/scala-*/spark-movie-ratings_*.jar | tail -n1)
fi

EXAMPLES=$projroot/examples
SPARK_SUBMIT=${SPARK_SUBMIT:-spark-submit}
MASTER=${MASTER:-local[2]}

if [ "$1" = "Task1" ] || [ "$1" = "all" ]; then
  echo "Running Task1"
  $SPARK_SUBMIT --class Task1 --master $MASTER $JAR $EXAMPLES/smalldata.txt $EXAMPLES/out_task1
  echo "Expected:" && cat $EXAMPLES/sample_output/Task1_sample.txt
  echo "Actual:" && (hdfs dfs -cat $EXAMPLES/out_task1/part-* 2>/dev/null || cat $EXAMPLES/out_task1/part-*) || true
fi

if [ "$1" = "Task2" ] || [ "$1" = "all" ]; then
  echo "Running Task2"
  $SPARK_SUBMIT --class Task2 --master $MASTER $JAR $EXAMPLES/smalldata.txt $EXAMPLES/out_task2
  echo "Expected:" && cat $EXAMPLES/sample_output/Task2_sample.txt
  echo "Actual:" && (hdfs dfs -cat $EXAMPLES/out_task2/part-* 2>/dev/null || cat $EXAMPLES/out_task2/part-*) || true
fi

if [ "$1" = "Task3" ] || [ "$1" = "all" ]; then
  echo "Running Task3"
  $SPARK_SUBMIT --class Task3 --master $MASTER $JAR $EXAMPLES/smalldata.txt $EXAMPLES/out_task3
  echo "Expected:" && cat $EXAMPLES/sample_output/Task3_sample.txt
  echo "Actual:" && (hdfs dfs -cat $EXAMPLES/out_task3/part-* 2>/dev/null || cat $EXAMPLES/out_task3/part-*) || true
fi

if [ "$1" = "Task4" ] || [ "$1" = "all" ]; then
  echo "Running Task4"
  $SPARK_SUBMIT --class Task4 --master $MASTER $JAR $EXAMPLES/smalldata.txt $EXAMPLES/out_task4
  echo "Expected:" && cat $EXAMPLES/sample_output/Task4_sample.txt
  echo "Actual:" && (hdfs dfs -cat $EXAMPLES/out_task4/part-* 2>/dev/null || cat $EXAMPLES/out_task4/part-*) || true
fi

echo Done
