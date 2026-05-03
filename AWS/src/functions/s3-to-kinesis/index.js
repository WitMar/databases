const { GetObjectCommand } = require("@aws-sdk/client-s3");
const { PutRecordsCommand } = require("@aws-sdk/client-kinesis");

const config = require("../../config");
const { createS3Client, createKinesisClient } = require("../../lib/aws-clients");

const s3Client = createS3Client(config.localstackLambdaEndpoint);
const kinesisClient = createKinesisClient(config.localstackLambdaEndpoint);

function chunk(list, size) {
  const chunks = [];
  for (let index = 0; index < list.length; index += size) {
	chunks.push(list.slice(index, index + size));
  }
  return chunks;
}

exports.handler = async (event) => {
  console.log("[s3-to-kinesis] Triggered with event:", JSON.stringify(event, null, 2));

  for (const record of event.Records ?? []) {
	const bucket = record.s3.bucket.name;
	const key = decodeURIComponent(record.s3.object.key.replace(/\+/g, " "));
	console.log(`[s3-to-kinesis] Reading dataset from s3://${bucket}/${key}`);

	const response = await s3Client.send(new GetObjectCommand({ Bucket: bucket, Key: key }));
	const rawDataset = await response.Body.transformToString();
	const dataset = JSON.parse(rawDataset);
	const customersById = new Map((dataset.customers ?? []).map((customer) => [customer.customerId, customer]));
	const orders = dataset.orders ?? [];

	console.log(`[s3-to-kinesis] Loaded ${orders.length} orders for ${customersById.size} customers.`);

	const batches = chunk(orders, 500);
	for (const [batchIndex, batch] of batches.entries()) {
	  const result = await kinesisClient.send(new PutRecordsCommand({
		StreamName: process.env.KINESIS_STREAM || config.kinesisStream,
		Records: batch.map((order) => {
		  const customer = customersById.get(order.customerId) ?? {};
		  return {
			PartitionKey: order.customerId,
			Data: Buffer.from(JSON.stringify({
			  sourceFile: key,
			  customerId: order.customerId,
			  customerName: order.customerName ?? customer.name,
			  customerEmail: order.customerEmail ?? customer.email,
			  orderId: order.orderId,
			  description: order.description,
			  category: order.category,
			  quantity: order.quantity,
			  totalAmount: order.totalAmount,
			  orderedAt: order.orderedAt
			}))
		  };
		})
	  }));

	  console.log(`[s3-to-kinesis] Sent batch ${batchIndex + 1}/${batches.length}. Failed records: ${result.FailedRecordCount ?? 0}.`);
	  if ((result.FailedRecordCount ?? 0) > 0) {
		console.error("[s3-to-kinesis] Kinesis partial failure details:", JSON.stringify(result.Records, null, 2));
	  }
	}
  }

  console.log("[s3-to-kinesis] Finished handling S3 event.");
  return { status: "ok" };
};

