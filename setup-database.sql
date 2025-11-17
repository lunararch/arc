-- Game Catalog Database Setup Script
-- Run this script to set up the PostgreSQL database for the Arc platform

-- Create database
CREATE DATABASE arc_platform;

-- Connect to the database
\c arc_platform;

-- Create user (optional if using default postgres user)
CREATE USER arc_user WITH PASSWORD 'arc_password';

-- Grant privileges
GRANT ALL PRIVILEGES ON DATABASE arc_platform TO arc_user;
GRANT ALL PRIVILEGES ON ALL TABLES IN SCHEMA public TO arc_user;
GRANT ALL PRIVILEGES ON ALL SEQUENCES IN SCHEMA public TO arc_user;

-- Tables will be automatically created by Hibernate on first run
-- with spring.jpa.hibernate.ddl-auto=update

-- Verify setup
SELECT current_database();
