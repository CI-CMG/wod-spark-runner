package edu.colorado.cires.wod.spark.runner;


import edu.colorado.cires.wod.spark.w2p.VersionProvider;
import org.apache.sedona.spark.SedonaContext;
import org.apache.spark.sql.SparkSession;
import picocli.CommandLine;
import picocli.CommandLine.Command;
import picocli.CommandLine.Model.CommandSpec;
import picocli.CommandLine.Spec;

@Command(
    name = "wod-spark-runner",
    description = "Command line for running spark jobs locally",
    mixinStandardHelpOptions = true,
    versionProvider = VersionProvider.class,
    subcommands = {
        edu.colorado.cires.wod.spark.w2p.Sparkler.class,
        edu.colorado.cires.wod.spark.iquodqc.Sparkler.class,
        ParquetToJsonConverter.class
    }
)
public class Runner implements Runnable {

  static {
    if (System.getProperty("log4j2.configurationFile") == null) {
      System.setProperty("log4j2.configurationFile", "log4j2.xml");
    }
  }

  @Spec
  private CommandSpec spec;


  public static void main(String[] args) {
    System.exit(runInSparkSession(args));
  }

  public void run() {
    spec.commandLine().usage(System.out);
  }

  public static int runInSparkSession(String[] args) {
    int exitCode;
    try (SparkSession spark = SedonaContext.create(SedonaContext.builder().appName("local").master("local[*]").getOrCreate())) {
      SparkSession.setDefaultSession(spark);
      exitCode = new CommandLine(new Runner()).execute(args);
    } catch (Exception e) {
      e.printStackTrace();
      exitCode = 23;
    }
    return exitCode;
  }
}
