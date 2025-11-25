package edu.colorado.cires.wod.spark.runner;


import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.colorado.cires.wod.spark.w2p.FileSystemType;
import edu.colorado.cires.wod.spark.w2p.S3Actions;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Set;
import org.apache.commons.io.FileUtils;
import org.apache.sedona.spark.SedonaContext;
import org.apache.spark.sql.SparkSession;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class RunnerAsciiToParquetTest {

  private static final Path TEMP_DIR = Paths.get("target/temp-dir").normalize().toAbsolutePath();
  private static final Path BUCKET_DIR = Paths.get("target/local-bucket").toAbsolutePath();

  @BeforeEach
  public void before() throws IOException {
    FileUtils.deleteQuietly(TEMP_DIR.toFile());
    FileUtils.deleteQuietly(BUCKET_DIR.toFile());
    Files.createDirectories(BUCKET_DIR);
  }

  @AfterEach
  public void after() throws IOException {
    FileUtils.deleteQuietly(TEMP_DIR.toFile());
    FileUtils.deleteQuietly(BUCKET_DIR.toFile());
  }

  @Test
  public void testAsciiToParquet() throws Exception{
    String sourceDir = BUCKET_DIR.toAbsolutePath().resolve("ascii").normalize().toString();
    String outputDir = BUCKET_DIR.toAbsolutePath().resolve("parquet").normalize().toString();

    Files.createDirectories(BUCKET_DIR.resolve("ascii").resolve("APB/OBS"));
    Files.copy(Paths.get("src/test/resources/wod/APB/OBS/APBO1997.gz"), BUCKET_DIR.resolve("ascii").resolve("APB/OBS/APBO1997.gz"));

    Files.createDirectories(BUCKET_DIR.resolve("ascii").resolve("CTD/OBS"));
    Files.copy(Paths.get("src/test/resources/wod/CTD/OBS/CTDO1971.gz"), BUCKET_DIR.resolve("ascii").resolve("CTD/OBS/CTDO1971.gz"));

    Files.createDirectories(BUCKET_DIR.resolve("ascii").resolve("CTD/STD"));
    Files.copy(Paths.get("src/test/resources/wod/CTD/STD/CTDS1967.gz"), BUCKET_DIR.resolve("ascii").resolve("CTD/STD/CTDS1967.gz"));

    int exitCode = Runner.runInSparkSession(new String[]{
        "wod-ascii-to-parquet-spark",
        "--temp-directory", TEMP_DIR.toString(),
        "--input-bucket", sourceDir,
        "--output-bucket", outputDir,
        "--data-set", "APB,CTD",
        "--processing-level", "OBS,STD"
    });
    assertEquals(0, exitCode);

    Set<String> keys = S3Actions.listObjects(FileSystemType.local, null, BUCKET_DIR.toAbsolutePath().toString(), null, k -> true);
    assertTrue(keys.contains("parquet/yearly/CTD/STD/CTDS1967.parquet/_SUCCESS"));
    assertTrue(keys.contains("parquet/yearly/CTD/OBS/CTDO1971.parquet/_SUCCESS"));
    assertTrue(keys.contains("parquet/yearly/APB/OBS/APBO1997.parquet/_SUCCESS"));

    try (SparkSession spark = SedonaContext.create(SedonaContext.builder().appName("test").master("local[*]").getOrCreate())) {
      spark.read().load(BUCKET_DIR.resolve("parquet/yearly/CTD/STD/CTDS1967.parquet").toString()).show();
      spark.read().load(BUCKET_DIR.resolve("parquet/yearly/CTD/OBS/CTDO1971.parquet").toString()).show();
      spark.read().load(BUCKET_DIR.resolve("parquet/yearly/APB/OBS/APBO1997.parquet").toString()).show();
    }
  }
}