# BriefReady

**Turn vague project requests into clear, structured project briefs.**

BriefReady is a Java-based web application designed to help freelancers, clients, and development teams convert informal project descriptions into organized project briefs.

## Features

- **Requirement Analysis:** Identifies confirmed and unclear requirements.
- **Missing Information Detection:** Highlights important details that need clarification.
- **Deliverables Checklist:** Organizes expected project deliverables.
- **Clarification Questions:** Generates questions to resolve ambiguity.
- **Completeness Score:** Provides an indication of brief completeness.
- **Scope Risk Detection:** Highlights potential project risks.
- **Editable Results:** Allows users to refine generated briefs.
- **Copy and PDF Export:** Makes it easier to share project briefs.

## Technology Stack

- **Backend:** Java, Spring Boot
- **Frontend:** HTML, CSS, JavaScript
- **Build Tool:** Maven

## Getting Started

### Prerequisites

- Java 21 or later
- Git

### Run Locally

1. Clone the repository:

   ```bash
   git clone https://github.com/Raj-12-Raj/BriefReady.git
   ```

2. Open the project folder:

   ```bash
   cd BriefReady/backend
   ```

3. Start the application:

   ```powershell
   .\mvnw.cmd spring-boot:run
   ```

4. Open your browser:

   http://localhost:8085/

## Project Structure

```text
BriefReady/
├── backend/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/
│   │   │   └── resources/
│   │   │       └── static/
│   │   │           └── index.html
│   │   └── test/
│   ├── pom.xml
│   └── mvnw
└── README.md
```

## Project Objective

The objective of BriefReady is to reduce misunderstandings between clients and developers by identifying unclear requirements, missing project information, and potential scope risks before development begins.

## Future Enhancements

- Advanced semantic requirement analysis.
- Improved scope risk and completeness analysis.
- Version comparison for tracking requirement changes.

## Author

**RAJ CHAVAN**

GitHub: https://github.com/Raj-12-Raj

---

*Developed as a hackathon project.*
