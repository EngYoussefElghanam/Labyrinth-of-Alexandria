# Integration compilation fix

- Maven explicitly registers Lombok as an annotation processor using the Spring Boot parent's managed Lombok version. This is a shared build configuration change for Student 3 to review.
- Extracted the existing HUD snapshot record into its own public file without changing its fields or the projector's snapshot behavior. The facade already imports that exact type.
- Added provisional `MazeSummary` and `StartGameCommand` records only because the current facade references missing types. Their proposed fields are not an agreed API. Student 1 and Student 3 must finalize them, including mapping the existing `MazeSummaryDto` catalogue and choosing start-game defaults. No facade, maze loading or REST functionality is implemented by this fix.
- Extended HUD test to check the public snapshot contract.
- Run `cd server && mvn clean test` with Java 25, then `mvn verify`. Full Java 25/Maven verification is pending; the patch is checked against the uploaded repository.
