/*
 * A mysqldump of your database with realistic sample data.
 * File Contains:
 * - At least three classes across at least two terms, one of
 *   which is this class with plausible categories and assignments;
 * - At least 10 students.
 * - Enough grades that gradebook shows variety, including at least
 *   one student with ungraded work and one category with nothing attempted.
 */

-- create statement: INSERT INTO fund (fund_name) VALUES ('General / Operations');

/* Define 10 Students */
INSERT INTO STUDENT (student_id, username, last_name, first_name)
    VALUES (1001, 'riordindupree', 'Riordin', 'DuPree');
INSERT INTO STUDENT (student_id, username, last_name, first_name)
    VALUES (1002, 'lucascoltrin', 'Lucas', 'Coltrin');
INSERT INTO STUDENT (student_id, username, last_name, first_name)
    VALUES (1003, 'johnrod', 'John', 'Rod');
INSERT INTO STUDENT (student_id, username, last_name, first_name)
    VALUES (1004, 'jodiojoestar', 'Jodio', 'Joestar');
INSERT INTO STUDENT (student_id, username, last_name, first_name)
    VALUES (1005, 'dragonajoestar', 'Dragona', 'Joestar');
INSERT INTO STUDENT (student_id, username, last_name, first_name)
    VALUES (1006, 'usagialohaoe', 'Usagi', 'Alohaoe');
INSERT INTO STUDENT (student_id, username, last_name, first_name)
    VALUES (1007, 'pacolaburantes', 'Paco', 'Laburantes');
INSERT INTO STUDENT (student_id, username, last_name, first_name)
    VALUES (1008, 'charmingman', 'Charming', 'Man');
INSERT INTO STUDENT (student_id, username, last_name, first_name)
    VALUES (1009, 'haccahowler', 'Hacca', 'Howler');
INSERT INTO STUDENT (student_id, username, last_name, first_name)
    VALUES (1010, 'bobbyjean', 'Bobby', 'Jean');

/* Define 3 Classes */
INSERT INTO CLASS (course_number, term, section_number, description)
    VALUES ('CS321', 'SPRI2026', 1, 'Data Structures');
INSERT INTO CLASS (course_number, term, section_number, description)
    VALUES ('CS321', 'SPRI2026', 2, 'Data Structures');
INSERT INTO CLASS (course_number, term, section_number, description)
    VALUES ('CS410', 'FALL2026', 1, 'Databases');
INSERT INTO CLASS (course_number, term, section_number, description)
    VALUES ('CS510', 'FALL2026', 1, 'Databases');


/*
 * Define Categories for each of the 3 classes
 * Namely:
 *  - Homework
 *  - Exams
 *  - Projects
 *  - Participation
*/
-- CS 321 (1)
INSERT INTO CATEGORY (course_num, term, section_num, name, weight)
    VALUES ('CS321', 'SPRI2026', 1, 'Homework', 0.30);
INSERT INTO CATEGORY (course_num, term, section_num, name, weight)
    VALUES ('CS321', 'SPRI2026', 1, 'Project', 0.30);
INSERT INTO CATEGORY (course_num, term, section_num, name, weight)
    VALUES ('CS321', 'SPRI2026', 1, 'Exam', 0.40);

-- CS 321 (2)
INSERT INTO CATEGORY (course_num, term, section_num, name, weight)
    VALUES ('CS321', 'SPRI2026', 2, 'Homework', 0.30);
INSERT INTO CATEGORY (course_num, term, section_num, name, weight)
    VALUES ('CS321', 'SPRI2026', 2, 'Project', 0.30);
INSERT INTO CATEGORY (course_num, term, section_num, name, weight)
    VALUES ('CS321', 'SPRI2026', 2, 'Exam', 0.40);

-- CS 410
INSERT INTO CATEGORY (course_num, term, section_num, name, weight)
    VALUES ('CS410', 'FALL2026', 1, 'Homework', 0.30);
INSERT INTO CATEGORY (course_num, term, section_num, name, weight)
    VALUES ('CS410', 'FALL2026', 1, 'Project', 0.15);
INSERT INTO CATEGORY (course_num, term, section_num, name, weight)
    VALUES ('CS410', 'FALL2026', 1, 'Exam', 0.50);
INSERT INTO CATEGORY (course_num, term, section_num, name, weight)
    VALUES ('CS410', 'FALL2026', 1, 'Participation', 0.05);

-- CS 510
INSERT INTO CATEGORY (course_num, term, section_num, name, weight)
    VALUES ('CS510', 'FALL2026', 1, 'Homework', 0.30);
INSERT INTO CATEGORY (course_num, term, section_num, name, weight)
    VALUES ('CS510', 'FALL2026', 1, 'Project', 0.15);
INSERT INTO CATEGORY (course_num, term, section_num, name, weight)
    VALUES ('CS510', 'FALL2026', 1, 'Exam', 0.50);
INSERT INTO CATEGORY (course_num, term, section_num, name, weight)
    VALUES ('CS510', 'FALL2026', 1, 'Participation', 0.05);

/* Define Assignments for each of the different categories of assignments */

-- CS 321 Assignments (1)
INSERT INTO ASSIGNMENT (course_num, term, section_num, name, category_name, description, max_points)
    VALUES ('CS321', 'SPRI2026', 1, 'Homework 1', 'Homework', '100 points Submit via Canvas', 100);
INSERT INTO ASSIGNMENT (course_num, term, section_num, name, category_name, description, max_points)
    VALUES ('CS321', 'SPRI2026', 1, 'Homework 2', 'Homework', '100 points Submit via Canvas', 100);

INSERT INTO ASSIGNMENT (course_num, term, section_num, name, category_name, description, max_points)
    VALUES ('CS321', 'SPRI2026', 1, 'Project 1', 'Project', '100 points Submit via Canvas', 100);
INSERT INTO ASSIGNMENT (course_num, term, section_num, name, category_name, description, max_points)
    VALUES ('CS321', 'SPRI2026', 1, 'Project 2', 'Project', '100 points Submit via Canvas', 100);
INSERT INTO ASSIGNMENT (course_num, term, section_num, name, category_name, description, max_points)
    VALUES ('CS321', 'SPRI2026', 1, 'Project 3', 'Project', '100 points Submit via Canvas', 100);

INSERT INTO ASSIGNMENT (course_num, term, section_num, name, category_name, description, max_points)
    VALUES ('CS321', 'SPRI2026', 1, 'Final Exam', 'Exam', '100 points Submit via Canvas', 100);

-- CS 321 Assignments (2)
INSERT INTO ASSIGNMENT (course_num, term, section_num, name, category_name, description, max_points)
    VALUES ('CS321', 'SPRI2026', 2, 'Homework 1', 'Homework', '100 points Submit via Canvas', 100);
INSERT INTO ASSIGNMENT (course_num, term, section_num, name, category_name, description, max_points)
    VALUES ('CS321', 'SPRI2026', 2, 'Homework 2', 'Homework', '100 points Submit via Canvas', 100);

INSERT INTO ASSIGNMENT (course_num, term, section_num, name, category_name, description, max_points)
    VALUES ('CS321', 'SPRI2026', 2, 'Project 1', 'Project', '100 points Submit via Canvas', 100);
INSERT INTO ASSIGNMENT (course_num, term, section_num, name, category_name, description, max_points)
    VALUES ('CS321', 'SPRI2026', 2, 'Project 2', 'Project', '100 points Submit via Canvas', 100);
INSERT INTO ASSIGNMENT (course_num, term, section_num, name, category_name, description, max_points)
    VALUES ('CS321', 'SPRI2026', 2, 'Project 3', 'Project', '100 points Submit via Canvas', 100);

INSERT INTO ASSIGNMENT (course_num, term, section_num, name, category_name, description, max_points)
    VALUES ('CS321', 'SPRI2026', 2, 'Final Exam', 'Exam', '100 points Submit via Canvas', 100);

-- CS 410 Assignments
INSERT INTO ASSIGNMENT (course_num, term, section_num, name, category_name, description, max_points)
    VALUES ('CS410', 'FALL2026', 1, 'Homework 1 ER Diagrams', 'Homework', '90 points Due: September 14, 2026; 11:59 PM Submit via Canvas', 90);
INSERT INTO ASSIGNMENT (course_num, term, section_num, name, category_name, description, max_points)
    VALUES ('CS410', 'FALL2026', 1, 'Homework 2 Charity Database', 'Homework', '100 points Due: October 7, 2026; 11:59 PM Submit via Canvas', 100);
INSERT INTO ASSIGNMENT (course_num, term, section_num, name, category_name, description, max_points)
    VALUES ('CS410', 'FALL2026', 1, 'Homework 3 Normalization', 'Homework', '100 points Due: November 18, 2026; 11:59 PM Submit via Canvas', 100);

INSERT INTO ASSIGNMENT (course_num, term, section_num, name, category_name, description, max_points)
    VALUES ('CS410', 'FALL2026', 1, 'Midterm 1 Exam', 'Exam', '100 points Due: Oct 13, 2026 11:59 PM', 100);
INSERT INTO ASSIGNMENT (course_num, term, section_num, name, category_name, description, max_points)
    VALUES ('CS410', 'FALL2026', 1, 'Midterm 2 Exam', 'Exam', '90 points Due: Nov 18, 2026 11:59 PM', 90);
INSERT INTO ASSIGNMENT (course_num, term, section_num, name, category_name, description, max_points)
    VALUES ('CS410', 'FALL2026', 1, 'Final Exam', 'Exam', '200 points Due: Dec 16, 2026 11:59 PM', 200);

INSERT INTO ASSIGNMENT (course_num, term, section_num, name, category_name, description, max_points)
    VALUES ('CS410', 'FALL2026', 1, 'Gradebook Manager', 'Project', '100 points Due: Dec 9, 2026 11:59 PM', 100);

INSERT INTO ASSIGNMENT (course_num, term, section_num, name, category_name, description, max_points)
    VALUES ('CS410', 'FALL2026', 1, 'Participation', 'Participation', 'Graded By Attendance', 100);

-- CS 510 Assignments
INSERT INTO ASSIGNMENT (course_num, term, section_num, name, category_name, description, max_points)
    VALUES ('CS510', 'FALL2026', 1, 'Homework 1 ER Diagrams', 'Homework', '90 points Due: September 14, 2026; 11:59 PM Submit via Canvas', 90);
INSERT INTO ASSIGNMENT (course_num, term, section_num, name, category_name, description, max_points)
    VALUES ('CS510', 'FALL2026', 1, 'Homework 2 Charity Database', 'Homework', '100 points Due: October 7, 2026; 11:59 PM Submit via Canvas', 100);
INSERT INTO ASSIGNMENT (course_num, term, section_num, name, category_name, description, max_points)
    VALUES ('CS510', 'FALL2026', 1, 'Homework 3 Normalization', 'Homework', '110 points Due: November 18, 2026; 11:59 PM Submit via Canvas', 110);

INSERT INTO ASSIGNMENT (course_num, term, section_num, name, category_name, description, max_points)
    VALUES ('CS510', 'FALL2026', 1, 'Midterm 1 Exam', 'Exam', '100 points Due: Oct 13, 2026 11:59 PM', 100);
INSERT INTO ASSIGNMENT (course_num, term, section_num, name, category_name, description, max_points)
    VALUES ('CS510', 'FALL2026', 1, 'Midterm 2 Exam', 'Exam', '90 points Due: Nov 18, 2026 11:59 PM', 90);
INSERT INTO ASSIGNMENT (course_num, term, section_num, name, category_name, description, max_points)
    VALUES ('CS510', 'FALL2026', 1, 'Final Exam', 'Exam', '200 points Due: Dec 16, 2026 11:59 PM', 200);

INSERT INTO ASSIGNMENT (course_num, term, section_num, name, category_name, description, max_points)
    VALUES ('CS510', 'FALL2026', 1, 'Gradebook Manager', 'Project', '110 points Due: Dec 9, 2026 11:59 PM', 110);

INSERT INTO ASSIGNMENT (course_num, term, section_num, name, category_name, description, max_points)
    VALUES ('CS510', 'FALL2026', 1, 'Participation', 'Participation', 'Graded By Attendance', 100);

/* Create Enrollment Relation */
-- CS321 (1) enrollment
INSERT INTO ENROLLMENT (enrollment_id, course_num, term, section_num, student_id)
    VALUES (1001, 'CS321', 'SPRI2026', 1, 1001);
INSERT INTO ENROLLMENT (enrollment_id, course_num, term, section_num, student_id)
    VALUES (1002, 'CS321', 'SPRI2026', 1, 1002);
INSERT INTO ENROLLMENT (enrollment_id, course_num, term, section_num, student_id)
    VALUES (1003, 'CS321', 'SPRI2026', 1, 1003);
INSERT INTO ENROLLMENT (enrollment_id, course_num, term, section_num, student_id)
    VALUES (1004, 'CS321', 'SPRI2026', 1, 1004);
INSERT INTO ENROLLMENT (enrollment_id, course_num, term, section_num, student_id)
    VALUES (1005, 'CS321', 'SPRI2026', 1, 1005);

-- CS321 (2) enrollment
INSERT INTO ENROLLMENT (enrollment_id, course_num, term, section_num, student_id)
    VALUES (1006, 'CS321', 'SPRI2026', 2, 1006);
INSERT INTO ENROLLMENT (enrollment_id, course_num, term, section_num, student_id)
    VALUES (1007, 'CS321', 'SPRI2026', 2, 1007);
INSERT INTO ENROLLMENT (enrollment_id, course_num, term, section_num, student_id)
    VALUES (1008, 'CS321', 'SPRI2026', 2, 1008);
INSERT INTO ENROLLMENT (enrollment_id, course_num, term, section_num, student_id)
    VALUES (1009, 'CS321', 'SPRI2026', 2, 1009);
INSERT INTO ENROLLMENT (enrollment_id, course_num, term, section_num, student_id)
    VALUES (1010, 'CS321', 'SPRI2026', 2, 1010);

-- CS410 enrollment
INSERT INTO ENROLLMENT (enrollment_id, course_num, term, section_num, student_id)
    VALUES (1011, 'CS410', 'FALL2026', 1, 1001);
INSERT INTO ENROLLMENT (enrollment_id, course_num, term, section_num, student_id)
    VALUES (1012, 'CS410', 'FALL2026', 1, 1002);
INSERT INTO ENROLLMENT (enrollment_id, course_num, term, section_num, student_id)
    VALUES (1013, 'CS410', 'FALL2026', 1, 1003);
INSERT INTO ENROLLMENT (enrollment_id, course_num, term, section_num, student_id)
    VALUES (1014, 'CS410', 'FALL2026', 1, 1004);
INSERT INTO ENROLLMENT (enrollment_id, course_num, term, section_num, student_id)
    VALUES (1015, 'CS410', 'FALL2026', 1, 1005);
INSERT INTO ENROLLMENT (enrollment_id, course_num, term, section_num, student_id)
    VALUES (1016, 'CS410', 'FALL2026', 1, 1006);
INSERT INTO ENROLLMENT (enrollment_id, course_num, term, section_num, student_id)
    VALUES (1017, 'CS410', 'FALL2026', 1, 1007);

-- CS510 enrollment
INSERT INTO ENROLLMENT (enrollment_id, course_num, term, section_num, student_id)
    VALUES (1018, 'CS510', 'FALL2026', 1, 1008);
INSERT INTO ENROLLMENT (enrollment_id, course_num, term, section_num, student_id)
    VALUES (1019, 'CS510', 'FALL2026', 1, 1009);
INSERT INTO ENROLLMENT (enrollment_id, course_num, term, section_num, student_id)
    VALUES (1020, 'CS510', 'FALL2026', 1, 1010);

-- Missing and unattempted work has no grade row
INSERT INTO GRADES (enrollment_id, course_num, term, section_num, name, points) VALUES
    (1001, 'CS321', 'SPRI2026', 1, 'Homework 1', 85.00),
    (1001, 'CS321', 'SPRI2026', 1, 'Homework 2', 60.00),
    (1001, 'CS321', 'SPRI2026', 1, 'Project 1', 80.00),
    (1001, 'CS321', 'SPRI2026', 1, 'Project 2', 90.00),
    (1001, 'CS321', 'SPRI2026', 1, 'Project 3', 100.00),
    (1001, 'CS321', 'SPRI2026', 1, 'Final Exam', 100.00),
    (1002, 'CS321', 'SPRI2026', 1, 'Homework 1', 100.00),
    (1002, 'CS321', 'SPRI2026', 1, 'Homework 2', 100.00),
    (1002, 'CS321', 'SPRI2026', 1, 'Project 1', 100.00),
    (1002, 'CS321', 'SPRI2026', 1, 'Project 2', 100.00),
    (1002, 'CS321', 'SPRI2026', 1, 'Project 3', 100.00),
    (1002, 'CS321', 'SPRI2026', 1, 'Final Exam', 100.00),
    (1003, 'CS321', 'SPRI2026', 1, 'Homework 1', 100.00),
    (1003, 'CS321', 'SPRI2026', 1, 'Project 1', 80.00),
    (1003, 'CS321', 'SPRI2026', 1, 'Project 2', 20.00),
    (1003, 'CS321', 'SPRI2026', 1, 'Project 3', 30.00),
    (1003, 'CS321', 'SPRI2026', 1, 'Final Exam', 60.00),
    (1004, 'CS321', 'SPRI2026', 1, 'Homework 1', 100.00),
    (1004, 'CS321', 'SPRI2026', 1, 'Project 2', 100.00),
    (1004, 'CS321', 'SPRI2026', 1, 'Project 3', 70.00),
    (1004, 'CS321', 'SPRI2026', 1, 'Final Exam', 80.00),
    (1005, 'CS321', 'SPRI2026', 1, 'Homework 1', 100.00),
    (1005, 'CS321', 'SPRI2026', 1, 'Homework 2', 100.00),
    (1005, 'CS321', 'SPRI2026', 1, 'Project 1', 30.00),
    (1005, 'CS321', 'SPRI2026', 1, 'Project 2', 90.00),
    (1005, 'CS321', 'SPRI2026', 1, 'Project 3', 60.00),
    (1005, 'CS321', 'SPRI2026', 1, 'Final Exam', 100.00),
    (1006, 'CS321', 'SPRI2026', 2, 'Homework 1', 100.00),
    (1006, 'CS321', 'SPRI2026', 2, 'Homework 2', 90.00),
    (1006, 'CS321', 'SPRI2026', 2, 'Project 1', 100.00),
    (1006, 'CS321', 'SPRI2026', 2, 'Project 2', 90.00),
    (1006, 'CS321', 'SPRI2026', 2, 'Project 3', 100.00),
    (1006, 'CS321', 'SPRI2026', 2, 'Final Exam', 100.00),
    (1007, 'CS321', 'SPRI2026', 2, 'Homework 1', 90.00),
    (1007, 'CS321', 'SPRI2026', 2, 'Homework 2', 100.00),
    (1007, 'CS321', 'SPRI2026', 2, 'Project 3', 100.00),
    (1007, 'CS321', 'SPRI2026', 2, 'Final Exam', 90.00),
    (1008, 'CS321', 'SPRI2026', 2, 'Homework 1', 80.00),
    (1008, 'CS321', 'SPRI2026', 2, 'Homework 2', 100.00),
    (1008, 'CS321', 'SPRI2026', 2, 'Project 2', 100.00),
    (1008, 'CS321', 'SPRI2026', 2, 'Project 3', 80.00),
    (1008, 'CS321', 'SPRI2026', 2, 'Final Exam', 30.00),
    (1009, 'CS321', 'SPRI2026', 2, 'Homework 1', 20.00),
    (1009, 'CS321', 'SPRI2026', 2, 'Homework 2', 90.00),
    (1009, 'CS321', 'SPRI2026', 2, 'Project 1', 100.00),
    (1009, 'CS321', 'SPRI2026', 2, 'Project 2', 100.00),
    (1009, 'CS321', 'SPRI2026', 2, 'Project 3', 80.00),
    (1009, 'CS321', 'SPRI2026', 2, 'Final Exam', 90.00),
    (1010, 'CS321', 'SPRI2026', 2, 'Homework 1', 90.00),
    (1010, 'CS321', 'SPRI2026', 2, 'Homework 2', 90.00),
    (1010, 'CS321', 'SPRI2026', 2, 'Project 1', 100.00),
    (1010, 'CS321', 'SPRI2026', 2, 'Project 2', 100.00),
    (1010, 'CS321', 'SPRI2026', 2, 'Project 3', 90.00),
    (1010, 'CS321', 'SPRI2026', 2, 'Final Exam', 90.00),
    (1011, 'CS410', 'FALL2026', 1, 'Homework 1 ER Diagrams', 90.00),
    (1011, 'CS410', 'FALL2026', 1, 'Homework 2 Charity Database', 90.00),
    (1011, 'CS410', 'FALL2026', 1, 'Homework 3 Normalization', 90.00),
    (1011, 'CS410', 'FALL2026', 1, 'Midterm 1 Exam', 80.00),
    (1011, 'CS410', 'FALL2026', 1, 'Midterm 2 Exam', 81.00),
    (1011, 'CS410', 'FALL2026', 1, 'Final Exam', 160.00),
    (1011, 'CS410', 'FALL2026', 1, 'Gradebook Manager', 100.00),
    (1011, 'CS410', 'FALL2026', 1, 'Participation', 100.00),
    (1012, 'CS410', 'FALL2026', 1, 'Homework 1 ER Diagrams', 90.00),
    (1012, 'CS410', 'FALL2026', 1, 'Homework 2 Charity Database', 100.00),
    (1012, 'CS410', 'FALL2026', 1, 'Homework 3 Normalization', 100.00),
    (1012, 'CS410', 'FALL2026', 1, 'Midterm 1 Exam', 100.00),
    (1012, 'CS410', 'FALL2026', 1, 'Midterm 2 Exam', 90.00),
    (1012, 'CS410', 'FALL2026', 1, 'Final Exam', 200.00),
    (1012, 'CS410', 'FALL2026', 1, 'Gradebook Manager', 100.00),
    (1012, 'CS410', 'FALL2026', 1, 'Participation', 100.00),
    (1013, 'CS410', 'FALL2026', 1, 'Homework 1 ER Diagrams', 90.00),
    (1013, 'CS410', 'FALL2026', 1, 'Homework 2 Charity Database', 100.00),
    (1013, 'CS410', 'FALL2026', 1, 'Homework 3 Normalization', 80.00),
    (1013, 'CS410', 'FALL2026', 1, 'Midterm 1 Exam', 100.00),
    (1013, 'CS410', 'FALL2026', 1, 'Midterm 2 Exam', 18.00),
    (1013, 'CS410', 'FALL2026', 1, 'Final Exam', 120.00),
    (1013, 'CS410', 'FALL2026', 1, 'Gradebook Manager', 100.00),
    (1014, 'CS410', 'FALL2026', 1, 'Homework 1 ER Diagrams', 72.00),
    (1014, 'CS410', 'FALL2026', 1, 'Homework 2 Charity Database', 100.00),
    (1014, 'CS410', 'FALL2026', 1, 'Homework 3 Normalization', 100.00),
    (1014, 'CS410', 'FALL2026', 1, 'Midterm 1 Exam', 100.00),
    (1014, 'CS410', 'FALL2026', 1, 'Midterm 2 Exam', 45.00),
    (1014, 'CS410', 'FALL2026', 1, 'Final Exam', 60.00),
    (1014, 'CS410', 'FALL2026', 1, 'Gradebook Manager', 100.00),
    (1015, 'CS410', 'FALL2026', 1, 'Homework 1 ER Diagrams', 72.00),
    (1015, 'CS410', 'FALL2026', 1, 'Homework 2 Charity Database', 100.00),
    (1015, 'CS410', 'FALL2026', 1, 'Homework 3 Normalization', 90.00),
    (1015, 'CS410', 'FALL2026', 1, 'Midterm 1 Exam', 90.00),
    (1015, 'CS410', 'FALL2026', 1, 'Midterm 2 Exam', 90.00),
    (1015, 'CS410', 'FALL2026', 1, 'Gradebook Manager', 90.00),
    (1016, 'CS410', 'FALL2026', 1, 'Homework 1 ER Diagrams', 81.00),
    (1016, 'CS410', 'FALL2026', 1, 'Homework 2 Charity Database', 100.00),
    (1016, 'CS410', 'FALL2026', 1, 'Homework 3 Normalization', 100.00),
    (1016, 'CS410', 'FALL2026', 1, 'Final Exam', 80.00),
    (1016, 'CS410', 'FALL2026', 1, 'Gradebook Manager', 90.00),
    (1016, 'CS410', 'FALL2026', 1, 'Participation', 100.00),
    (1017, 'CS410', 'FALL2026', 1, 'Homework 2 Charity Database', 20.00),
    (1017, 'CS410', 'FALL2026', 1, 'Homework 3 Normalization', 80.00),
    (1017, 'CS410', 'FALL2026', 1, 'Midterm 1 Exam', 100.00),
    (1017, 'CS410', 'FALL2026', 1, 'Midterm 2 Exam', 90.00),
    (1017, 'CS410', 'FALL2026', 1, 'Final Exam', 120.00),
    (1017, 'CS410', 'FALL2026', 1, 'Gradebook Manager', 90.00),
    (1018, 'CS510', 'FALL2026', 1, 'Homework 1 ER Diagrams', 54.00),
    (1018, 'CS510', 'FALL2026', 1, 'Homework 3 Normalization', 88.00),
    (1018, 'CS510', 'FALL2026', 1, 'Midterm 1 Exam', 100.00),
    (1018, 'CS510', 'FALL2026', 1, 'Midterm 2 Exam', 54.00),
    (1018, 'CS510', 'FALL2026', 1, 'Final Exam', 200.00),
    (1018, 'CS510', 'FALL2026', 1, 'Participation', 50.00),
    (1019, 'CS510', 'FALL2026', 1, 'Homework 1 ER Diagrams', 90.00),
    (1019, 'CS510', 'FALL2026', 1, 'Homework 2 Charity Database', 100.00),
    (1019, 'CS510', 'FALL2026', 1, 'Homework 3 Normalization', 110.00),
    (1019, 'CS510', 'FALL2026', 1, 'Midterm 1 Exam', 60.00),
    (1019, 'CS510', 'FALL2026', 1, 'Midterm 2 Exam', 54.00),
    (1019, 'CS510', 'FALL2026', 1, 'Final Exam', 180.00),
    (1019, 'CS510', 'FALL2026', 1, 'Participation', 90.00),
    (1020, 'CS510', 'FALL2026', 1, 'Homework 1 ER Diagrams', 81.00),
    (1020, 'CS510', 'FALL2026', 1, 'Homework 2 Charity Database', 90.00),
    (1020, 'CS510', 'FALL2026', 1, 'Homework 3 Normalization', 99.00),
    (1020, 'CS510', 'FALL2026', 1, 'Midterm 1 Exam', 90.00),
    (1020, 'CS510', 'FALL2026', 1, 'Midterm 2 Exam', 81.00),
    (1020, 'CS510', 'FALL2026', 1, 'Participation', 90.00);
