ARG ELASTIC_VERSION

# https://www.docker.elastic.co/
FROM docker.elastic.co/logstash/logstash:${ELASTIC_VERSION:-8.15.1}

# Copy pipeline configuration
COPY logstash/pipeline/logstash.conf /usr/share/logstash/pipeline/logstash.conf
