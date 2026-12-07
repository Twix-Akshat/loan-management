# Loan Management System
JavaFX + JPA/Hibernate + PostgreSQL

## Prerequisites
- JDK 21, Eclipse, PostgreSQL 16+, Git

## Environment variables
Set DB_USER and DB_PASSWORD (see .env.example). Tests use DB_URL set in pom.xml.

## Create the databases
psql -U postgres, then create user loan_app and the databases loan_management
and loan_management_test. Run db/schema.sql on both.

## Run
mvn javafx:run | mvn test
