## Detailed description

[Add Text]

## Tasks
* [ ] Describe
* [ ] Tasks
* [ ] With 
	* [ ] Checkboxes 
	* [ ] Duh

## Relevant wireframes

[If wireframes are present, add them]

## Acceptance criteria

```gherkin
  Background:
    Given Students
    | name | email      |  id|
    | Jan  | jan@kdg.be |  1 |
    | Piet | piet@kdg.be|  2 |

    Given Courses
    | name          | id  | credits |
    | Programmeren  | 1   | 6       |
    | Databanken    | 2   | 3       |


    Given CourseSubscriptions
    | studentId | courseId | creditReceived   |
    | 1         | 1        | TRUE             |
    | 1         | 2        | FALSE            |

    Given subscription
    | studentId | year | id |
    | 1         | 2023 | 1  |

    Scenario: Student subscribes to a course
      Given student with id 1 edits subscription with id 1
      When student adds course with id 2
      Then subscription with id 1 has a courseSubscriptions with courseId 2

    Scenario: Student subscribes to a course he already has
        Given student with id 1 edits subscription with id 1
        When student adds course with id 1
        Then subscription with id 1 has a courseSubscriptions with courseId 1
```

## Definition of Ready checklist 

* [ ] All conditions in the Definition of Ready checklist are met. This user story is refined.