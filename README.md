# Selenium + Java + TestNG — OrangeHRM
UI automation practice project against the public
[OrangeHRM demo](https://opensource-demo.orangehrmlive.com/) (Admin / admin123).
## What it covers
Login (valid, invalid, empty validation), dashboard widget check, PIM employee
list, and logout — 6 TestNG tests. Scenarios: [TEST_CASES.md](TEST_CASES.md).
## Tech
Java 17 · Selenium WebDriver 4.21 · TestNG 7.10 · Maven · Page Object Model.
Selenium Manager resolves ChromeDriver automatically.
## Run
```bash
mvn test                      # headless Chrome
mvn test -Dheadless=false     # watch it run
```
## About
Practice project by Mahmod Yasser Agamy — Manual/API QA Engineer (3+ years, ISTQB
Foundation) transitioning into test automation. Public demo site; not production work.
