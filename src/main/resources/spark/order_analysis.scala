import org.apache.spark.sql.SaveMode
import org.apache.spark.sql.functions._

val csvPath = "file:///usr/local/src/orders.csv"
val jdbcUrl = "jdbc:mysql://192.168.214.128:3306/bigdata_demo?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai"
val connectionProperties = new java.util.Properties()
connectionProperties.put("user", "root")
connectionProperties.put("password", "123")
connectionProperties.put("driver", "com.mysql.cj.jdbc.Driver")
connectionProperties.put("characterEncoding", "UTF-8")

val raw = spark.read.option("header", "true").option("inferSchema", "true").csv(csvPath)

//数据清洗
val clean = raw.filter(col("pay_status") === "已支付").filter(col("order_amount") > 0).filter(col("order_no").isNotNull && col("order_date").isNotNull).dropDuplicates("order_no").select(col("order_no"), col("customer_name"), col("product_category"), col("product_name"), col("order_amount"), to_date(col("order_date")).as("order_date"), col("province"))
//按商品分类统计销售额
val categoryStats = clean.groupBy(col("product_category").as("stat_name")).agg(round(sum("order_amount"), 2).as("stat_value")).withColumn("stat_type", lit("category_amount")).withColumn("stat_date", lit(null).cast("date")).select("stat_type", "stat_name", "stat_value", "stat_date")
//按省份统计销售额
val provinceStats = clean.groupBy(col("province").as("stat_name")).agg(round(sum("order_amount"), 2).as("stat_value")).withColumn("stat_type", lit("province_amount")).withColumn("stat_date", lit(null).cast("date")).select("stat_type", "stat_name", "stat_value", "stat_date")
//按日期统计每日销售额
val dailyStats = clean.groupBy(col("order_date").as("stat_date")).agg(round(sum("order_amount"), 2).as("stat_value")).withColumn("stat_type", lit("daily_amount")).withColumn("stat_name", date_format(col("stat_date"), "yyyy-MM-dd")).select("stat_type", "stat_name", "stat_value", "stat_date")

//合并三类统计结果
val allStats = categoryStats.unionByName(provinceStats).unionByName(dailyStats)

//写入MySql
clean.write.mode(SaveMode.Append).jdbc(jdbcUrl, "order_data", connectionProperties)

allStats.write.mode(SaveMode.Append).jdbc(jdbcUrl, "order_stats", connectionProperties)

println("Spark 订单清洗与统计完成")
