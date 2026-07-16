# Course Recovery System

![Java](https://img.shields.io/badge/Java-8%2B-ED8B00?style=flat-square&logo=openjdk&logoColor=white)
![UI](https://img.shields.io/badge/UI-Java%20Swing-5382A1?style=flat-square)
![Build](https://img.shields.io/badge/Build-Apache%20Ant-A81C7D?style=flat-square&logo=apache-ant&logoColor=white)
![Status](https://img.shields.io/badge/Status-Academic%20Project-2E8B57?style=flat-square)

A desktop application for managing student academic performance and structured course recovery. The Course Recovery System (CRS) brings student records, eligibility checks, recovery planning, reporting, and notifications together in a role-based Java Swing interface.

## Overview

CRS helps academic staff identify students who require support, determine their eligibility for course enrolment, create and track recovery plans, and produce academic performance reports. Students receive a focused view of their own performance and recovery progress, while administrative functions are protected through role-based access control.

The application uses local CSV files for portable data storage and is built as a standard NetBeans/Apache Ant Java project.

## Key Features

- Secure sign-in with role-based navigation and access control
- Four supported roles: Administrator, Academic Officer, Course Administrator, and Student
- User and student account management
- Course and enrolment management
- Eligibility checks based on CGPA and failed-course criteria
- Creation and tracking of course recovery plans and milestones
- Academic performance record management and semester summaries
- Student self-service views for performance and recovery progress
- PDF export for academic reports
- SMTP email configuration and notification tools
- Login activity logging and local CSV data persistence

## Role Access

| Role | Main capabilities |
| --- | --- |
| Administrator | Full system access, including user management and all academic operations |
| Academic Officer | Recovery plans, eligibility checks, performance records, reports, and email tools |
| Course Administrator | Student enrolment, eligibility checks, performance records, reports, and email tools |
| Student | Personal dashboard, academic performance, and recovery-plan progress |

## Technology Stack

- **Language:** Java 8+
- **Desktop UI:** Java Swing and AWT
- **Build system:** Apache Ant / NetBeans
- **Data storage:** CSV files and a binary login log
- **Email:** JavaMail 1.4.7 and JavaBeans Activation Framework
- **Report output:** Programmatically generated PDF reports

## Getting Started

### Prerequisites

- Java Development Kit (JDK) 8 or later
- Apache Ant, or Apache NetBeans with Java SE support
- Git

### Installation

1. Clone the repository:

   ```bash
   git clone https://github.com/omar-main/CRS_App.git
   cd CRS_App
   ```

2. Build the project with Apache Ant:

   ```bash
   ant clean jar
   ```

3. Run the application from the repository root:

   ```bash
   java -jar dist/CRS_App_Final.jar
   ```

Running from the repository root is important because the application reads and updates its CSV data files using paths relative to the current working directory.

### Running with NetBeans

1. Open Apache NetBeans.
2. Select **File → Open Project** and choose this repository.
3. Allow NetBeans to resolve the libraries in `lib/`.
4. Select **Run → Run Project** (or press `F6`).

The application entry point is `crs.gui.MainApp`.

## Data Files

CRS stores application data locally in the following files:

| File | Purpose |
| --- | --- |
| `users.csv` | User accounts, roles, and account status |
| `student_information (1).csv` | Student profiles |
| `course_information-APU-LP-0650.csv` | Course catalogue and capacity data |
| `student_performance_records.csv` | Grades and semester performance records |
| `recovery_plans.csv` | Recovery actions, milestones, and status |
| `login_logs.dat` | Serialized login activity records |

Back up these files before making large changes. Because the application writes directly to them, avoid editing them in another program while CRS is running.

## Email Configuration

Email features are optional. After signing in with a staff account, open the **Email** section and select **Configure SMTP Settings**. Enter the SMTP host, port, account email, and provider-specific password or app password.

SMTP credentials are held for the running application session. Do not commit real credentials or personal production data to the repository.

## Project Structure

```text
CRS_App/
├── src/crs/
│   ├── gui/          # Swing screens, panels, and shared UI styling
│   ├── model/        # Domain models and role definitions
│   └── service/      # Authentication, data, reporting, and email logic
├── lib/              # Runtime dependencies
├── nbproject/        # NetBeans project configuration
├── test/             # Test source directory
├── build.xml         # Apache Ant build configuration
└── *.csv / *.dat     # Local application data
```

## Security and Deployment Notes

This project is intended for educational and demonstration use. Account passwords are hashed with MD5 for compatibility with the current data set; MD5 is not suitable for a production authentication system. Before a real deployment, migrate password storage to a modern adaptive hash such as Argon2, bcrypt, or scrypt, move records to a secured database, remove sample personal data, and manage secrets outside the source tree.

## Contributing

Contributions are welcome. To propose an improvement:

1. Fork the repository.
2. Create a feature branch: `git checkout -b feature/your-feature`.
3. Commit your changes with a clear message.
4. Push the branch and open a pull request.

Please keep changes focused and test the login, role permissions, CSV persistence, and report generation paths affected by your work.

## Author

Developed by Group AL for the Object Oriented Development with Java (092025-LKK) module.

## License

No open-source license has been added to this repository. Unless a license is added, all rights are reserved by the author.
