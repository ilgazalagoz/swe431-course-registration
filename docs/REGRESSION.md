# Regression Test

**Test:** `Member3_CapacityAndDuplicateTest.studentIsWaitlistedWhenCourseIsExactlyFull` (tag `regression`)

## 1. Defect
In `Course.isFull()` the comparison was written as:
```java
return enrolled.size() > capacity;    // DEFECT
```
With capacity 2 and 2 students enrolled, `2 > 2` is false, so the course is reported as "not full"
and a third student is **enrolled above capacity** instead of being waitlisted (violates rule C2).

## 2. Steps to reproduce (do this with git so the history proves it)
1. Change `isFull()` to the defective version above.
   Commit: `Introduce capacity off-by-one defect`
2. Run `mvn test -Dgroups=regression` → **FAILS**
   `expected: <WAITLISTED> but was: <ENROLLED>`
3. Fix it:
   ```java
   return enrolled.size() >= capacity;   // FIX
   ```
   Commit: `Fix capacity off-by-one in Course.isFull`
4. Run `mvn test -Dgroups=regression` → **PASSES**
5. The test stays in the final suite.

## 3. Why this test catches it
It sits exactly on the boundary enrolled count = capacity. A test with an empty course or a course
with many free seats would pass with both versions; only the "exactly full" case tells them apart.

## 4. Result (recorded in git history)
| Step | Commit message | `mvn test -Dgroups=regression` |
|---|---|---|
| Defect | `Introduce capacity off-by-one defect` | FAIL: `expected: <WAITLISTED> but was: <ENROLLED>` |
| Fix | `Fix capacity off-by-one in Course.isFull` | PASS (1 test) |

The exact commits can be listed with `git log --oneline -- src/main/java/edu/swe431/registration/Course.java`.
