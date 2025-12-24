FROM python:3.11-slim

RUN pip install --no-cache-dir requests

# Kopieer alles wat nodig is (build context = data-analytics/)
COPY init/init-elk-stack.py /init-elk-stack.py
COPY elasticsearch/ingest_pipelines /usr/share/elasticsearch/ingest_pipelines
COPY elasticsearch/transforms /usr/share/elasticsearch/transforms
COPY kibana/saved_objects /usr/share/kibana/saved_objects

ENV ELASTICSEARCH_HOST=http://elasticsearch:9200
ENV KIBANA_HOST=http://kibana:5601

CMD ["python", "/init-elk-stack.py"]
