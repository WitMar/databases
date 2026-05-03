const { UpdateCommand } = require("@aws-sdk/lib-dynamodb");

const config = require("../../config");
const { createDynamoDocumentClient } = require("../../lib/aws-clients");

const dynamoClient = createDynamoDocumentClient(config.localstackLambdaEndpoint);

exports.handler = async (event) => {
  const records = event.Records ?? [];
  console.log(`[kinesis-to-dynamodb] Received ${records.length} records from Kinesis.`);

  for (const record of records) {
	const payload = JSON.parse(Buffer.from(record.kinesis.data, "base64").toString("utf-8"));
	console.log("[kinesis-to-dynamodb] Processing order:", JSON.stringify(payload));

	await dynamoClient.send(new UpdateCommand({
	  TableName: process.env.DYNAMODB_TABLE || config.dynamoTable,
	  Key: { customerId: payload.customerId },
	  UpdateExpression: "ADD totalAmount :amount, orderCount :one SET customerName = :customerName, customerEmail = :customerEmail, lastOrderId = :lastOrderId, lastCategory = :lastCategory, updatedAt = :updatedAt",
	  ExpressionAttributeValues: {
		":amount": Number(payload.totalAmount),
		":one": 1,
		":customerName": payload.customerName ?? "unknown",
		":customerEmail": payload.customerEmail ?? "unknown@example.com",
		":lastOrderId": payload.orderId,
		":lastCategory": payload.category ?? "unknown",
		":updatedAt": new Date().toISOString()
	  },
	  ReturnValues: "ALL_NEW"
	}));

	console.log(`[kinesis-to-dynamodb] Updated customer ${payload.customerId} with order ${payload.orderId} amount ${payload.totalAmount}.`);
  }

  console.log("[kinesis-to-dynamodb] Finished processing batch.");
  return { status: "ok", processedRecords: records.length };
};

