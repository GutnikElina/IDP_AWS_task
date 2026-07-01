#!/bin/bash
set -euo pipefail

BUCKET_NAME="${S3_BUCKET_NAME:-image-bucket}"

echo "Creating S3 bucket: ${BUCKET_NAME}"
if awslocal s3api head-bucket --bucket "${BUCKET_NAME}" 2>/dev/null; then
  echo "Bucket already exists"
else
  awslocal s3 mb "s3://${BUCKET_NAME}"
fi
