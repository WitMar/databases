const { generateAndUploadDataset } = require("../src/main");

generateAndUploadDataset().catch((error) => {
  console.error("[seed] Dataset generation or upload failed:", error);
  process.exitCode = 1;
});

