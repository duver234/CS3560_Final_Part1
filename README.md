# Java Assignment Tracker

Plain Java implementation of the assignment-tracker UML. Each class and interface lives in its own source file under `src/main/java/org/example`. JUnit 5 test cases are under `src/test/java/org/example`.

Run the JUnit cases and compile the application with:

```sh
mvn test
```

After compiling, run the demo with `java -cp target/classes org.example.Driver`. In an IDE, run `org.example.Driver` (or `org.example.Main`, which delegates to `Driver`).

Patterns covered: Builder, Command, Observer, Strategy, State, Adapter, and Composite.