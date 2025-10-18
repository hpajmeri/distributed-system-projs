import org.apache.spark.{SparkConf, SparkContext}

object Task4 {
  def main(args: Array[String]) {
    val conf = new SparkConf().setAppName("Task 4")
    val sc = new SparkContext(conf)

    val inputPath = args(0)
    val outputPath = args(1)

    val moviesRDD = sc.textFile(inputPath)
      .map(_.trim)
      .filter(_.nonEmpty)
      .map { line =>
        val parts = line.split(",").map(_.trim)
        val movie = parts(0)
        val ratings = parts.drop(1)
        (movie, ratings)
      }
      .repartition(2)
      .cache()

    val moviePairs = moviesRDD.cartesian(moviesRDD)
      .filter { case ((movieA, _), (movieB, _)) => movieA < movieB }

    val similarities = moviePairs.map { case ((movieA, ratingsA), (movieB, ratingsB)) =>
      val minLen = math.min(ratingsA.length, ratingsB.length)
      var similarity = 0
      for (i <- 0 until minLen) {
        if (ratingsA(i).nonEmpty && ratingsB(i).nonEmpty && ratingsA(i) == ratingsB(i)) {
          similarity += 1
        }
      }
      s"$movieA,$movieB,$similarity"
    }

    similarities.saveAsTextFile(outputPath)
    sc.stop()
  }
}
