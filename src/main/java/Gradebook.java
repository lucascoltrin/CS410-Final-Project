import java.sql.*;
import java.util.ArrayList;
import java.util.List;

//Executes all gradebook operations
final class Gradebook {
    record ClassInfo(String course, String term, int section, String description, int students) {}
    record StudentInfo(int id, String username, String last, String first) {}
    private final Connection connection;
    Gradebook(Connection connection) { this.connection=connection; }

    //Inserts a class identified by its three-column key
    void createClass(String course,String term,int section,String description) throws SQLException {
        try(PreparedStatement ps=connection.prepareStatement(
                "INSERT INTO CLASS(course_number,term,section_number,description) VALUES (?,?,?,?)")) {
            ps.setString(1,course); ps.setString(2,term); ps.setInt(3,section); ps.setString(4,description); ps.executeUpdate();
        }
    }

    //Lists all classes with enrollment counts
    List<ClassInfo> listClasses() throws SQLException {
        String sql="SELECT c.course_number,c.term,c.section_number,c.description,COUNT(e.enrollment_id) students " +
                "FROM CLASS c LEFT JOIN ENROLLMENT e ON e.course_num=c.course_number AND e.term=c.term AND e.section_num=c.section_number " +
                "GROUP BY c.course_number,c.term,c.section_number,c.description ORDER BY c.term,c.course_number,c.section_number";
        try(PreparedStatement ps=connection.prepareStatement(sql);ResultSet rs=ps.executeQuery()) {
            List<ClassInfo> rows=new ArrayList<>(); while(rs.next()) rows.add(classInfo(rs)); return rows;
        }
    }

    //Finds classes matching a course and optionally a term and section
    List<ClassInfo> findClasses(String course,String term,Integer section) throws SQLException {
        String sql="SELECT c.course_number,c.term,c.section_number,c.description,COUNT(e.enrollment_id) students " +
                "FROM CLASS c LEFT JOIN ENROLLMENT e ON e.course_num=c.course_number AND e.term=c.term AND e.section_num=c.section_number " +
                "WHERE c.course_number=? AND (? IS NULL OR c.term=?) AND (? IS NULL OR c.section_number=?) " +
                "GROUP BY c.course_number,c.term,c.section_number,c.description ORDER BY c.term DESC,c.section_number";
        try(PreparedStatement ps=connection.prepareStatement(sql)) {
            ps.setString(1,course); ps.setString(2,term); ps.setString(3,term);
            if(section==null) { ps.setNull(4,Types.INTEGER); ps.setNull(5,Types.INTEGER); }
            else { ps.setInt(4,section); ps.setInt(5,section); }
            try(ResultSet rs=ps.executeQuery()) { List<ClassInfo> rows=new ArrayList<>(); while(rs.next()) rows.add(classInfo(rs)); return rows; }
        }
    }

    //Reloads a selected class using its key
    ClassInfo getClass(ClassInfo key) throws SQLException {
        String sql="SELECT c.course_number,c.term,c.section_number,c.description,COUNT(e.enrollment_id) students " +
                "FROM CLASS c LEFT JOIN ENROLLMENT e ON e.course_num=c.course_number AND e.term=c.term AND e.section_num=c.section_number " +
                "WHERE c.course_number=? AND c.term=? AND c.section_number=? GROUP BY c.course_number,c.term,c.section_number,c.description";
        try(PreparedStatement ps=connection.prepareStatement(sql)) {
            setClass(ps,1,key); try(ResultSet rs=ps.executeQuery()) { return rs.next()?classInfo(rs):null; }
        }
    }

    //Adds a category under the selected class key
    void addCategory(ClassInfo key,String name,double weight) throws SQLException {
        try(PreparedStatement ps=connection.prepareStatement(
                "INSERT INTO CATEGORY(course_num,term,section_num,name,weight) VALUES (?,?,?,?,?)")) {
            setClass(ps,1,key); ps.setString(4,name); ps.setDouble(5,weight); ps.executeUpdate();
        }
    }

    //Adds an assignment linked to a category by the proposal's key
    void addAssignment(ClassInfo key,String name,String category,double points,String description) throws SQLException {
        String sql="INSERT INTO ASSIGNMENT(course_num,term,section_num,name,category_name,max_points,description) VALUES (?,?,?,?,?,?,?)";
        try(PreparedStatement ps=connection.prepareStatement(sql)) {
            setClass(ps,1,key); ps.setString(4,name); ps.setString(5,category); ps.setDouble(6,points); ps.setString(7,description); ps.executeUpdate();
        }
    }

    //Creates or updates a student and enrolls that student
    String addStudent(ClassInfo key,String username,int id,String last,String first) throws SQLException {
        boolean auto=connection.getAutoCommit(); connection.setAutoCommit(false);
        try {
            StudentInfo existing=findStudentForUpdate(username); String warning=null;
            if(existing==null) {
                try(PreparedStatement ps=connection.prepareStatement(
                        "INSERT INTO STUDENT(student_id,username,last_name,first_name) VALUES (?,?,?,?)")) {
                    ps.setInt(1,id); ps.setString(2,username); ps.setString(3,last); ps.setString(4,first); ps.executeUpdate();
                }
            } else {
                if(existing.id()!=id) throw new IllegalArgumentException("username already belongs to student id "+existing.id());
                if(!existing.last().equals(last)||!existing.first().equals(first)) {
                    warning="warning: updated name from "+existing.first()+" "+existing.last()+" to "+first+" "+last;
                    updateStudentName(id,last,first);
                }
            }
            enroll(key,id); connection.commit(); return warning;
        } catch(SQLException|RuntimeException e) { connection.rollback(); throw e; }
        finally { connection.setAutoCommit(auto); }
    }

    //Enrolls a student already present in STUDENT
    void addExistingStudent(ClassInfo key,String username) throws SQLException {
        String sql="INSERT INTO ENROLLMENT(course_num,term,section_num,student_id) SELECT ?,?,?,student_id FROM STUDENT WHERE username=?";
        try(PreparedStatement ps=connection.prepareStatement(sql)) {
            setClass(ps,1,key); ps.setString(4,username);
            if(ps.executeUpdate()==0) throw new IllegalArgumentException("student does not exist");
        }
    }

    //Enrolls a student in the selected class
    private void enroll(ClassInfo key,int id) throws SQLException {
        try(PreparedStatement ps=connection.prepareStatement(
                "INSERT INTO ENROLLMENT(course_num,term,section_num,student_id) VALUES (?,?,?,?)")) {
            setClass(ps,1,key); ps.setInt(4,id); ps.executeUpdate();
        }
    }

    //Finds and locks a student row so it can be safely updated in the current transaction
    private StudentInfo findStudentForUpdate(String username) throws SQLException {
        try(PreparedStatement ps=connection.prepareStatement(
                "SELECT student_id,username,last_name,first_name FROM STUDENT WHERE username=? FOR UPDATE")) {
            ps.setString(1,username); try(ResultSet rs=ps.executeQuery()) {
                return rs.next()?new StudentInfo(rs.getInt(1),rs.getString(2),rs.getString(3),rs.getString(4)):null;
            }
        }
    }

    //Updates the stored first and last name for a student
    private void updateStudentName(int id,String last,String first) throws SQLException {
        try(PreparedStatement ps=connection.prepareStatement("UPDATE STUDENT SET last_name=?,first_name=? WHERE student_id=?")) {
            ps.setString(1,last); ps.setString(2,first); ps.setInt(3,id); ps.executeUpdate();
        }
    }

    static final String CATEGORIES = """
            SELECT name, weight, ROUND(100 * weight / SUM(weight) OVER (), 2)
            FROM CATEGORY WHERE course_num=? AND term=? AND section_num=? ORDER BY name
            """;
    static final String ASSIGNMENTS = """
            SELECT c.name, a.name, a.max_points, a.description,
                   COALESCE(SUM(a.max_points) OVER (PARTITION BY c.name), 0)
            FROM CATEGORY c LEFT JOIN ASSIGNMENT a
              ON (a.course_num,a.term,a.section_num,a.category_name) =
                 (c.course_num,c.term,c.section_num,c.name)
            WHERE c.course_num=? AND c.term=? AND c.section_num=?
            ORDER BY c.name,a.name
            """;
    static final String STUDENTS = """
            SELECT s.username,s.student_id,s.last_name,s.first_name
            FROM ENROLLMENT e JOIN STUDENT s USING (student_id)
            WHERE e.course_num=? AND e.term=? AND e.section_num=?
              AND LOCATE(LOWER(?),LOWER(CONCAT(s.username,' ',s.first_name,' ',s.last_name,' ',
                                               s.last_name,' ',s.first_name))) > 0
            ORDER BY s.last_name,s.first_name,s.username
            """;

    //Builds per-category totals and weighted percentages for the selected roster
    private static final String REPORT_CTES = """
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
            """;
    private static final String REPORT_ROSTER = """
            WITH roster AS (
                SELECT e.*,s.username,s.first_name,s.last_name
                FROM ENROLLMENT e JOIN STUDENT s USING (student_id)
                WHERE e.course_num=? AND e.term=? AND e.section_num=?
            """;
    static final String GRADEBOOK = REPORT_ROSTER + REPORT_CTES + """
            SELECT r.username,r.student_id,r.last_name,r.first_name,t.total_grade,t.attempted_grade
            FROM roster r JOIN totals t USING (enrollment_id)
            ORDER BY r.last_name,r.first_name,r.username
            """;
    static final String STUDENT_GRADES = REPORT_ROSTER + " AND s.username=?\n" + REPORT_CTES + """
            SELECT d.category,d.weight,d.assignment,d.max_points,d.points,
                   s.earned,s.possible,s.attempted,t.total_grade,t.attempted_grade
            FROM detail d JOIN subtotals s ON s.enrollment_id=d.enrollment_id AND s.category <=> d.category
            JOIN totals t ON t.enrollment_id=d.enrollment_id
            ORDER BY d.category,d.assignment
            """;

    //Runs a fixed class report and preserves SQL nulls for display
    List<String[]> report(String sql, ClassInfo key, String filter) throws SQLException {
        List<String[]> rows = new ArrayList<>();
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            setClass(statement, 1, key);
            if (filter != null) {
                statement.setString(4, filter);
            }
            try (ResultSet results = statement.executeQuery()) {
                int columns = results.getMetaData().getColumnCount();
                while (results.next()) {
                    String[] row = new String[columns];
                    for (int i = 0; i < columns; i++) {
                        row[i] = results.getString(i + 1);
                    }
                    rows.add(row);
                }
            }
        }
        return rows;
    }

    //Records or replaces a grade and returns the assignment maximum
    double grade(ClassInfo key, String assignment, String username, double points) throws SQLException {
        String lookup = """
                SELECT a.max_points,e.enrollment_id FROM ASSIGNMENT a
                LEFT JOIN ENROLLMENT e ON (e.course_num,e.term,e.section_num) =
                     (a.course_num,a.term,a.section_num)
                     AND e.student_id=(SELECT student_id FROM STUDENT WHERE username=?)
                WHERE a.course_num=? AND a.term=? AND a.section_num=? AND a.name=? FOR UPDATE
                """;
        String save = """
                INSERT INTO GRADES (course_num,term,section_num,enrollment_id,name,points)
                VALUES (?,?,?,?,?,?) ON DUPLICATE KEY UPDATE points=?
                """;
        connection.setAutoCommit(false);
        try {
            double maximum;
            int enrollment;
            try (PreparedStatement statement = connection.prepareStatement(lookup)) {
                statement.setString(1, username);
                setClass(statement, 2, key);
                statement.setString(5, assignment);
                try (ResultSet results = statement.executeQuery()) {
                    if (!results.next()) {
                        throw new IllegalArgumentException("assignment does not exist in the selected class");
                    }
                    maximum = results.getDouble(1);
                    enrollment = results.getInt(2);
                    if (results.wasNull()) {
                        throw new IllegalArgumentException("student is not enrolled in the selected class");
                    }
                }
            }
            try (PreparedStatement statement = connection.prepareStatement(save)) {
                setClass(statement, 1, key);
                statement.setInt(4, enrollment);
                statement.setString(5, assignment);
                statement.setDouble(6, points);
                statement.setDouble(7, points);
                statement.executeUpdate();
            }
            connection.commit();
            return maximum;
        } catch (SQLException | RuntimeException failure) {
            connection.rollback();
            throw failure;
        } finally {
            connection.setAutoCommit(true);
        }
    }

    //Sets the course term and section parameters for a selected class
    private static void setClass(PreparedStatement ps,int start,ClassInfo key) throws SQLException {
        ps.setString(start,key.course()); ps.setString(start+1,key.term()); ps.setInt(start+2,key.section());
    }
    //Converts the current result row into a ClassInfo record
    private static ClassInfo classInfo(ResultSet rs) throws SQLException {
        return new ClassInfo(rs.getString("course_number"),rs.getString("term"),rs.getInt("section_number"),
                rs.getString("description"),rs.getInt("students"));
    }
}
