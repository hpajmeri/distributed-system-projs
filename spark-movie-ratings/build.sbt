name := "spark-movie-ratings"

version := "0.1.0"

scalaVersion := "2.11.12"

libraryDependencies ++= Seq(
  "org.apache.spark" %% "spark-core" % "2.4.8" % "provided"
)

// package settings
mainClass in(Compile, run) := Some("Task1")
