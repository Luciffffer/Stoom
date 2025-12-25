FROM python:3.11-slim

# Install dependencies for both init and generator
RUN pip install --no-cache-dir requests pika

# Copy init scripts and configs (build context = data-analytics/)
COPY init/init-elk-stack.py /init-elk-stack.py
COPY elasticsearch/ingest_pipelines /usr/share/elasticsearch/ingest_pipelines
COPY elasticsearch/transforms /usr/share/elasticsearch/transforms
COPY kibana/saved_objects /usr/share/kibana/saved_objects

# Copy generator script
COPY generate_test_data.py /generate_test_data.py

# Environment variables
ENV ELASTICSEARCH_HOST=http://elasticsearch:9200
ENV KIBANA_HOST=http://kibana:5601
ENV RABBIT_HOST=rabbitmq
ENV RABBIT_PORT=5672
ENV RABBIT_USER=user
ENV RABBIT_PASSWORD=password
ENV RUN_GENERATOR=false

# Run init script, then optionally run generator
CMD python /init-elk-stack.py && \
    if [ "$RUN_GENERATOR" = "true" ]; then \
        echo "[init] Starting data generator..."; \
        python /generate_test_data.py; \
    else \
        echo "[init] Skipping data generator (RUN_GENERATOR=false)"; \
    fi
