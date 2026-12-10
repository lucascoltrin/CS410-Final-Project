Lucas worked on the Java/JDBC command shell, grade entry, reporting, and integration testing.
Riordin worked on the schema, model diagrams, and sample-data design and inserts.

Setup and run:

Requirements: Java 21+, Maven 3.9+, and MySQL 8.4+.

Start MySQL and run these commands from the repository:

mysql -u root -p < schema.sql
mysql -u root -p gradebook < dump.sql
cp config.properties.example config.properties

jdbc.url=jdbc:mysql://localhost:3306/gradebook
jdbc.user=your_mysql_username
jdbc.password=your_mysql_password

In order to build, run tests, and start the shell:

mvn clean test
mvn exec:java

Commands:

new-class <course> <term> <section> "<description>"
list-classes
select-class <course> [<term>] [<section>]
show-class
show-categories
add-category <name> <weight>
show-assignments
add-assignment <name> <category> <points> "<description>"
add-student <username> [<student-id> <last> <first>]
show-students [<string>]
grade <assignment> <username> <points>
student-grades <username>
gradebook
help [<command>]
quit | exit

You have to select a class with the select-class command before running any command like show-class. If a grade is entered twice for an assignment, the newest one is the one that stays. If a score is input as extra crdit, there is a warning just to make sure it is intentionally above the maximum score.

Reporting queries:

student-grades:

```sql
WITH roster AS (
    SELECT e.*,s.username,s.first_name,s.last_name
    FROM ENROLLMENT e JOIN STUDENT s USING (student_id)
    WHERE e.course_num=? AND e.term=? AND e.section_num=? AND s.username=?
), detail AS (
    SELECT r.enrollment_id,c.name AS category,c.weight,a.name AS assignment,a.max_points,g.points
    FROM roster r LEFT JOIN CATEGORY c USING (course_num,term,section_num)
    LEFT JOIN ASSIGNMENT a
      ON (a.course_num,a.term,a.section_num,a.category_name) =
         (c.course_num,c.term,c.section_num,c.name)
    LEFT JOIN GRADES g ON g.enrollment_id=r.enrollment_id AND g.name=a.name
), subtotals AS (
    SELECT enrollment_id,category,weight,COALESCE(SUM(points),0) AS earned,
           COALESCE(SUM(max_points),0) AS possible,
           COALESCE(SUM(CASE WHEN points IS NOT NULL THEN max_points END),0) AS attempted
    FROM detail GROUP BY enrollment_id,category,weight
), totals AS (
    SELECT enrollment_id,
           COALESCE(ROUND(100 * SUM(weight * CAST(earned AS DECIMAL(50,24)) / NULLIF(possible,0))
               / NULLIF(SUM(CASE WHEN possible>0 THEN weight END),0),2),0.00) AS total_grade,
           ROUND(100 * SUM(weight * CAST(earned AS DECIMAL(50,24)) / NULLIF(attempted,0))
               / NULLIF(SUM(CASE WHEN attempted>0 THEN weight END),0),2) AS attempted_grade
    FROM subtotals GROUP BY enrollment_id
)
SELECT d.category,d.weight,d.assignment,d.max_points,d.points,
       s.earned,s.possible,s.attempted,t.total_grade,t.attempted_grade
FROM detail d JOIN subtotals s ON s.enrollment_id=d.enrollment_id AND s.category <=> d.category
JOIN totals t ON t.enrollment_id=d.enrollment_id
ORDER BY d.category,d.assignment
```

gradebook:

```sql
WITH roster AS (
    SELECT e.*,s.username,s.first_name,s.last_name
    FROM ENROLLMENT e JOIN STUDENT s USING (student_id)
    WHERE e.course_num=? AND e.term=? AND e.section_num=?
), detail AS (
    SELECT r.enrollment_id,c.name AS category,c.weight,a.name AS assignment,a.max_points,g.points
    FROM roster r LEFT JOIN CATEGORY c USING (course_num,term,section_num)
    LEFT JOIN ASSIGNMENT a
      ON (a.course_num,a.term,a.section_num,a.category_name) =
         (c.course_num,c.term,c.section_num,c.name)
    LEFT JOIN GRADES g ON g.enrollment_id=r.enrollment_id AND g.name=a.name
), subtotals AS (
    SELECT enrollment_id,category,weight,COALESCE(SUM(points),0) AS earned,
           COALESCE(SUM(max_points),0) AS possible,
           COALESCE(SUM(CASE WHEN points IS NOT NULL THEN max_points END),0) AS attempted
    FROM detail GROUP BY enrollment_id,category,weight
), totals AS (
    SELECT enrollment_id,
           COALESCE(ROUND(100 * SUM(weight * CAST(earned AS DECIMAL(50,24)) / NULLIF(possible,0))
               / NULLIF(SUM(CASE WHEN possible>0 THEN weight END),0),2),0.00) AS total_grade,
           ROUND(100 * SUM(weight * CAST(earned AS DECIMAL(50,24)) / NULLIF(attempted,0))
               / NULLIF(SUM(CASE WHEN attempted>0 THEN weight END),0),2) AS attempted_grade
    FROM subtotals GROUP BY enrollment_id
)
SELECT r.username,r.student_id,r.last_name,r.first_name,t.total_grade,t.attempted_grade
FROM roster r JOIN totals t USING (enrollment_id)
ORDER BY r.last_name,r.first_name,r.username
```

Indexes:

ix_assignment_category on ASSIGNMENT(course_num, term, section_num, category_name, name) is used for finding a class's assignments by category and name
ix_student_name on STUDENT(last_name, first_name) is for last name ordering

Grade integrity (D7):

GRADES(enrollment_id, course_num, term, section_num) references the matching key in ENROLLMENT. Separately, GRADES(course_num, term, section_num, name) references the primary key of ASSIGNMENT. The shared course, term, and section columns force both references to belong to the same class. The grade primary key (enrollment_id, name) allows one grade per assignment for each enrollment. An ungraded assignment has no grade row.

Known limitations:

We used one configured MySQL account for that workflow because the spec does not require separate instructor or student logins, class ownership, or per-user permissions. The same gradebook can manage multiple classes and student enrollments across terms. Course-only class selection recognizes season-plus-year terms such as Fa26 and FALL2026. Supply the exact term explicitly when using a different format.

AI Use:
AI was used for some scaffolding and boilerplate code. As well as for help formatting terminal responses and some debugging connection/maven issues.
