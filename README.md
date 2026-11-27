# Book Loan Testing Lab

I used this small Java web application to practice manual and automated QA testing. The application lets users borrow and return books, view available copies, and track active loans.

## Testing I Practiced

| Testing type | What I tested |
| --- | --- |
| Functional testing | I verified that users can borrow and return books, that the catalog updates correctly, and that borrowing is blocked when no copies are available. |
| Regression testing | After increasing the maximum loan period from 14 to 21 days, I reran the existing Selenium tests to verify that borrowing, availability checks, and returning books still worked. |
| Exploratory testing | I borrowed two copies of *The Hobbit* for different periods, returned one, and checked that the other loan remained active. After seeing that a copy was available again, I borrowed it for 21 days and checked both active loans and the catalog. |

## Test Artifacts

- [`manual-tests/`](manual-tests/) — Manual test cases with expected and actual results, plus exploratory testing notes.
- [`BookLoanTest.java`](src/test/java/BookLoanTest.java) — Automated functional tests written in Java with Selenium WebDriver and JUnit 5.

## How to Run

1. Open the Maven project in IntelliJ IDEA and run `BookLoanApp`.
2. Open `http://127.0.0.1:8086` in Chrome to try the app manually.
3. For the Selenium tests, start with one available copy of *Dune*. Keep the app running and run TC-01, TC-02, and TC-03 individually in that order. The tests share the application's loan state.
