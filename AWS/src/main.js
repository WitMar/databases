const { createWriteStream } = require("node:fs");
const fs = require("node:fs/promises");
const path = require("node:path");

const archiver = require("archiver");
const esbuild = require("esbuild");
const { PutObjectCommand, CreateBucketCommand, ListBucketsCommand, PutBucketNotificationConfigurationCommand } = require("@aws-sdk/client-s3");
const { CreateStreamCommand, DescribeStreamSummaryCommand, ListStreamsCommand } = require("@aws-sdk/client-kinesis");
const { CreateTableCommand, DescribeTableCommand, ListTablesCommand } = require("@aws-sdk/client-dynamodb");
const {
  AddPermissionCommand,
  CreateEventSourceMappingCommand,
  CreateFunctionCommand,
  GetFunctionCommand,
  GetFunctionConfigurationCommand,
  ListEventSourceMappingsCommand,
  UpdateFunctionCodeCommand,
  UpdateFunctionConfigurationCommand
} = require("@aws-sdk/client-lambda");
const { ScanCommand } = require("@aws-sdk/lib-dynamodb");

const config = require("./config");
const {
  createS3Client,
  createKinesisClient,
  createDynamoClient,
  createDynamoDocumentClient,
  createLambdaClient
} = require("./lib/aws-clients");
const { generateDataset } = require("./lib/random-data");

const s3Client = createS3Client();
const kinesisClient = createKinesisClient();
const dynamoClient = createDynamoClient();
const dynamoDocumentClient = createDynamoDocumentClient();
const lambdaClient = createLambdaClient();

function getLambdaSpecs() {
  return [
	{
	  name: config.s3TriggerLambdaName,
	  entryFile: path.join(config.awsRoot, "src", "functions", "s3-to-kinesis", "index.js"),
	  zipDir: path.join(config.distDir, config.s3TriggerLambdaName),
	  environment: {
		LOCALSTACK_ENDPOINT: config.localstackLambdaEndpoint,
		AWS_REGION: config.region,
		AWS_ACCESS_KEY_ID: config.accessKeyId,
		AWS_SECRET_ACCESS_KEY: config.secretAccessKey,
		KINESIS_STREAM: config.kinesisStream
	  }
	},
	{
	  name: config.kinesisConsumerLambdaName,
	  entryFile: path.join(config.awsRoot, "src", "functions", "kinesis-to-dynamodb", "index.js"),
	  zipDir: path.join(config.distDir, config.kinesisConsumerLambdaName),
	  environment: {
		LOCALSTACK_ENDPOINT: config.localstackLambdaEndpoint,
		AWS_REGION: config.region,
		AWS_ACCESS_KEY_ID: config.accessKeyId,
		AWS_SECRET_ACCESS_KEY: config.secretAccessKey,
		DYNAMODB_TABLE: config.dynamoTable
	  }
	}
  ];
}

async function sleep(milliseconds) {
  await new Promise((resolve) => setTimeout(resolve, milliseconds));
}

async function bundleLambda(lambdaSpec) {
  await fs.mkdir(lambdaSpec.zipDir, { recursive: true });
  const outputFile = path.join(lambdaSpec.zipDir, "index.js");
  const zipPath = path.join(lambdaSpec.zipDir, `${lambdaSpec.name}.zip`);

  await esbuild.build({
	entryPoints: [lambdaSpec.entryFile],
	outfile: outputFile,
	bundle: true,
	platform: "node",
	target: "node20",
	format: "cjs",
	minify: false
  });

  await new Promise((resolve, reject) => {
	const output = createWriteStream(zipPath);
	const archive = archiver("zip", { zlib: { level: 9 } });

	output.on("close", resolve);
	output.on("error", reject);
	archive.on("error", reject);
	archive.pipe(output);
	archive.file(outputFile, { name: "index.js" });
	archive.finalize().catch(reject);
  });

  console.log(`[setup] Bundled ${lambdaSpec.name} -> ${zipPath}`);
  return zipPath;
}

async function ensureBucket() {
  const buckets = await s3Client.send(new ListBucketsCommand({}));
  if ((buckets.Buckets ?? []).some((bucket) => bucket.Name === config.s3Bucket)) {
	console.log(`[setup] S3 bucket ${config.s3Bucket} already exists.`);
	return;
  }

  await s3Client.send(new CreateBucketCommand({ Bucket: config.s3Bucket }));
  console.log(`[setup] Created S3 bucket ${config.s3Bucket}.`);
}

async function waitForStreamArn() {
  for (;;) {
	const response = await kinesisClient.send(new DescribeStreamSummaryCommand({ StreamName: config.kinesisStream }));
	const summary = response.StreamDescriptionSummary;
	if (summary.StreamStatus === "ACTIVE") {
	  console.log(`[setup] Kinesis stream ${config.kinesisStream} is ACTIVE.`);
	  return summary.StreamARN;
	}
	await sleep(1500);
  }
}

async function ensureStream() {
  const streams = await kinesisClient.send(new ListStreamsCommand({}));
  if ((streams.StreamNames ?? []).includes(config.kinesisStream)) {
	console.log(`[setup] Kinesis stream ${config.kinesisStream} already exists.`);
	return waitForStreamArn();
  }

  await kinesisClient.send(new CreateStreamCommand({
	StreamName: config.kinesisStream,
	ShardCount: 1
  }));
  console.log(`[setup] Creating Kinesis stream ${config.kinesisStream}...`);
  return waitForStreamArn();
}

async function waitForTable() {
  for (;;) {
	const response = await dynamoClient.send(new DescribeTableCommand({ TableName: config.dynamoTable }));
	const table = response.Table;
	if (table.TableStatus === "ACTIVE") {
	  console.log(`[setup] DynamoDB table ${config.dynamoTable} is ACTIVE.`);
	  return table.TableArn;
	}
	await sleep(1500);
  }
}

async function ensureTable() {
  const tables = await dynamoClient.send(new ListTablesCommand({}));
  if ((tables.TableNames ?? []).includes(config.dynamoTable)) {
	console.log(`[setup] DynamoDB table ${config.dynamoTable} already exists.`);
	return waitForTable();
  }

  await dynamoClient.send(new CreateTableCommand({
	TableName: config.dynamoTable,
	BillingMode: "PAY_PER_REQUEST",
	AttributeDefinitions: [
	  { AttributeName: "customerId", AttributeType: "S" }
	],
	KeySchema: [
	  { AttributeName: "customerId", KeyType: "HASH" }
	]
  }));
  console.log(`[setup] Creating DynamoDB table ${config.dynamoTable}...`);
  return waitForTable();
}

async function waitForFunctionReady(functionName) {
  for (;;) {
	const configuration = await lambdaClient.send(new GetFunctionConfigurationCommand({ FunctionName: functionName }));
	if (configuration.LastUpdateStatus !== "InProgress") {
	  return configuration.FunctionArn;
	}
	await sleep(1200);
  }
}

function extractAccountId(lambdaArn) {
  return lambdaArn?.split(":")[4] || "000000000000";
}

async function upsertLambda(lambdaSpec, zipPath) {
  const zipBuffer = await fs.readFile(zipPath);
  try {
	await lambdaClient.send(new GetFunctionCommand({ FunctionName: lambdaSpec.name }));
	await lambdaClient.send(new UpdateFunctionCodeCommand({
	  FunctionName: lambdaSpec.name,
	  ZipFile: zipBuffer
	}));
	await lambdaClient.send(new UpdateFunctionConfigurationCommand({
	  FunctionName: lambdaSpec.name,
	  Role: config.lambdaRoleArn,
	  Runtime: config.lambdaRuntime,
	  Handler: "index.handler",
	  Timeout: 60,
	  Environment: { Variables: lambdaSpec.environment }
	}));
	console.log(`[setup] Updated Lambda ${lambdaSpec.name}.`);
  } catch (error) {
	if (error.name !== "ResourceNotFoundException") {
	  throw error;
	}
	await lambdaClient.send(new CreateFunctionCommand({
	  FunctionName: lambdaSpec.name,
	  Role: config.lambdaRoleArn,
	  Runtime: config.lambdaRuntime,
	  Handler: "index.handler",
	  Timeout: 60,
	  Code: { ZipFile: zipBuffer },
	  Environment: { Variables: lambdaSpec.environment },
	  Publish: true
	}));
	console.log(`[setup] Created Lambda ${lambdaSpec.name}.`);
  }

  return waitForFunctionReady(lambdaSpec.name);
}

async function ensureS3Permission(lambdaArn) {
  const sourceAccount = extractAccountId(lambdaArn);
  try {
	await lambdaClient.send(new AddPermissionCommand({
	  FunctionName: config.s3TriggerLambdaName,
	  StatementId: "allow-s3-object-created",
	  Action: "lambda:InvokeFunction",
	  Principal: "s3.amazonaws.com",
	  SourceArn: `arn:aws:s3:::${config.s3Bucket}`,
	  SourceAccount: sourceAccount
	}));
	console.log(`[setup] Added S3 invoke permission for ${config.s3TriggerLambdaName}.`);
  } catch (error) {
	if (error.name === "ResourceConflictException") {
	  console.log(`[setup] S3 invoke permission already exists for ${config.s3TriggerLambdaName}.`);
	  return;
	}
	throw error;
  }
}

async function configureBucketNotification(lambdaArn) {
	const command = new PutBucketNotificationConfigurationCommand({
	  Bucket: config.s3Bucket,
	  NotificationConfiguration: {
		LambdaFunctionConfigurations: [
		  {
			LambdaFunctionArn: lambdaArn,
			Events: ["s3:ObjectCreated:*"],
			Filter: {
			  Key: {
				FilterRules: [
				  { Name: "prefix", Value: config.s3InputPrefix },
				  { Name: "suffix", Value: ".json" }
				]
			  }
			}
		  }
		]
	  }
	});

	for (let attempt = 1; attempt <= 5; attempt += 1) {
	  try {
		await s3Client.send(command);
		console.log(`[setup] Configured S3 notification for prefix ${config.s3InputPrefix}.`);
		return;
	  } catch (error) {
		if (error.name !== "InvalidArgument" || attempt === 5) {
		  throw error;
		}
		console.log(`[setup] S3 notification validation not ready yet (attempt ${attempt}/5). Retrying...`);
		await sleep(1500);
	  }
	}
}

async function ensureKinesisEventSourceMapping(streamArn, functionArn) {
  const mappings = await lambdaClient.send(new ListEventSourceMappingsCommand({
	EventSourceArn: streamArn,
	FunctionName: functionArn
  }));

  if ((mappings.EventSourceMappings ?? []).length > 0) {
	console.log(`[setup] Kinesis event source mapping already exists for ${config.kinesisConsumerLambdaName}.`);
	return;
  }

  await lambdaClient.send(new CreateEventSourceMappingCommand({
	EventSourceArn: streamArn,
	FunctionName: functionArn,
	StartingPosition: "LATEST",
	BatchSize: 10,
	Enabled: true
  }));
  console.log(`[setup] Created Kinesis event source mapping.`);
}

function buildGeneratedFileName() {
  return `orders-${new Date().toISOString().replace(/[.:]/g, "-")}.json`;
}

async function loadLatestDatasetFile() {
  const files = (await fs.readdir(config.generatedDir))
	.filter((file) => file.endsWith(".json"))
	.sort();

  if (files.length === 0) {
	throw new Error(`No generated JSON files found in ${config.generatedDir}`);
  }

  const latestFile = files[files.length - 1];
  const fullPath = path.join(config.generatedDir, latestFile);
  const dataset = JSON.parse(await fs.readFile(fullPath, "utf-8"));
  return { fullPath, dataset };
}

function computeExpectedTotals(dataset) {
  return dataset.orders.reduce((totals, order) => {
	const current = totals.get(order.customerId) ?? {
	  customerId: order.customerId,
	  customerName: order.customerName,
	  orderCount: 0,
	  totalAmount: 0
	};

	current.orderCount += 1;
	current.totalAmount = Number((current.totalAmount + Number(order.totalAmount)).toFixed(2));
	totals.set(order.customerId, current);
	return totals;
  }, new Map());
}

async function loadActualTotals() {
  const items = [];
  let exclusiveStartKey;
  do {
	const response = await dynamoDocumentClient.send(new ScanCommand({
	  TableName: config.dynamoTable,
	  ExclusiveStartKey: exclusiveStartKey
	}));
	items.push(...(response.Items ?? []));
	exclusiveStartKey = response.LastEvaluatedKey;
  } while (exclusiveStartKey);
  return items;
}

async function setupPipeline() {
  await fs.mkdir(config.distDir, { recursive: true });
  await fs.mkdir(config.generatedDir, { recursive: true });

  const lambdaSpecs = getLambdaSpecs();
  const zippedFunctions = new Map();
  for (const lambdaSpec of lambdaSpecs) {
	zippedFunctions.set(lambdaSpec.name, await bundleLambda(lambdaSpec));
  }

  await ensureBucket();
  const streamArn = await ensureStream();
  await ensureTable();

  const s3LambdaArn = await upsertLambda(lambdaSpecs[0], zippedFunctions.get(lambdaSpecs[0].name));
  const consumerLambdaArn = await upsertLambda(lambdaSpecs[1], zippedFunctions.get(lambdaSpecs[1].name));

  await ensureS3Permission(s3LambdaArn);
	await sleep(1500);
  await configureBucketNotification(s3LambdaArn);
  await ensureKinesisEventSourceMapping(streamArn, consumerLambdaArn);

  console.log("[setup] Pipeline setup completed successfully.");
}

async function generateAndUploadDataset() {
  await fs.mkdir(config.generatedDir, { recursive: true });
  const dataset = generateDataset({
	customerCount: config.customerCount,
	minOrdersPerCustomer: config.minOrdersPerCustomer,
	maxOrdersPerCustomer: config.maxOrdersPerCustomer
  });

  const fileName = buildGeneratedFileName();
  const localPath = path.join(config.generatedDir, fileName);
  const s3Key = `${config.s3InputPrefix}${fileName}`;
  const body = JSON.stringify(dataset, null, 2);

  await fs.writeFile(localPath, body, "utf-8");
  await s3Client.send(new PutObjectCommand({
	Bucket: config.s3Bucket,
	Key: s3Key,
	Body: body,
	ContentType: "application/json"
  }));

  const totalAmount = dataset.orders.reduce((sum, order) => Number((sum + Number(order.totalAmount)).toFixed(2)), 0);
  console.log(`[seed] Generated ${dataset.customerCount} customers and ${dataset.orderCount} orders.`);
  console.log(`[seed] Local file: ${localPath}`);
  console.log(`[seed] Uploaded file to s3://${config.s3Bucket}/${s3Key}`);
  console.log(`[seed] Total order amount in uploaded file: ${totalAmount}`);
}

async function showDynamoTotals() {
  const items = await loadActualTotals();
  items.sort((left, right) => Number(right.totalAmount ?? 0) - Number(left.totalAmount ?? 0));
  console.log(`[totals] Loaded ${items.length} customer aggregates from ${config.dynamoTable}.`);
  console.table(items.map((item) => ({
	customerId: item.customerId,
	customerName: item.customerName,
	orderCount: item.orderCount,
	totalAmount: Number(item.totalAmount ?? 0).toFixed(2),
	lastCategory: item.lastCategory,
	updatedAt: item.updatedAt
  })));
}

async function validateTotals() {
  const { fullPath, dataset } = await loadLatestDatasetFile();
  const expected = computeExpectedTotals(dataset);
  const actual = new Map((await loadActualTotals()).map((item) => [item.customerId, item]));

  const mismatches = [];
  for (const [customerId, expectedValue] of expected.entries()) {
	const actualValue = actual.get(customerId);
	if (!actualValue) {
	  mismatches.push(`Missing aggregate for customer ${customerId}`);
	  continue;
	}

	const actualOrderCount = Number(actualValue.orderCount ?? 0);
	const actualTotal = Number(Number(actualValue.totalAmount ?? 0).toFixed(2));
	if (actualOrderCount !== expectedValue.orderCount || actualTotal !== expectedValue.totalAmount) {
	  mismatches.push(
		`Mismatch for ${customerId}: expected orderCount=${expectedValue.orderCount}, totalAmount=${expectedValue.totalAmount}; actual orderCount=${actualOrderCount}, totalAmount=${actualTotal}`
	  );
	}
  }

  if (mismatches.length > 0) {
	mismatches.forEach((mismatch) => console.error(`[validate] ${mismatch}`));
	throw new Error(`Validation failed for dataset ${fullPath}`);
  }

  console.log(`[validate] Validation successful for ${expected.size} customers using file ${fullPath}.`);
}

module.exports = {
  setupPipeline,
  generateAndUploadDataset,
  showDynamoTotals,
  validateTotals
};

