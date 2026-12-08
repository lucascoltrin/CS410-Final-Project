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
    VALUES (1001, 'riordindupree.@boisestate.edu', 'Riordin', "DuPree");
INSERT INTO STUDENT (student_id, username, last_name, first_name)
    VALUES (1002, 'lucascoltrin.@boisestate.edu', 'Lucas', "Coltrin");
INSERT INTO STUDENT (student_id, username, last_name, first_name)
    VALUES (1003, 'jodiojoestar.@boisestate.edu', 'Jodio', "Joestar");
INSERT INTO STUDENT (student_id, username, last_name, first_name)
    VALUES (1004, 'jodiojoestar.@boisestate.edu', 'Jodio', "Joestar");
INSERT INTO STUDENT (student_id, username, last_name, first_name)
    VALUES (1005, 'dragonajoestar.@boisestate.edu', 'Dragona', "Joestar");
INSERT INTO STUDENT (student_id, username, last_name, first_name)
    VALUES (1006, 'usagialohaoe.@boisestate.edu', 'Usagi', "Alohaoe");
INSERT INTO STUDENT (student_id, username, last_name, first_name)
    VALUES (1007, 'pacolaburantes.@boisestate.edu', 'Paco', "Laburantes");
INSERT INTO STUDENT (student_id, username, last_name, first_name)
    VALUES (1008, 'charmingman.@boisestate.edu', 'Charming', "Man");
INSERT INTO STUDENT (student_id, username, last_name, first_name)
    VALUES (1009, 'haccahowler.@boisestate.edu', 'Hacca', "Howler");
INSERT INTO STUDENT (student_id, username, last_name, first_name)
    VALUES (1010, 'bobbyjean.@boisestate.edu', 'Bobby', "Jean");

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
INSERT INTO CATEGORY (course_number, term, section_number, name, weight)
    VALUES ('CS321', 'SPRI2026', 1, 'Homework', 0.30);
INSERT INTO CATEGORY (course_number, term, section_number, name, weight)
    VALUES ('CS321', 'SPRI2026', 1, 'Project', 0.30);
INSERT INTO CATEGORY (course_number, term, section_number, name, weight)
    VALUES ('CS321', 'SPRI2026', 1, 'Exam', 0.40);

-- CS 321 (2)
INSERT INTO CATEGORY (course_number, term, section_number, name, weight)
    VALUES ('CS321', 'SPRI2026', 2, 'Homework', 0.30);
INSERT INTO CATEGORY (course_number, term, section_number, name, weight)
    VALUES ('CS321', 'SPRI2026', 2, 'Project', 0.30);
INSERT INTO CATEGORY (course_number, term, section_number, name, weight)
    VALUES ('CS321', 'SPRI2026', 2, 'Exam', 0.40);

-- CS 410
INSERT INTO CATEGORY (course_number, term, section_number, name, weight)
    VALUES ('CS410', 'FALL2026', 1, 'Homework', 0.30);
INSERT INTO CATEGORY (course_number, term, section_number, name, weight)
    VALUES ('CS410', 'FALL2026', 1, 'Project', 0.15);
INSERT INTO CATEGORY (course_number, term, section_number, name, weight)
    VALUES ('CS410', 'FALL2026', 1, 'Exam', 0.50);
INSERT INTO CATEGORY (course_number, term, section_number, name, weight)
    VALUES ('CS410', 'FALL2026', 1, 'Participation', 0.05);

-- CS 510
INSERT INTO CATEGORY (course_number, term, section_number, name, weight)
    VALUES ('CS510', 'FALL2026', 1, 'Homework', 0.30);
INSERT INTO CATEGORY (course_number, term, section_number, name, weight)
    VALUES ('CS510', 'FALL2026', 1, 'Project', 0.15);
INSERT INTO CATEGORY (course_number, term, section_number, name, weight)
    VALUES ('CS510', 'FALL2026', 1, 'Exam', 0.50);
INSERT INTO CATEGORY (course_number, term, section_number, name, weight)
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

-- Create Enrollment Relation


-- Create Grade Relations
