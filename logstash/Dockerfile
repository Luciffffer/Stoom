ARG ELASTIC_VERSION

# https://www.docker.elastic.co/
FROM docker.elastic.co/logstash/logstash:${ELASTIC_VERSION:-8.15.1}

# Add your logstash plugins setup here
# Install RabbitMQ input plugin voor RabbitMQ integratie
RUN logstash-plugin install logstash-input-rabbitmq
