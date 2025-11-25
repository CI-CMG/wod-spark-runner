package edu.colorado.cires.wod.spark.runner;

import edu.colorado.cires.wod.spark.w2p.VersionProvider;
import java.io.IOException;
import java.io.Serializable;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import org.apache.sedona.spark.SedonaContext;
import org.apache.spark.sql.SaveMode;
import org.apache.spark.sql.SparkSession;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;

@Command(
    name = "parquet-to-json",
    description = "Converts a WOD parquet dataset to a single JSON file",
    mixinStandardHelpOptions = true,
    versionProvider = VersionProvider.class
)
public class ParquetToJsonConverter implements Runnable, Serializable {

  private static final long serialVersionUID = 0L;

  private static final Logger LOGGER = LoggerFactory.getLogger(ParquetToJsonConverter.class);

  @Option(names = {"-s", "--source"}, required = true, description = "The source parquet dataset")
  private String source;

  @Option(names = {"-o", "--json-output"}, required = true, description = "The output JSON file")
  private String jsonFile;

  @Override
  public void run() {
    LOGGER.info("Converting Parquet {} to JSON {}", source, jsonFile);
    Path outputPath = Paths.get(jsonFile);
    Path parent = outputPath.getParent();
    if(parent != null){
      try {
        Files.createDirectories(parent);
      } catch (IOException e) {
        throw new RuntimeException("Unable to create " + parent, e);
      }
    }
    SparkSession spark = SedonaContext.builder().getOrCreate();
    spark.read().parquet(source).write().mode(SaveMode.Overwrite).json(jsonFile);
  }
}
