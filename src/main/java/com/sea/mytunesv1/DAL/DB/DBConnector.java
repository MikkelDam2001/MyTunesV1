package com.sea.mytunesv1.DAL.DB;

// SQL imports
import com.microsoft.sqlserver.jdbc.SQLServerDataSource;
import com.microsoft.sqlserver.jdbc.SQLServerException;

// Java imports
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.sql.Connection;
import java.util.Properties;

public class DBConnector {
    private static final String PROP_FILE = "config/database.settings";
    private SQLServerDataSource dataSource;

    public DBConnector() throws IOException {

        //loader databaseProperties med vores fil.
        Properties databaseProperties = new Properties();
        databaseProperties.load(new FileInputStream(new File(PROP_FILE)));

        //finder navnene og koderne i vores fil.
        dataSource = new SQLServerDataSource();
        dataSource.setServerName(databaseProperties.getProperty("Server"));
        dataSource.setDatabaseName(databaseProperties.getProperty("Database"));
        dataSource.setUser(databaseProperties.getProperty("User"));
        dataSource.setPassword(databaseProperties.getProperty("Password"));
        dataSource.setPortNumber(Integer.parseInt(databaseProperties.getProperty("Port"))); // magic numbers
        dataSource.setTrustServerCertificate(true);
    }

    //Her får man connection til serveren, ud fra de allerede givet properties. server, database, user...
    public Connection getConnection() throws SQLServerException {
        return dataSource.getConnection();
    }


    //main bruges som en lille test om properties filen kan indlæses, at databaseoplysninger er korrekte, og at man kan oprette forbindelse til serveren
    public static void main(String[] args) throws Exception {
        DBConnector databaseConnector = new DBConnector();

        try (Connection connection = databaseConnector.getConnection()) {
            System.out.println("Is it open? " + !connection.isClosed());
        } //checker om forbindelsen til databasen er åben
    }

}
