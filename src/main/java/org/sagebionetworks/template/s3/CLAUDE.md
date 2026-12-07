# CLAUDE.md — `s3`

S3 buckets are configured **imperatively via the AWS SDK**, not declared in CloudFormation/Velocity like the rest of the codebase. `S3BucketBuilderImpl.buildAllBuckets()` reads `s3-buckets-config.json` and, for each bucket, does get-then-set idempotency: fetch current state, create/update only what differs (encryption, public-access-block, inventory, lifecycle rules, intelligent-tiering, notifications, CORS).

## Conventions

- **Adding a bucket is config-only** — add an entry to `s3/s3-buckets-config.json`; no Java changes needed for a plain bucket.
- **Reuse the generic `addOrUpdateRule(rules, bucket, ruleName, definition, ruleCreator, ruleUpdate)` helper** for lifecycle rules (retention, class-transition, abort-multipart) rather than writing bespoke rule diffing.
- **`createBucket` treats `BucketAlreadyOwnedByYou` (409) as non-fatal/idempotent** so a re-run continues past already-owned buckets (PLFM-9661). Do not "fix" this by re-throwing.

## CORS

A bucket's `corsRules` make the builder own that bucket's whole CORS configuration: `configureCors` replaces whatever rules it finds, logging them first. A bucket without `corsRules` is never touched, because S3 keeps one CORS configuration per bucket and some get theirs elsewhere. As of PLFM-10035, these managed buckets answer browser preflights without declaring `corsRules`:

- `<stack>data.sagebase.org` and `<stack>.discussion.sagebase.org` are set by Synapse-Repository-Services at runtime (`FileHandleManagerImpl.resetBuckCORS`, `UploadContentToS3DAOImpl`).
- `<stack>.grid.snapshot.sagebase.org` was set by hand. Seen from a preflight it allows origin `*`, GET/PUT/POST/HEAD, any header and max-age 300 on both dev and prod.

## Constraints

- **Do NOT add `corsRules` to a bucket that already has CORS without first reading its live configuration on every stack** (`aws s3api get-bucket-cors`). The declared rules replace the live ones, so anything the declaration leaves out is lost, and a bucket whose CORS Synapse sets at runtime would flip between the two owners.

- **Do NOT convert the S3 → virus-scanner notification wiring to pure CloudFormation.** Bucket notifications for the scanner topic are set imperatively (`configureBucketNotification`) *after* the virus-scanner stack is built and its topic ARN is available, because CFN cannot express this without a circular dependency (comment cites cloudformation-coverage-roadmap issue #79). The imperative wiring across multiple buckets is a deliberate simpler alternative to the AWS custom-resource workaround.
