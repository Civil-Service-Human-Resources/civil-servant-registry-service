 # Civil Servant Registry Service

## Purpose

Civil Servant Registry Service, aka 'CSRS' is a Spring Boot based RESTful API for managing user profile & personal data (e.g. name, grade, profession), linking users in line manager relationships, and holding organisation data (e.g. organisational units, parent/child orgs, agency tokens). Profile and org data is stored in MySQL. CSRS is called by LPG-UI and LPG-Management to view, create and update profile and organisation data, and is also called by most other API services to fetch profile data such as a user's line manager or organisation, or organisation relationships.

## Component overview

![C4 Component diagram for CSRS](diagram/csrs-component.png)

See the `diagram/` folder for diagram source in draw.io XML format


## Dependencies

### Build-time

For a complete list of build dependencies check the `pom.xml` file or run `mvn dependency:tree` for the full dependency tree. 

The main source dependencies are:

- Spring Boot 4.1.3 (web, jetty, jersey, security, config)
- Spring Security OAuth2 4.1.3
- Spring Data REST 4.1.3
- Spring Data JPA 4.1.3
- Azure App Insights 2.5
- h2 2.4.240
- Hibernate 9.1.6
- Flyway 12.4.0
- Mysql connector 8.0.33

### Test-time

For a complete list of test dependencies check the `pom.xml` file, under `<!-- Testing -->`. The main test dependencies are:

- Spring Boot Starter Test 4.1.3
- Spring Boot Security Test 7.1.3
- mockito 5.23.0

### Runtime

#### Other LPG Services

- `identity-service` for getting user identity details and creating service tokens to make inter-component requests

#### External integrations

- GOV.UK Notify to inform a user when they have been set as line manager by another user

#### Data Stores

- MySQL <version> for CRUD actions on civil servant profile and organisation data

#### Data migrations

The CSRS application uses Flyway to manage the DB migrations inside its own schema. See the `src/main/resources/db/migration` folder. 

> [!NOTE]
> Note: in-memory H2 DB has a separate migration folder than the deployed target MySQL DB - changes must be made to both in order to run successfully when deployed to the real environments.

## Build, run, test, deploy

> [!NOTE]
> The application requires Java 25 (OpenJDK 25) installed to build and run.

Build the application using Gradle `mvn clean compile`.

Run the project with `mvn spring-boot:run` or import the project into your IDE of choice such as IntelliJ or VS Code use the IDE commands to Run Application.

Run the unit tests using `mvn clean test` or choose individual test classes or packages using your IDE.

The application is packaged as a docker container image and includes an Azure App Insights Java agent for collecting metrics from the app - see `Dockerfile` in the root directory for the container definition.

The application also includes a `azure-pipelines.yml` file to define the *Azure Pipelines* steps to build the app using Maven and then use the output to build and push the Docker image.

Deployment is controlled via the Terraform scripts in the main PaaS repository, with per-environment configuration values referenced there and secrets injected from keybase.

## Configuration

Significant configuration properties are highlighted here. For the full configuration file see `src/main/resources/application.yml`

- `oauth` connection settings for the identity-service used to create auth tokens
- `spring.datasource` connection settings for MySQL database
- `govNotify` credentials and template reference for the GOV.UK client library


## Licenses

CSRS is licensed by the MIT license, see `LICENSE` in the root folder for details. Dependent applications are licensed as according to their respective readme and license files.
