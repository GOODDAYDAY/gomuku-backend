#!/bin/bash
set -e

echo "=== Running JMeter Performance Tests ==="

JMETER_BIN=$JMETER_HOME/bin/jmeter
TEST_DIR=jmeter
RESULTS_DIR=$TEST_DIR/results

# 需要执行的 JMX 列表，按顺序执行
TEST_PLANS=(
  "auto_login_gpt-move_logout.jmx"
  "auto_login_match_cancel_logout.jmx"
  "gomoku_auto_login_logout_single.jmx"
  "gomoku_play.jmx"
)

# 清理旧结果
rm -rf "$RESULTS_DIR"
mkdir -p "$RESULTS_DIR"

for TEST_PLAN in "${TEST_PLANS[@]}"; do
  NAME=$(basename "$TEST_PLAN" .jmx)   # 例如 auto_login_gpt-move_logout

  RESULT_FILE="$RESULTS_DIR/${NAME}.jtl"
  REPORT_DIR="$RESULTS_DIR/${NAME}_report"

  echo "--------------------------------------------------"
  echo "▶️  Running test: $TEST_PLAN"
  echo "📄 Result file:   $RESULT_FILE"
  echo "📊 Report folder: $REPORT_DIR"
  echo "--------------------------------------------------"

  $JMETER_BIN -n -t "$TEST_DIR/$TEST_PLAN" -l "$RESULT_FILE" -e -o "$REPORT_DIR"

  echo "✅ Finished: $TEST_PLAN"
  echo
done

echo "🎉 All tests completed successfully!"
echo "📂 Check reports under: $RESULTS_DIR"
