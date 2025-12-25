ARG ELASTIC_VERSION

# https://www.docker.elastic.co/
FROM docker.elastic.co/logstash/logstash:${ELASTIC_VERSION:-8.15.1}

# Install RabbitMQ input plugin
RUN bin/logstash-plugin install logstash-input-rabbitmq
