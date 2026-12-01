# CLAUDE.md — `repo/kinesis/firehose`

Builds Kinesis Firehose delivery streams that land records in S3 (optionally converting JSON → Parquet via a Glue table). `KinesisFirehoseVelocityContextProvider` post-processes the configured streams before rendering.

## Conventions

- **`devOnly` streams are dropped only on the prod stack.** `addToContext` filters out `stream.isDevOnly()` streams when the stack equals `Constants.PROD_STACK_NAME`; on all other stacks they deploy. Preserve this filter when editing stream selection.
- **Glue database name is derived, not configured.** It is `stack + instance + GLUE_DB_SUFFIX` where `GLUE_DB_SUFFIX = "firehoseLogs"`. This constant is imported cross-package by `repo/athena` as its default query database — changing it affects Athena queries too.
- **Stream bucket and table names are parameterized** — bucket via `TemplateUtils.replaceStackVariable(...)`, table name via `stack + instance + name`. New streams should follow this, not hardcode names.

## Monitoring (PLFM-10154, NIST AU-5)

- **Every stream logs delivery errors** to the shared log group `/aws/kinesisfirehose/<stack>-<instance>`. Destination errors go to the `DestinationDelivery` log stream and PARQUET backup errors go to `BackupDelivery`. The streams share these two log streams, and each error record includes `deliveryStreamARN`. New streams must keep `CloudWatchLoggingOptions` in both destination blocks. Firehose does not create log streams when configured through CFN.
- **Prod only:** `cloudwatch-alarms-template.json.vpt` renders one `AWS/Firehose` `DeliveryToS3.Success` alarm per deployed stream. A new stream gets its alarm automatically.
- **`DeliveryFailure` is a cross-repo contract.** The `${stack}${instance}KinesisFirehoseDeliveryFailureAlarm` watches the metric that Synapse `AwsKinesisFirehoseBatchClientImpl` publishes when a batch fails after all retries:
  - namespace `Kinesis Firehose - <instance>`, metric `DeliveryFailure`
  - an undimensioned copy, which is the one the alarm watches
  - a copy with the `streamName` dimension, for drill-down

  Rename one side only together with the other.
- The per-stream alarms count against the shared-resources stack's 500-resource CFN limit, which is about 430 on prod as of PLFM-10154. `KinesisFirehoseTemplateTest` renders these resources. `RepositoryTemplateBuilderImplTest` mocks this provider, so these resources don't render there.

## Validation (`KinesisFirehoseConfigValidator`)

- `bufferFlushInterval` and `bufferFlushSize` are clamped to hardcoded MIN/MAX constants on `KinesisFirehoseStreamDescriptor`; out-of-range values throw `IllegalStateException`.
- **PARQUET format requires a non-null `tableDescriptor` with ≥1 column**; JSON does not. Adding a Parquet stream without a table definition fails validation.
