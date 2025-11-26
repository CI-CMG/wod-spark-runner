# wod-spark-runner

The WOD Spark Runner is a command line tool for testing only.  
Production WOD processing should be done on OSPool, which is outlined 
in https://github.com/CI-CMG/wod-ascii-to-parquet-spark and https://github.com/CI-CMG/wod-iquod-qc-spark.

This project contains both wod-ascii-to-parquet-spark and wod-iquod-qc-spark as well as a utility to convert Parquet 
to JSON for easy (but potentially inefficient evaluation).  This project comes bundled with an appropriate version
of Apache Spark.

## Installation / Requirements

This project requires a Java Runtime Environment (JRE) of 11 or 17.  Java 21 will not work with this project.  There are multiple sources for a JRE.

If your system does not already have an appropriate version, one common source is to download one from https://adoptium.net/temurin/releases.  This JRE 
can be installed (downloaded) in user space if you do not have sudo permissions.


