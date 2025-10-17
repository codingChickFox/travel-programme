#!/bin/sh
# Generate env-config.js with runtime environment variables

# Default values
REACT_APP_API_URL=${REACT_APP_API_URL:-http://localhost:8081/api}

cat > /usr/share/nginx/html/env-config.js << EOF
window._env_ = {
  REACT_APP_API_URL: "${REACT_APP_API_URL}"
};
EOF

echo "Environment configuration generated:"
cat /usr/share/nginx/html/env-config.js
