# AWS LocalStack example: S3 -> Lambda -> Kinesis -> Lambda -> DynamoDB

This example lives in `AWS/` and shows a small cloud-style data pipeline for `customers` and `orders`.

## What it does

1. A Node.js script generates random customers and orders.
2. The script saves the dataset locally and uploads it to `S3` as a JSON file.
3. An `S3`-triggered Lambda reads the file and sends each order to `Kinesis`.
4. A second Lambda consumes records from `Kinesis`.
5. The second Lambda updates `DynamoDB`, keeping a running `totalAmount` and `orderCount` per customer.
6. Every step writes logs so the flow is visible.

## Folder layout

- `package.json` - npm scripts and dependencies
- `src/lib/random-data.js` - random customers and orders generator
- `src/functions/s3-to-kinesis/index.js` - first Lambda
- `src/functions/kinesis-to-dynamodb/index.js` - second Lambda
- `scripts/setup-pipeline.js` - creates AWS resources in LocalStack and deploys Lambdas
- `scripts/generate-and-upload.js` - generates data and uploads JSON to S3
- `scripts/show-dynamodb-totals.js` - prints DynamoDB aggregates
- `scripts/validate-totals.js` - compares the latest generated file with DynamoDB totals

## Requirements

- Docker Desktop
- Node.js 18+

## Start LocalStack

From the repository root run:

```powershell
docker compose -f docker/aws/docker-compose.yml up -d
docker compose -f docker/aws/docker-compose.yml ps
```

## Install dependencies

```powershell
Set-Location "C:\Users\mawit\IdeaProjects\Databases\AWS"
npm install
```

## Create resources and deploy Lambdas

```powershell
npm run setup
```

This script:

- bundles both Lambdas with `esbuild`
- creates the S3 bucket
- creates the Kinesis stream
- creates the DynamoDB table
- deploys or updates both Lambdas
- configures the S3 notification
- creates the Kinesis event source mapping

## Generate and upload a dataset

```powershell
npm run seed
```

This creates a local JSON file under `AWS/generated/` and uploads it to:

- `s3://orders-data-bucket/incoming/...json`

The upload triggers the whole pipeline automatically.

## Show customer totals stored in DynamoDB

```powershell
npm run show:totals
```

Example output columns:

- `customerId`
- `customerName`
- `orderCount`
- `totalAmount`
- `lastCategory`
- `updatedAt`

## Validate the pipeline result

Run this after a fresh `npm run seed` upload:

```powershell
npm run validate
```

The script compares the latest generated JSON file with the DynamoDB aggregates.

## Inspect logs

### LocalStack container logs

```powershell
docker logs localstack --follow
```

### Lambda logs with awslocal inside the container

```powershell
docker exec localstack awslocal logs tail /aws/lambda/s3-orders-to-kinesis --follow
```

```powershell
docker exec localstack awslocal logs tail /aws/lambda/kinesis-orders-to-dynamodb --follow
```

## Inspect resources manually

### List uploaded S3 objects

```powershell
docker exec localstack awslocal s3 ls s3://orders-data-bucket/incoming/
```

### Describe the Kinesis stream

```powershell
docker exec localstack awslocal kinesis describe-stream-summary --stream-name orders-stream
```

### Scan DynamoDB table

```powershell
docker exec localstack awslocal dynamodb scan --table-name customer-order-totals
```

## Stop LocalStack

```powershell
docker compose -f docker/aws/docker-compose.yml down
```

To remove LocalStack data too:

```powershell
docker compose -f docker/aws/docker-compose.yml down -v
```
