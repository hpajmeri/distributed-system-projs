import org.apache.spark.{SparkContext, SparkConf}

object Task2 {
  def main(args: Array[String]) {
    val conf = new SparkConf().setAppName("Task 2")
    val sc = new SparkContext(conf)

    val textFile = sc.textFile(args(0))

    val ratingCounts = textFile.map(line => {
      val parts = line.split(",")
      parts.drop(1).count(_.trim.nonEmpty)
    })

    val totalRatings = ratingCounts.reduce(_ + _)

    sc.parallelize(Seq(totalRatings)).saveAsTextFile(args(1))
    sc.stop()
  }
}
