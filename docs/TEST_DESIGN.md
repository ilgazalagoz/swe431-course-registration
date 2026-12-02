# Test Design

## 1. Business rules (the specification our expected results are based on)

| ID | Rule |
|----|------|
| V1 | A student ID is exactly 8 ASCII digits and does not start with 0. |
| V2 | A course code is exactly 3 uppercase letters followed by 3 digits (e.g. `SWE431`). |
| V3 | Malformed IDs/codes passed to `enroll` or `withdraw` throw `InvalidStudentIdException` / `InvalidCourseCodeException`. |
| E1 | Only active students may enroll. |
| E2 | A student must have completed **all** prerequisites of the course. |
| E3 | A student may be enrolled in at most **6** courses at once (waitlist places do not count). |
| E4 | Eligibility checks are applied in the order E1 → E2 → E3. |
| C1 | Course capacity is at least 1; waitlist capacity is at least 0. |
| C2 | A course is full when enrolled count = capacity. |
| C3 | A student who is already enrolled or waitlisted in a course gets `REJECTED_DUPLICATE`. |
| W1 | An enrolled student who withdraws frees one seat. |
| W2 | A waitlisted student who withdraws is removed from the waitlist; nobody is promoted. |
| W3 | Withdrawing from a course the student is not in throws `NotEnrolledException`. |
| L1 | If the course is full, an eligible student is added to the end of the waitlist (FIFO). |
| L2 | If the waitlist is also full, the result is `REJECTED_WAITLIST_FULL`. |
| L3 | When a seat is freed, the first **eligible** waitlisted student is promoted; ineligible students are skipped and keep their place. |

## 2. Equivalence classes and boundary values

### Member 1 – Student ID
| Class | Example | Expected |
|-------|---------|----------|
| Valid, lower boundary | `10000000` | valid |
| Valid, upper boundary | `99999999` | valid |
| Length 7 (boundary − 1) | `1234567` | invalid |
| Length 9 (boundary + 1) | `123456789` | invalid |
| Leading zero | `01234567` | invalid |
| Non-digit character | `1234567a` | invalid |
| null | `null` | invalid |
| Char just below `'0'` (ASCII `'/'`) | `1234567/` | invalid |
| Char just above `'9'` (ASCII `':'`) | `1234567:` | invalid |

### Member 1 – Course code
| Class | Example | Expected |
|-------|---------|----------|
| Valid, lower boundary | `ABC000` | valid |
| Valid, upper boundary | `ZZZ999` | valid |
| null | `null` | invalid |
| Lowercase letters | `swe431` | invalid |
| 2 letters (boundary − 1) | `SW431` | invalid |
| 4 letters (boundary + 1) | `SWEE431` | invalid |
| 2 digits (boundary − 1) | `SWE43` | invalid |
| 4 digits (boundary + 1) | `SWE4310` | invalid |
| Letter in digit part | `SWE4A1` | invalid |

### Member 2 – Course limit (MAX = 6)
| Courses already enrolled | Expected |
|---|---|
| 0 | ELIGIBLE |
| 5 (boundary − 1) | ELIGIBLE |
| 6 (boundary) | COURSE_LIMIT_REACHED |

### Member 2 – Prerequisites and eligibility
| Scenario | Expected |
|---|---|
| Course has 2 prerequisites, student completed only 1 | MISSING_PREREQUISITE |
| Student is inactive and has missing prerequisites | INACTIVE_STUDENT |
### Member 3 – Capacity (capacity = 2)
| Already enrolled | Expected for next student |
|---|---|
| 1 (capacity − 1) | ENROLLED |
| 2 (= capacity) | WAITLISTED |

### Member 4 – Withdrawal (capacity = 1)
| Scenario / State | Expected promotion | Expected state / Rule |
|---|---|---|
| Enrolled student withdraws (empty waitlist) | `Optional.empty()` | Seat freed (`enrolledCount = 0`, `availableSeats = 1`) — W1 |
| Waitlisted student withdraws | `Optional.empty()` | Removed from waitlist; enrolled student keeps seat — W2 |
| Student not enrolled / not waitlisted | throws `NotEnrolledException` | State unchanged (`enrolledCount = 0`) — W3 |
| Enrolled student withdraws with waitlisted students | `Optional.of(firstEligible)` | FIFO promotion; inactive waitlist head skipped & keeps place — W1, L3 |

### Member 5 – Waitlist and promotion (capacity = 1, waitlist capacity = 3)
| Scenario / State | Expected result | Expected state / Rule |
|---|---|---|
| Enrolled student withdraws, 2 eligible students waiting | `Optional.of(first in line)` | First is enrolled; second stays on the waitlist — L3 |
| Enrolled student withdraws, first in line is inactive | `Optional.of(second in line)` | Inactive student is skipped and keeps their place — L3, E1 |
| New request when 3 students are waiting (waitlist boundary) | `REJECTED_WAITLIST_FULL` | Waitlist size stays 3; new student is not added to the course — L2 |
| Enrolled student withdraws, 0 students waiting (waitlist boundary) | `Optional.empty()` | Withdrawn student is no longer enrolled; `availableSeats = 1` — W1 |


## 3. Enrollment decision table

Target course: capacity 1, waitlist capacity 1, prerequisite `SWE201`.
Implemented in `Member2_EligibilityTest.enrollmentDecisionTable`.

| Condition / Action | R1 | R2 | R3 | R4 | R5 | R6 |
|---|---|---|---|---|---|---|
| C1 Student active | F | T | T | T | T | T |
| C2 Prerequisites completed | – | F | T | T | T | T |
| C3 Enrolled courses < 6 | – | – | F | T | T | T |
| C4 Seat available | – | – | – | T | F | F |
| C5 Waitlist space | – | – | – | – | T | F |
| **REJECTED_NOT_ELIGIBLE** | X | X | X | | | |
| **ENROLLED** | | | | X | | |
| **WAITLISTED** | | | | | X | |
| **REJECTED_WAITLIST_FULL** | | | | | | X |

"–" = don't care. In the test, don't-care conditions are set to their "favourable" value so that
the rule really tests the condition that decides the outcome.

## 4. Control-flow graph – `RegistrationService.enroll()`

```
            (1) start
             |
        [D1] ID valid? ---- F ----> (T1) throw InvalidStudentIdException
             | T
        [D2] code valid? -- F ----> (T2) throw InvalidCourseCodeException
             | T
            (3) look up student & course
             |
        [D3] already in course? -- T --> (R1) return REJECTED_DUPLICATE
             | F
        [D4] not eligible? ------- T --> (R2) return REJECTED_NOT_ELIGIBLE
             | F
        [D5] seat free? ---------- T --> (R3) add to enrolled, return ENROLLED
             | F
        [D6] waitlist space? ----- T --> (R4) add to waitlist, return WAITLISTED
             | F
            (R5) return REJECTED_WAITLIST_FULL
             |
           (exit)  <- all T/R nodes also lead here
```

**Cyclomatic complexity:** V(G) = number of decisions + 1 = 6 + 1 = **7** → 7 independent basis paths.

| Path | Route | Feasible? | Test |
|------|-------|-----------|------|
| P1 | D1=F → T1 | yes | `Member1.enrollWithMalformedStudentIdThrowsAndChangesNoState` |
| P2 | D1=T, D2=F → T2 | yes | `Member1.enrollWithMalformedCourseCodeThrowsAndChangesNoState` |
| P3 | D1..D2=T, D3=T → R1 | yes | `Member3.enrollingTwiceInSameCourseIsRejectedAndStateUnchanged` |
| P4 | …, D3=F, D4=T → R2 | yes | `Member2.enrollmentDecisionTable` [R1, R2, R3] |
| P5 | …, D4=F, D5=T → R3 | yes | `Member2.enrollmentDecisionTable` [R4], `Member3.lastFreeSeatIsGivenToStudent` |
| P6 | …, D5=F, D6=T → R4 | yes | `Member2.enrollmentDecisionTable` [R5], `Member3.studentIsWaitlistedWhenCourseIsExactlyFull` |
| P7 | …, D6=F → R5 | yes | `Member2.enrollmentDecisionTable` [R6], `Member5.requestWhenWaitlistIsFullIsRejected` |

Note: the lookups in node (3) can also throw `EntityNotFoundException` (well-formed but unknown ID).
This edge is inside `getStudent`/`getCourse`, so it is not a decision of `enroll()` itself.

## 5. Control-flow graph – `RegistrationService.promoteFromWaitlist()`

```
            (1) start
             |
        [D1] course full? ------------- T --> (R1) return empty
             | F
   +--> [D2] another waitlisted student? -- F --> (R2) return empty
   |         | T
   +-- F [D3] student eligible?
             | T
            (R3) remove from waitlist, add to enrolled, return the student
             |
           (exit)  <- all R nodes lead here
```

**Cyclomatic complexity:** V(G) = number of decisions + 1 = 3 + 1 = **4** → 4 independent basis paths.
Check: V(G) = E − N + 2 = 9 − 7 + 2 = **4** (nodes D1, D2, D3, R1, R2, R3, exit).

| Path | Route | Feasible? | Test |
|------|-------|-----------|------|
| B1 | D1=T → R1 | only by a direct call | `Member5.noPromotionWhenCourseIsStillFull` |
| B2 | D1=F, D2=F → R2 | yes (empty waitlist) | `Member5.withdrawalWithEmptyWaitlistLeavesSeatFree` |
| B3 | D1=F, D2=T, D3=T → R3 | yes | `Member5.firstWaitlistedStudentIsPromotedAfterWithdrawal` |
| B4 | D1=F, D2=T, D3=F, D2=F → R2 | yes | `Member5.nobodyIsPromotedWhenNoWaitlistedStudentIsEligible` |

Note: B1 cannot happen through `withdraw()`, which removes an enrolled student (freeing a seat) before
it calls this method. The method is package-private, so the test in the same package calls it directly.

## 6. Test inventory

| Member | Test method | Technique | Rule(s) |
|---|---|---|---|
| 1 | `validStudentIdsAreAccepted` | parameterized, boundary | V1 |
| 1 | `invalidStudentIdsAreRejected` | parameterized, boundary (incl. ASCII `'/'`, `':'`), invalid | V1 |
| 1 | `courseCodeFormat` | parameterized, equivalence classes, boundary | V2 |
| 1 | `enrollWithMalformedStudentIdThrowsAndChangesNoState` | basis path P1, exception, state check | V1, V3 |
| 1 | `enrollWithMalformedCourseCodeThrowsAndChangesNoState` | basis path P2, exception, state check | V2, V3 |
| 2 | `enrollmentDecisionTable` | decision table | E1–E3, C2, L1, L2 |
| 2 | `courseLimitBoundary` | boundary | E3 |
| 2 | `multiplePrerequisitesRequireAllToBeCompleted` | equivalence class | E2 |
| 2 | `inactiveStudentIsRejectedBeforePrerequisiteCheck` | rule ordering | E1, E2, E4 |
| 3 | `lastFreeSeatIsGivenToStudent` | boundary | C2 |
| 3 | `studentIsWaitlistedWhenCourseIsExactlyFull` | boundary, **regression** | C2, L1 |
| 3 | `enrollingTwiceInSameCourseIsRejectedAndStateUnchanged` | equivalence class (enrolled), state check | C3 |
| 3 | `waitlistedStudentEnrollingAgainIsRejectedAndWaitlistUnchanged` | equivalence class (waitlisted), state check | C3 |
| 3 | `courseWithMinimumCapacityAcceptsExactlyOneStudent` | boundary (capacity = 1) | C1, C2 |
| 3 | `courseWithZeroCapacityIsRejected` | boundary (capacity = 0), exception | C1 |
| 4 | `withdrawingEnrolledStudentFreesTheSeat` | equivalence class (enrolled), state check | W1 |
| 4 | `withdrawingWhenNotEnrolledThrowsException` | exception assertion, invalid | W3 |
| 4 | `withdrawingPromotesWaitlistedStudent` | state check | W1, L3 |
| 4 | `withdrawingWaitlistedStudentRemovesThemFromWaitlist` | equivalence class (waitlisted), state check | W2 |
| 4 | `onlyFirstWaitlistedStudentIsPromoted` | boundary (waitlist size = 2, 1 seat freed) | W1, L3 |
| 4 | `ineligibleWaitlistHeadIsSkippedAndKeepsItsPlace` | boundary (inactive waitlist head), state check | W1, L3, E1 |
| 5 | `firstWaitlistedStudentIsPromotedAfterWithdrawal` | state check | L3 |
| 5 | `ineligibleWaitlistedStudentIsSkipped` | state check | L3, E1 |
| 5 | `requestWhenWaitlistIsFullIsRejected` | boundary (waitlist size = 3), state check | L2 |
| 5 | `withdrawalWithEmptyWaitlistLeavesSeatFree` | boundary (waitlist size = 0), basis path B2, state check | W1 |
| 5 | `noPromotionWhenCourseIsStillFull` | basis path B1, state check | C2, L3 |
| 5 | `nobodyIsPromotedWhenNoWaitlistedStudentIsEligible` | basis path B4, state check | L3, E1 |
