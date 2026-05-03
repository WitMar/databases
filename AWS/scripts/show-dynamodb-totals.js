const { showDynamoTotals } = require("../src/main");

showDynamoTotals().catch((error) => {
  console.error("[totals] Failed to read DynamoDB totals:", error);
  process.exitCode = 1;
});

