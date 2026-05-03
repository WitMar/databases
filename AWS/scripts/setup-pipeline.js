const { setupPipeline } = require("../src/main");

setupPipeline().catch((error) => {
  console.error("[setup] Pipeline setup failed:", error);
  process.exitCode = 1;
});

