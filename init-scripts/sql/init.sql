CREATE DATABASE keycloak;
CREATE DATABASE kdg;

\connect keycloak;
CREATE USER keycloak_user WITH ENCRYPTED PASSWORD 'password';

CREATE SCHEMA IF NOT EXISTS keycloak_schema AUTHORIZATION keycloak_user;
GRANT ALL ON SCHEMA keycloak_schema TO keycloak_user;

\connect postgres;
CREATE SCHEMA IF NOT EXISTS platform;
CREATE SCHEMA IF NOT EXISTS tictactoe;
CREATE SCHEMA IF NOT EXISTS chess;
CREATE SCHEMA IF NOT EXISTS "anti-corruption-layer";

\connect kdg;
CREATE USER kdg_user WITH ENCRYPTED PASSWORD 'password';
GRANT ALL PRIVILEGES ON DATABASE kdg TO kdg_user;

-- Grant schema privileges
GRANT ALL PRIVILEGES ON SCHEMA public TO kdg_user;
GRANT ALL PRIVILEGES ON ALL TABLES IN SCHEMA public TO kdg_user;
GRANT ALL PRIVILEGES ON ALL SEQUENCES IN SCHEMA public TO kdg_user;

-- Set default privileges for future objects
ALTER DEFAULT PRIVILEGES IN SCHEMA public GRANT ALL PRIVILEGES ON TABLES TO kdg_user;
ALTER DEFAULT PRIVILEGES IN SCHEMA public GRANT ALL PRIVILEGES ON SEQUENCES TO kdg_user;