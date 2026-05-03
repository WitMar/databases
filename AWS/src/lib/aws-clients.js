const { S3Client } = require("@aws-sdk/client-s3");
const { KinesisClient } = require("@aws-sdk/client-kinesis");
const { DynamoDBClient } = require("@aws-sdk/client-dynamodb");
const { LambdaClient } = require("@aws-sdk/client-lambda");
const { DynamoDBDocumentClient } = require("@aws-sdk/lib-dynamodb");

const config = require("../config");

function baseConfig(endpoint = config.localstackEndpoint) {
  return {
    region: config.region,
    endpoint,
    credentials: {
      accessKeyId: config.accessKeyId,
      secretAccessKey: config.secretAccessKey
    }
  };
}

function createS3Client(endpoint) {
  return new S3Client({
    ...baseConfig(endpoint),
    forcePathStyle: true
  });
}

function createKinesisClient(endpoint) {
  return new KinesisClient(baseConfig(endpoint));
}

function createDynamoClient(endpoint) {
  return new DynamoDBClient(baseConfig(endpoint));
}

function createDynamoDocumentClient(endpoint) {
  return DynamoDBDocumentClient.from(createDynamoClient(endpoint), {
    marshallOptions: { removeUndefinedValues: true }
  });
}

function createLambdaClient(endpoint) {
  return new LambdaClient(baseConfig(endpoint));
}

module.exports = {
  createS3Client,
  createKinesisClient,
  createDynamoClient,
  createDynamoDocumentClient,
  createLambdaClient
};

