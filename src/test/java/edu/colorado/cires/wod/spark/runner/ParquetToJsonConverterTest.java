package edu.colorado.cires.wod.spark.runner;


import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import org.apache.commons.io.FileUtils;
import org.apache.sedona.spark.SedonaContext;
import org.apache.spark.sql.SparkSession;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class ParquetToJsonConverterTest {
  private static final Path BUCKET_DIR = Paths.get("target/local-bucket").toAbsolutePath();

  @BeforeEach
  public void before() throws IOException {
    FileUtils.deleteQuietly(BUCKET_DIR.toFile());
    Files.createDirectories(BUCKET_DIR);
  }

  @AfterEach
  public void after() throws IOException {
//    FileUtils.deleteQuietly(BUCKET_DIR.toFile());
  }

  @Test
  public void testWodParquet() throws Exception {

    int exitCode = Runner.runInSparkSession(new String[]{
        "parquet-to-json",
        "--source", "src/test/resources/qc/APB/OBS/1997/APBO1997_flags.parquet",
        "--json-output", BUCKET_DIR.resolve("data.json").toString(),
    });
    assertEquals(0, exitCode);

//    try (SparkSession spark = SedonaContext.create(SedonaContext.builder().appName("test").master("local[*]").getOrCreate())) {
//      spark.read().json(BUCKET_DIR.resolve("data.json").toString()).show();
//    }
  }
}