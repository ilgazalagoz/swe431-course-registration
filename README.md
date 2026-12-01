# SWE431 – Course Registration System (JUnit 5 Group Project)

A small course registration system in Java, verified with JUnit 5.

## Requirements
- Java 17 or newer
- Maven 3.8+

## Run the tests
```bash
mvn clean test
```
The JaCoCo coverage report is generated automatically during `mvn test`:
```
target/site/jacoco/index.html
```
Run only the regression test:
```bash
mvn test -Dgroups=regression
```
Run one member's tests:
```bash
mvn test -Dtest=Member3_CapacityAndDuplicateTest
```

## Project structure
```
src/main/java/edu/swe431/registration/
    Validator.java            ID and course code format rules
    Student.java, Course.java domain model
    RegistrationService.java  enroll / withdraw / eligibility / waitlist promotion
    exception/                domain exceptions
src/test/java/edu/swe431/registration/
    Member1_ValidationTest.java
    Member2_EligibilityTest.java
    Member3_CapacityAndDuplicateTest.java
    Member4_WithdrawalTest.java
    Member5_WaitlistTest.java
docs/
    TEST_DESIGN.md            rules, boundary values, decision table, CFG and basis paths
    REGRESSION.md             defect -> failing test -> fix -> passing test
    CONTRIBUTIONS.md          what each member did
```

## Group members
| # | Name              | Area |
|---|-------------------|------|
| 1 |                   | Student ID and course code validation |
| 2 | Ecrin Erez        | Enrollment eligibility and prerequisites |
| 3 | Mehmet Ali Öztürk | Course capacity and duplicate enrollment |
| 4 | Ecem Ayşe Çinar   | Course withdrawal |
| 5 | Youssef Sidky     | Waitlist and promotion |
