Candidate: Kisna Goyal | Reg No: 22BCE2367 | Email: kisna2goyal@gmail.com

This project is developed as part of the Bajaj Finserv Health Hiring Qualifier Round using Java and Spring Boot. The application automatically executes the required workflow on startup using the CommandLineRunner interface. It sends a POST request to generate a webhook URL and accessToken, extracts both values from the API response, solves the required SQL Question based on registration number (odd → Question 1), and submits the final SQL query to the webhook using HTTP POST. No REST controllers are used since the assignment mandates that the complete flow must trigger automatically during application startup.

The SQL query identifies the highest salaried employee for each department while excluding salary payments made on the first day of the month. The response received from the webhook confirms successful submission: “Webhook processed successfully”, indicating that the flow and SQL logic are correct and accepted by the evaluation server.

The compiled JAR file is larger than GitHub’s 25MB direct upload limit; therefore, it is hosted under GitHub Releases for public access and evaluation. It can be downloaded from the following link:
https://github.com/kisnagoyal/webhook-sql-solver/releases/download/v1.0/webhook-sql-solvero-0.0.1-SNAPSHOT.jar

The application can be executed using:
java -jar webhook-sql-solvero-0.0.1-SNAPSHOT.jar

Technology stack used: Java 17, Spring Boot 3.x, Maven, RestTemplate for API communication, and H2 database only for internal support. Source code is located under: src/main/java/com/bajaj/challenge/webhook_sql_solvero

All assignment requirements have been successfully completed including automatic startup execution, correct API integration, JWT authorization handling, SQL solution accuracy, and hosting a publicly downloadable JAR. The project is fully ready for evaluation and submission.
