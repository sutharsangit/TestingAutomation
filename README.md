# TestPilot AI

**AI-Powered REST API Testing Platform**

TestPilot AI is a Spring Boot application that uses OpenAPI/Swagger documentation to generate API test cases using an LLM and execute API requests using Java.

## Features

- OpenAPI specification parsing
- API endpoint and parameter extraction
- AI-powered test case generation using Spring AI and OpenRouter
- Structured JSON test cases
- REST API test execution using Java HttpClient
- Expected vs. actual HTTP status validation
- Execution reports with pass, fail, unverified and error counts

## Architecture

1. OpenAPI specification is loaded and parsed.
2. Endpoint information is extracted into Java DTOs.
3. Spring AI sends the extracted information to OpenRouter.
4. The LLM generates structured test cases.
5. Java executes eligible test cases.
6. The application validates HTTP status codes.
7. An execution report is generated.

## Tech Stack

- Java
- Spring Boot
- Spring AI
- OpenRouter
- Maven
- Jackson
- Java HttpClient
- Springdoc OpenAPI

## Configuration

Set your OpenRouter API key as an environment variable:

`OPENROUTER_API_KEY`

Configure `application.properties` to read the key through an environment variable. Never commit API keys.

## Run Locally

```bash
./mvnw spring-boot:run
```

On Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

Application URL: `http://localhost:8081`

Swagger UI: `http://localhost:8081/swagger-ui/index.html`

OpenAPI JSON: `http://localhost:8081/v3/api-docs`

## Current Limitations

- Currently uses a bundled OpenAPI JSON specification.
- API execution is configured for the local demo application.
- Integrated AI generation and execution currently supports eligible concrete GET requests.
- Response validation primarily checks HTTP status codes.
- External Swagger input and configurable target URLs are planned improvements.

## Future Improvements

- Dynamic Swagger URL and JSON/YAML upload
- Configurable API target URL
- More comprehensive HTTP method support
- Request and response schema validation
- Test case review and approval
- Detailed execution reports
