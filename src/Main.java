import com.microsoft.sqlserver.jdbc.SQLServerDataSource;

import javax.sql.DataSource;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {

        // kreiranje DataSource objekta
        DataSource dataSource = createDataSource();

        ArrayList<String> drzave = new ArrayList<>(10);

        System.out.println("Unesite 10 novih drzava: ");
        Scanner sc = new Scanner(System.in);
        for (int i = 0; i < 10; i++) {
            System.out.print("Drzava " + (i + 1) + ": ");
            String drzava = sc.nextLine();
            drzave.add(drzava);
        }
        System.out.println(drzave);

        String sql = "INSERT INTO Drzava (Naziv) VALUES (?)";
        String procedure = "{call UkloniSvePovise45}";

        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql))
        {
            for (String drzava : drzave) {
                statement.setString(1, drzava);
                statement.executeUpdate();
            }
            System.out.println("Sve drzave uspjesno dodane.");
            try (CallableStatement callableStatement =
                         connection.prepareCall(procedure)) {
                callableStatement.execute();
                System.out.println("Procedura uspjesno pozvana.");
            }
        }
        catch (SQLException e) {

            e.printStackTrace();
        }

        sc.close();
    }

    private static DataSource createDataSource() {

        SQLServerDataSource dataSource =
                new SQLServerDataSource();

        dataSource.setServerName("localhost");
        dataSource.setPortNumber(55242);
        dataSource.setDatabaseName("AdventureWorksOBP");

        dataSource.setUser("sa");
        dataSource.setPassword("SQL");

        dataSource.setEncrypt(true);
        dataSource.setTrustServerCertificate(true);

        return dataSource;
    }
}