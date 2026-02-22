Feature: Failure Handling with TraceID

  Scenario: Capture TraceID on failure
    Given User launches application
    When User performs invalid step
    Then Validate something

  Scenario: Positive flow without Capture TraceID
    Given User launches application
