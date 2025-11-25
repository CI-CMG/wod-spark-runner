package edu.colorado.cires.wod.spark.runner;


import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.IOException;
import java.io.OutputStream;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import org.apache.commons.compress.archivers.tar.TarArchiveEntry;
import org.apache.commons.compress.archivers.tar.TarArchiveInputStream;
import org.apache.commons.io.FileUtils;
import org.apache.commons.io.IOUtils;
import org.apache.sedona.spark.SedonaContext;
import org.apache.spark.sql.SparkSession;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class RunnerIquodQcTest {

  private static final Path BUCKET_DIR = Paths.get("target/local-bucket").toAbsolutePath();
  private static final Path TEMP_DIR = Paths.get("temp");
  private static final Path RESOURCES = Paths.get("resources");
  private static final Path RESOURCES_TAR_GZ = Paths.get("resources.tar.gz");
  private final static int CONNECT_TIMEOUT = 2000;
  private final static int READ_TIMEOUT = 1000 * 60 * 15;

  @BeforeEach
  public void before() throws IOException {
    FileUtils.deleteQuietly(BUCKET_DIR.toFile());
    Files.createDirectories(BUCKET_DIR);

    FileUtils.deleteQuietly(TEMP_DIR.toFile());
    Files.createDirectories(TEMP_DIR);

    if(!Files.exists(RESOURCES_TAR_GZ)) {
      FileUtils.copyURLToFile(
          new URL("https://wod-test-resources.s3.us-east-1.amazonaws.com/resources.tar.gz"),
          RESOURCES_TAR_GZ.toFile(),
          CONNECT_TIMEOUT,
          READ_TIMEOUT);
    }

    FileUtils.deleteQuietly(RESOURCES.toFile());

    untar(RESOURCES_TAR_GZ, Paths.get("."));
  }

  @AfterEach
  public void after() throws IOException {
    FileUtils.deleteQuietly(BUCKET_DIR.toFile());
  }

  private static void untar(Path tarGz, Path outputDir) throws IOException {
    try (TarArchiveInputStream tarIn = new TarArchiveInputStream(Files.newInputStream(tarGz))) {
      TarArchiveEntry tarEntry;
      while ((tarEntry = (TarArchiveEntry) tarIn.getNextEntry()) != null) {
        if (!tarIn.canReadEntryData(tarEntry)) {
          continue;
        }
        Path p = outputDir.resolve(tarEntry.getName());
        if (!tarEntry.isDirectory()) {
          Path parent = p.getParent();
          Files.createDirectories(parent);
          try (OutputStream o = Files.newOutputStream(p)) {
            IOUtils.copy(tarIn, o);
          }
        }
      }
    }
  }

  @Test
  public void testIquodQc() throws Exception {

    Path inputDirectory = Paths.get("src/test/resources/parquet/yearly").toAbsolutePath().normalize();

    int exitCode = Runner.runInSparkSession(new String[]{
        "wod-iquod-qc-spark",
        "--input-bucket", inputDirectory.toString(),
        "--output-bucket", BUCKET_DIR.resolve("data/qc").toString(),
        "--data-set", "APB,CTD",
        "--properties-bucket", RESOURCES.toAbsolutePath().toString(),
        "--properties-key", "spark.properties",
        "--generate-reports",
        "--flags-to-cast",
    });
    assertEquals(0, exitCode);

    try (SparkSession spark = SedonaContext.create(SedonaContext.builder().appName("test").master("local[*]").getOrCreate())) {
      spark.read().load(BUCKET_DIR.resolve("data/qc/APB/OBS/1997/Argo_impossible_date_test.parquet").toString()).show();
      spark.read().load(BUCKET_DIR.resolve("data/qc/CTD/OBS/1971/Argo_impossible_date_test.parquet").toString()).show();

      spark.read().load(BUCKET_DIR.resolve("data/qc/CTD/OBS/1971/IQuOD_flags_check.parquet").toString()).show();
    }
  }
}