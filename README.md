Setup and run

Requirements: Java 21+, Maven 3.9+, and MySQL 8.4+.

mysql -u root -p < schema.sql

Create config.properties with a MySQL account that can access gradebook, this is what it should look like: 
jdbc.url=jdbc:mysql://localhost:3306/gradebook
jdbc.user=root
jdbc.password=<your mysql password>

mvn test
mvn exec:java

Implemented commands:

new-class <course> <term> <section> "<description>"
list-classes
select-class <course> [<term>] [<section>]
show-class
add-category <name> <weight>
add-assignment <name> <category> <points> "<description>"
add-student <username> [<student-id> <last> <first>]
help
quit | exit

AI Use:
AI was used for some scaffolding and boilerplate code. As well as for help formatting terminal responses and some debugging connection/maven issues.