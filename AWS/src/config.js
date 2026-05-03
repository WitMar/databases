const path = require("node:path");

const awsRoot = path.resolve(__dirname, "..");

function getEnv(name, fallback) {
  return process.env[name] && process.env[name].trim() ? process.env[name].trim() : fallback;
}

const config = {
  awsRoot,
  distDir: path.join(awsRoot, "dist"),
  generatedDir: path.join(awsRoot, "generated"),
  region: getEnv("AWS_REGION", "us-east-1"),
  accessKeyId: getEnv("AWS_ACCESS_KEY_ID", "test"),
  secretAccessKey: getEnv("AWS_SECRET_ACCESS_KEY", "test"),
  localstackEndpoint: getEnv("LOCALSTACK_ENDPOINT", "http://localhost:4566"),
  localstackLambdaEndpoint: getEnv("LOCALSTACK_LAMBDA_ENDPOINT", "http://localstack:4566"),
  s3Bucket: getEnv("S3_BUCKET", "orders-data-bucket"),
  s3InputPrefix: getEnv("S3_INPUT_PREFIX", "incoming/"),
  kinesisStream: getEnv("KINESIS_STREAM", "orders-stream"),
  dynamoTable: getEnv("DYNAMODB_TABLE", "customer-order-totals"),
  s3TriggerLambdaName: getEnv("S3_TRIGGER_LAMBDA", "s3-orders-to-kinesis"),
  kinesisConsumerLambdaName: getEnv("KINESIS_CONSUMER_LAMBDA", "kinesis-orders-to-dynamodb"),
  lambdaRoleArn: getEnv("LAMBDA_ROLE_ARN", "arn:aws:iam::000000000000:role/localstack-lambda-role"),
  lambdaRuntime: getEnv("LAMBDA_RUNTIME", "nodejs20.x"),
  customerCount: Number(getEnv("CUSTOMER_COUNT", "12")),
  minOrdersPerCustomer: Number(getEnv("MIN_ORDERS_PER_CUSTOMER", "3")),
  maxOrdersPerCustomer: Number(getEnv("MAX_ORDERS_PER_CUSTOMER", "7"))
};

module.exports = config;
