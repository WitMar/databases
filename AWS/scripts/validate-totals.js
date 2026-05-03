const { validateTotals } = require("../src/main");

validateTotals().catch((error) => {
  console.error("[validate] Validation failed:", error);
  process.exitCode = 1;
});

