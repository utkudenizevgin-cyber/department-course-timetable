# Department Course Timetable Management System — Team 5

**Course:** SENG 271 | **University:** Çankaya University.

**Repository:** https://github.com/utkudenizevgin-cyber/department-course-timetable

## Project Presentation Video

[Watch our project presentation video on Google Drive](https://drive.google.com/file/d/16wsHRoYiF6EtF2o3UHuJ4US500PQO1bp/view?usp=drivesdk)

## Team
| Member | GitHub | Role for proposed initial upload |
| --- | --- | --- |
| Utku Deniz Evgin | @utkudenizevgin-cyber | Member A: repository, initial Java menu and requirements draft |
| Elif Eda Arseven | @arsvn-creator | Member B: README, review, design draft and selected Java classes |

These responsibilities are a suggested plan , **not a record of completed commits**.

## Runtime and scope
A standalone Java console project. Select a common **JDK 21 or JDK 25** before code-v1 submission. The current source tree contains a runnable console **skeleton**, not a functional scheduler. Load/generation/save actions are explicitly unimplemented. `Timetable.hasConflict` contains a basic overlap check; the full HC-01–HC-09 checker is not yet implemented.

## Compile and run
In the repository root:
```sh
javac -d out src/*.java
java -cp out Main
```
Try `1` (not implemented) then `0` (exit). Each member must run locally and record actual verification.

## Documents
- `docs/requirements/SRS-v1.pdf` and `SRS-v2.pdf`
- `docs/design/SDD-v1.pdf` and `SDD-v2.pdf`
- `docs/checkpoints/Checkpoint-1-Report.pdf`
- `docs/team-agreement.md`

## Code versions
`code-v1` Git tag and GitHub Release **have not been created** in this package. Create them only after both members review, push, and test.

## AI-use declaration
ChatGPT helped prepare the draft documentation and Java scaffolding. All students must independently review requirements, code, UML, and build outputs before submission.
