import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConnectionDB {
     public static Connection openConnection(){
         Connection connection = null;

         try {
             Class.forName("com.mysql.cj.jdbc.Driver");
         } catch (ClassNotFoundException e) {
             throw new RuntimeException(e);
         }
         try {
             connection = DriverManager.getConnection("jdbc:mysql://localhost:3306/test2?createDatabaseIfnotExists","root","0991");
         } catch (SQLException e) {
             throw new RuntimeException(e);
         }
      return connection ;
     }
     public static void closeConnection(Connection connection){
         try {
             if(connection != null){
                connection.close();
             }
         } catch (Exception e) {
             throw new RuntimeException(e);
         }
     }

    static void main(String[] args) {
        Connection con = openConnection();
        System.out.println("Connection opened");
        ConnectionDB.closeConnection(con);
    }

}
