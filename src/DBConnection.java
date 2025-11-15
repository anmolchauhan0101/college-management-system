import java.sql.*;
public class DBConnection 
{
    static Connection con;
    public static Connection getConnection() 
    {
        try 
        {
            if (con == null || con.isClosed()) 
            {
                Class.forName("com.mysql.cj.jdbc.Driver");
                con = DriverManager.getConnection(
                    "jdbc:mysql://localhost:3306/college_db",
                    "root",                    
                    "anmol0001"                       
                );
                System.out.println("✅ Database Connected Successfully!");
            }
        } catch (Exception e) 
        {
            e.printStackTrace();
        }
        return con;
    }
}
