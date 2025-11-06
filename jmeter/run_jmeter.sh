#!/bin/bash
set -e

echo "=== Running JMeter Performance Test ==="

JMETER_BIN=/opt/apache-jmeter-5.5/bin/jmeter     # ✅ 正确路径
TEST_PLAN=jmeter/gomoku_auto_login_logout_single.jmx
RESULT_FILE=jmeter/results/result.jtl
REPORT_DIR=jmeter/results/report

# Clean old results
rm -rf jmeter/results
mkdir -p jmeter/results

# Run JMeter in non-GUI mode
$JMETER_BIN -n -t $TEST_PLAN -l $RESULT_FILE -e -o $REPORT_DIR

echo "✅ JMeter test execution completed"
echo "📊 Report directory generated at: $REPORT_DIR"
