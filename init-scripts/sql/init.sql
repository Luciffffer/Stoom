CREATE DATABASE keycloak;
\connect keycloak;
CREATE USER keycloak_user WITH ENCRYPTED PASSWORD 'password';

CREATE SCHEMA IF NOT EXISTS keycloak_schema AUTHORIZATION keycloak_user;
GRANT ALL ON SCHEMA keycloak_schema TO keycloak_user;

\connect postgres;
CREATE SCHEMA IF NOT EXISTS platform AUTHORIZATION postgres;
GRANT ALL ON SCHEMA platform TO postgres;