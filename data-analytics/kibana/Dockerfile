ARG ELASTIC_VERSION

# https://www.docker.elastic.co/
FROM docker.elastic.co/kibana/kibana:${ELASTIC_VERSION:-8.15.1}

# Copy custom kibana config (no auth required when ES security disabled)
COPY kibana/config/kibana.yml /usr/share/kibana/config/kibana.yml
