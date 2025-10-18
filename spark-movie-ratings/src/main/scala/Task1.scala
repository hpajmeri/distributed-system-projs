import org.apache.spark.{SparkContext, SparkConf}

object Task1 {
  def main(args: Array[String]) {
    val conf = new SparkConf().setAppName("Task 1")
    val sc = new SparkContext(conf)

    val numPartitions = if (args.length > 2) args(2).toInt else sc.defaultParallelism
    val textFile = sc.textFile(args(0), numPartitions)

    val output = textFile.map { line =>
      val parts = line.split(",", -1)
      val movie = parts(0)
      var maxRating = Int.MinValue
      val ratings = new Array[Int](parts.length - 1)
      var i = 1
      while (i < parts.length) {
        if (parts(i).nonEmpty) {
          val rating = parts(i).trim.toInt
          ratings(i - 1) = rating
          if (rating > maxRating) maxRating = rating
        } else {
          ratings(i - 1) = Int.MinValue
        }
        i += 1
      }
      val userIndices = new StringBuilder
      var first = true
      i = 0
      while (i < ratings.length) {
        if (ratings(i) == maxRating) {
          if (!first) userIndices.append(",")
          userIndices.append(i + 1)
          first = false
        }
        i += 1
      }
      movie + "," + userIndices.toString
    }

    output.saveAsTextFile(args(1))
    sc.stop()
  }
}
