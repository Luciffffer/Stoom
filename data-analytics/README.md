# Analytics Platform - Deliverables

Complete deliverables documentatie met links naar alle vereiste componenten.

## ✅ Deliverables Overzicht

### 1. Configuraties
- **Logstash Pipeline**: logstash/pipeline/logstash.conf
- **Dashboard Exports**: kibana/saved_objects/dashboard/
- **Transform Exports**: elasticsearch/transforms/
- **Ingest Pipelines**: elasticsearch/ingest_pipelines/

### 2. Deployment Scripts  
- **CI/CD Pipeline**: .gitlab-ci.yml
- **Docker Compose**: compose.test.yml
- **Dockerfiles**: elasticsearch/, kibana/, logstash/, init/
- **Init Script**: init/init-elk-stack.py

### 3. Data Generator
- **Script**: generate_test_data.py
- Dit is zowel event data als test data. Want deze data wordt gegenereerd + naar rabbitmq verstuurd
- 
### 5. Screenshots
- **Mockups**: kibana/saved_objects/dashboard/mockup/
- **Kibana Screenshots**: kibana/saved_objects/dashboard/screenshots-kibana


