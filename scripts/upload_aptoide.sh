#!/bin/bash

# Configuration
# Run with APTOIDE_API_KEY environment variable set
# Example: APTOIDE_API_KEY="your_key" ./scripts/upload_aptoide.sh path/to/app-release.apk

API_KEY="${APTOIDE_API_KEY:-43eb52d9-0e18-4eca-8c57-46322a8c4bc5}"
APK_PATH="$1"

# ANSI Colors
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

echo -e "${YELLOW}Starting Aptoide Upload Process...${NC}"

# Check for API Key
if [ -z "$API_KEY" ]; then
    echo -e "${RED}Error: APTOIDE_API_KEY is not set.${NC}"
    echo "Please export APTOIDE_API_KEY='your_api_key' or check the script defaults."
    exit 1
fi

# Check if APK path is provided, otherwise try to find it
if [ -z "$APK_PATH" ]; then
    echo -e "${YELLOW}No APK path provided. Searching for release APK...${NC}"
    # Try to find standard release APK in app/build/outputs/apk/release
    FOUND_APK=$(find ./app/build/outputs/apk/release -name "*.apk" | head -n 1)
    
    if [ -n "$FOUND_APK" ]; then
        APK_PATH="$FOUND_APK"
        echo -e "${GREEN}Found APK: $APK_PATH${NC}"
    else
        echo -e "${RED}Error: Could not find a release APK automatically.${NC}"
        echo "Usage: ./scripts/upload_aptoide.sh <path_to_apk>"
        exit 1
    fi
fi

# Verify file exists
if [ ! -f "$APK_PATH" ]; then
    echo -e "${RED}Error: APK file not found at $APK_PATH${NC}"
    exit 1
fi

echo -e "${YELLOW}Uploading $APK_PATH to Aptoide...${NC}"

# Perform Upload
HTTP_response=$(curl --silent --write-out "HTTPSTATUS:%{http_code}" \
    --request POST \
    --url https://uploader.catappult.io/api \
    --header "Api-Key: $API_KEY" \
    --form "file=@$APK_PATH")

# Extract Body and Status
HTTP_BODY=$(echo "$HTTP_response" | sed -e 's/HTTPSTATUS\:.*//g')
HTTP_STATUS=$(echo "$HTTP_response" | tr -d '\n' | sed -e 's/.*HTTPSTATUS://')

if [ "$HTTP_STATUS" -eq 200 ]; then
    echo -e "${GREEN}Upload Successful!${NC}"
    echo "Response: $HTTP_BODY"
    
    # Parse status from JSON if possible (requires jq, but we'll just show body)
    STATUS=$(echo "$HTTP_BODY" | grep -o '"status":"[^"]*"' | cut -d'"' -f4)
    if [ "$STATUS" == "OK" ]; then
        echo -e "${GREEN}Status: OK${NC}"
    else
        echo -e "${YELLOW}Check response for details.${NC}"
    fi
else
    echo -e "${RED}Upload Failed with Status $HTTP_STATUS${NC}"
    echo "Response: $HTTP_BODY"
    exit 1
fi
