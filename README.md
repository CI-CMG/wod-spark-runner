# wod-spark-runner

The WOD Spark Runner is a command line tool for testing only.  
Production WOD processing should be done on OSPool, which is outlined 
in https://github.com/CI-CMG/wod-ascii-to-parquet-spark and https://github.com/CI-CMG/wod-iquod-qc-spark.

This project encapsulates both wod-ascii-to-parquet-spark and wod-iquod-qc-spark as well as a utility to convert Parquet 
to JSON for easy (but potentially inefficient) evaluation.  This project comes bundled with an appropriate version
of Apache Spark.

## Installation / Requirements

This project requires a Java Runtime Environment (JRE) of version 11.  This is a known limitation that will be resolved in a future update.

There are multiple sources for a JRE. If your system does not already have an appropriate version, one common source is to download one from https://adoptium.net/temurin/releases.  This JRE 
can be installed (downloaded) in user space if you do not have sudo permissions.

This application can be downloaded from https://github.com/CI-CMG/wod-spark-runner/releases/download/trunk-latest/wod-spark-runner-1.0.0-SNAPSHOT-exe.jar

Note: This is a SNAPSHOT version and is subject to change.  Future versions of this product will be hardened and tagged.

## Converting from WOD ASCII to Parquet

There are many options on how to convert files.  To see all options, run:
```bash 
java -jar <path_to>/wod-spark-runner-1.0.0-SNAPSHOT-exe.jar wod-ascii-to-parquet-spark -h
```

### Folder Structure
Source ASCII files should be in the following structure:
```
<parent_dir>
-- APB
-- -- OBS
-- -- -- APBO1971.gz
-- -- STD
-- -- -- APBS1971.gz
-- CTD
-- -- OBS
-- -- -- CTDO1971.gz
-- -- STD
-- -- -- CTDS1971.gz
....
```

### Running The Application

The most common case will read and write to / from the local file system:
```bash 
java -jar <path_to>/wod-spark-runner-1.0.0-SNAPSHOT-exe.jar wod-ascii-to-parquet-spark \
  -ib <path_to_parent_dir> \
  -ob <path_to_output_directory> \
  -p OBS
```

If only a subset of datasets should be processed:
```bash 
java -jar <path_to>/wod-spark-runner-1.0.0-SNAPSHOT-exe.jar wod-ascii-to-parquet-spark \
  -ib <path_to_parent_dir> \
  -ob <path_to_output_directory> \
  -p OBS \
  -ds APB,CTD
```

Note: The help documentation refers to "buckets" as this tool was deigned first to use S3 buckets.  It can also use local
directories as shown above.


## Computing IQuOD QC Flags
There are many options on how to process files.  To see all options, run:
```bash 
java -jar <path_to>/wod-spark-runner-1.0.0-SNAPSHOT-exe.jar wod-ascii-to-parquet-spark -h
```

### Download Reference Files
The QC tests require reference files.  These need to be downloaded from: https://wod-test-resources.s3.us-east-1.amazonaws.com/resources.tar.gz.  Untar this file.

Note: This file ends in ".gz", but is not actually gzipped.

The reference files contains a "spark.properties" file that defines locations of all reference files.  The 
downloaded version defines these as local files.  There is also a configuration for  data directory.  This is
configured to a directory called "temp".  Update this file if this is not desired.  

Note: This data directory was originally designed to be a download directory for all the reference files and the
spark.properties would contain HTTP / S3 / FTP URLs for file downloads.  However, when running in production,
downloading these files proved unreliable.  Instead, all the files were pre-packaged in the above-mentioned tarball.
You will notice that "downloading" with this type of configuration just copies files from the resources directory
into the data directory.

### Folder Structure
Source Parquet files should be in the following structure:
```
<parent_dir>
-- APB
-- -- OBS
-- -- -- APBO1971.parquet
-- -- -- -- <internal_parquet_structure>
-- CTD
-- -- OBS
-- -- -- CTDO1971.parquet
-- -- -- -- <internal_parquet_structure>
....
```

### Running The Application

The most common case will read and write to / from the local file system, generate summary reports, 
generate JSON test failure files, and generate new Parquet datasets with QC flags added:
```bash
java -jar <path_to>/wod-spark-runner-1.0.0-SNAPSHOT-exe.jar wod-ascii-to-parquet-spark \
  -ib <path_to_parquet_parent_dir> \
  -ob <path_to_output_directory> \
  -ds APB,CTD \
  -pb <path_to_untarred_resources_directory> \
  -pk spark.properties \
  --generate-reports \
  --flags-to-cast
```

The output directory will contain Parquet files for all QC tests run.  The results for IQuOD_flags_check.parquet contain all the IQuOD flags. 
It will also contain a Parquet data set with a name like: APBO1997_flags.parquet.  This is the original dataset with the QC flags applied. 
There is a directory named failures.json.  This contains QC failures for every cast in JSON format.  The summary.json directory contains a JSON file
with a summary data.


## Parquet to JSON Utility
This tool also contains a utility to convert any Parquet dataset (WOD data, test results, etc.) into a JSON dataset.  This is for testing only and will
likely be inefficient for large datasets

To run it:
```bash
java -jar <path_to>/wod-spark-runner-1.0.0-SNAPSHOT-exe.jar parquet-to-json \
    --source <path_to_parquet_parent_dir> \
    --json-output <path_to_output_dir>
```

The output will be a spark JSON directory structure with JSON files for each row in the source dataset.


