rm -rf /usr/share/nginx/html/env-config.js
touch /usr/share/nginx/html/env-config.js

echo "window._env_ = {" >> /usr/share/nginx/html/env-config.js

# Read environment variables
echo "  VITE_KC_URL: \"$VITE_KC_URL\"," >> /usr/share/nginx/html/env-config.js
echo "  VITE_KC_REALM: \"$VITE_KC_REALM\"," >> /usr/share/nginx/html/env-config.js
echo "  VITE_KC_CLIENT_ID: \"$VITE_KC_CLIENT_ID\"," >> /usr/share/nginx/html/env-config.js
echo "  VITE_KIBANA_DASHBOARD_ID: \"$VITE_KIBANA_DASHBOARD_ID\"," >> /usr/share/nginx/html/env-config.js
echo "  VITE_KIBANA_BASE_URL: \"$VITE_KIBANA_BASE_URL\"" >> /usr/share/nginx/html/env-config.js

echo "};" >> /usr/share/nginx/html/env-config.js

exec "$@"