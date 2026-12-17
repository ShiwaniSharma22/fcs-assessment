# Questions

Here we have 3 questions related to the code base for you to answer. It is not about right or wrong, but more about what's the reasoning behind your decisions.

1. In this code base, we have some different implementation strategies when it comes to database access layer and manipulation. If you would maintain this code base, would you refactor any of those? Why?

**Answer:**
```txt
I would prefer using the repository pattern consistently for database access. It keeps database operations separate from business logic, making the code easier to maintain, test and extend.

We have already applied this separation in the Store module. I would gradually apply the same approach to other modules where needed.

I would also ensure that database transactions are handled consistently, especially when an operation involves multiple changes.
```
----
2. When it comes to API spec and endpoints handlers, we have an Open API yaml file for the `Warehouse` API from which we generate code, but for the other endpoints - `Product` and `Store` - we just coded directly everything. What would be your thoughts about what are the pros and cons of each approach and what would be your choice?

**Answer:**
```txt
I would generally prefer an OpenAPI-first approach, especially for APIs consumed by other systems or teams. It provides a clear API contract, keeps documentation up to date and allows us to generate code.

For smaller internal APIs, manually implementing endpoints is also reasonable and can be simpler.

For this project, I would choose OpenAPI-first if all three APIs are integration points. Otherwise, I would avoid adding unnecessary complexity and use code-first for the simpler internal APIs, while ensuring proper API documentation is available.
```
----
3. Given the need to balance thorough testing with time and resource constraints, how would you prioritize and implement tests for this project? Which types of tests would you focus on, and how would you ensure test coverage remains effective over time?

**Answer:**
```txt
I would focus on three levels of testing:

- **Unit tests:** Test business logic, validations and edge cases. These are fast and should cover the most important business rules.
- **Integration tests:** Verify that APIs, services, repositories and database operations work correctly together.
- **End-to-end tests:** Cover a few important business workflows from API request to database.

I would automate test execution in the CI pipeline, use JaCoCo to monitor coverage and add regression tests whenever bugs are fixed.

My priority would be testing critical business functionality rather than simply trying to achieve a high code coverage percentage.
```