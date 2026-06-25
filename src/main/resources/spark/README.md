# Spark 虚拟机运行说明

## 1. 准备环境

虚拟机中准备：

- JDK 8 或 JDK 11
- Scala，版本与 Spark 匹配
- Spark
- MySQL
- MySQL JDBC 驱动，例如 `mysql-connector-j-8.x.x.jar`

## 2. 准备数据和数据库

1. 在 MySQL 中执行 `src/main/resources/sql/init.sql` 建库建表。
2. 运行 `src/main/resources/scripts/generate_orders.py` 生成 10000 条订单 CSV：

```bash
python3 generate_orders.py
```

3. 把生成的 `orders.csv` 上传到虚拟机：

```bash
mkdir -p /opt/bigdata-demo
cp orders.csv /opt/bigdata-demo/orders.csv
```

如果要重新跑 Spark，先在 MySQL 执行 `src/main/resources/sql/clear.sql`，避免重复追加：

```sql
TRUNCATE TABLE order_data;
TRUNCATE TABLE order_stats;
```

## 3. 修改脚本配置

打开 `order_analysis.scala`，根据虚拟机实际情况修改：

- `csvPath`
- `jdbcUrl`
- `mysqlUser`
- `mysqlPassword`

如果 Spring Boot 在 Windows 上连接虚拟机 MySQL，`application.yaml` 里的 MySQL 地址也要改成虚拟机 IP。

## 4. 执行 Spark

```bash
spark-shell --jars /opt/bigdata-demo/mysql-connector-j-8.x.x.jar -i /opt/bigdata-demo/order_analysis.scala
```

脚本中数据库保存方式与课堂示例保持一致：

```scala
df.write.mode(SaveMode.Append).jdbc(jdbcUrl, "表名", connectionProperties)
```

这里使用 `Append`，是为了保留 MySQL 建表 SQL 中的 `id` 自增字段。若使用 `Overwrite`，Spark 可能会重建表结构，导致 Spring Boot 查询时缺少 `id` 字段。重新运行前用 `clear.sql` 清表即可。

执行后检查 MySQL：

```sql
select count(*) from order_data;
select stat_type, count(*) from order_stats group by stat_type;
```

## 5. Kafka 说明

本项目是离线 CSV 批处理流程，所以不引入 Kafka。Kafka 更适合实时订单场景：订单系统把数据发送到 Kafka，Spark Streaming 再消费 Kafka 数据并实时写入 MySQL。
