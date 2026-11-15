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
