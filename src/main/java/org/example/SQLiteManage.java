package org.example;

import java.io.File;
import java.sql.*;
import java.util.logging.Level;
import java.util.logging.Logger;


public class SQLiteManage implements AutoCloseable {

    private static final Logger LOGGER =
            Logger.getLogger(SQLiteManage.class.getName());

    public static final String TAG_TABLE = "tag";
    public static final String TAG_INFO_TABLE = "tag_info";
    public static final String FAVOURITES_TABLE = "favourite_table";

    private Connection connection;

    public SQLiteManage() {
        connect();
    }

    private void connect() {
        try {
            String os = System.getProperty("os.name").toLowerCase();
            String userHome = System.getProperty("user.home");
            String appDataPath;

            if (os.contains("win")) {
                appDataPath = System.getenv("APPDATA") + "/FileManager/";
            } else if (os.contains("mac")) {
                appDataPath = userHome + "/Library/Application Support/FileManager/";
            } else {
                appDataPath = userHome + "/.local/share/FileManager/";
            }

            File dbFolder = new File(appDataPath + "/");
            if(!(dbFolder.exists())) {
                if (!(dbFolder.mkdirs())) {
                    LOGGER.severe("Failed to create database folder");
                }
            }

            String url = String.format("jdbc:sqlite:%s/main_database.sqlite", appDataPath);
            connection = DriverManager.getConnection(url);

            LOGGER.fine("Database connection established");
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Failed to connect to database", e);
        }
    }

    public void createNewTable(String table) {
        String sql = null;
        if(table.equals(SQLiteManage.TAG_INFO_TABLE)){
        sql = """
                CREATE TABLE IF NOT EXISTS %s (
                 id integer PRIMARY KEY,
                 TagName text NOT NULL,
                 TagColor text NOT NULL,
                 TaggedElements integer NOT NULL
                );""".formatted(SQLiteManage.TAG_INFO_TABLE);
        }else if(table.equals(SQLiteManage.TAG_TABLE)){
            sql = """
                CREATE TABLE IF NOT EXISTS %s (
                 id integer PRIMARY KEY,
                 TagID integer NOT NULL,
                 FilePath text NOT NULL
                );""".formatted(SQLiteManage.TAG_TABLE);
        }else if(table.equals(SQLiteManage.FAVOURITES_TABLE)){
            sql = """
                CREATE TABLE IF NOT EXISTS %s (
                 id integer PRIMARY KEY,
                 isShortcut Boolean NOT NULL,
                 DisplayName text,
                 FolderPath text NOT NULL
                );""".formatted(SQLiteManage.FAVOURITES_TABLE);
        }

        try (Statement stmt = connection.createStatement()) {
            stmt.execute(sql);
            LOGGER.fine("Database table created: " + table);
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Failed to create database table", e);
        }
    }

    public void insertRowIntoFavourites(boolean isShortcut, String displayName, String filePath) {
        String insertSQL = "INSERT INTO %s (isShortcut, DisplayName, FolderPath) VALUES (?,?,?);".formatted(SQLiteManage.FAVOURITES_TABLE);
        try (PreparedStatement preparedStatement = connection.prepareStatement(insertSQL)) {
            preparedStatement.setBoolean(1, isShortcut);
            preparedStatement.setString(2, displayName);
            preparedStatement.setString(3, filePath);
            preparedStatement.execute();
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Failed to insert favourite", e);
        }
    }

    public int insertRowIntoTagInfo(
            String tagName, String tagColor, int taggedElements) {

        String sql = "INSERT INTO %s (TagName, TagColor, TaggedElements) VALUES (?,?,?)"
                .formatted(TAG_INFO_TABLE);

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, tagName);
            statement.setString(2, tagColor);
            statement.setInt(3, taggedElements);
            statement.executeUpdate();

            try (Statement query = connection.createStatement();
                 ResultSet result = query.executeQuery(
                         "SELECT last_insert_rowid()")) {

                if (result.next()) {
                    return Math.toIntExact(result.getLong(1));
                }

                throw new SQLException("No generated tag ID");
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to create tag", e);
        }
    }

    public void insertRowIntoTag(int TagID, String FilePath) {
        String insertSQL = "INSERT INTO %s (TagID, FilePath) VALUES (?,?);\n".formatted(SQLiteManage.TAG_TABLE);
        try (PreparedStatement preparedStatement = connection.prepareStatement(insertSQL)) {
            preparedStatement.setInt(1, TagID);
            preparedStatement.setString(2, FilePath);
            preparedStatement.execute();
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Failed to insert file-tag association", e);
        }
    }

    public void removeFile(String filePath){
        String insertSQL = "DELETE FROM %s WHERE FilePath = ?;".formatted(SQLiteManage.TAG_TABLE);
        try (PreparedStatement preparedStatement = connection.prepareStatement(insertSQL)) {
            preparedStatement.setString(1, filePath);
            preparedStatement.execute();
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Failed to remove file from tag table", e);
        }
        insertSQL = "DELETE from %s where  FolderPath = ?;".formatted(SQLiteManage.FAVOURITES_TABLE);
        try (PreparedStatement preparedStatement = connection.prepareStatement(insertSQL)) {
            preparedStatement.setString(1, filePath);
            preparedStatement.execute();
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Failed to remove file from favourites table", e);
        }
    }

    public void removeFromFavouriteTable(String filePath, boolean isShortcut){
        String insertSQL = "DELETE FROM %s WHERE FolderPath = ? AND isShortcut = ?;".formatted(SQLiteManage.FAVOURITES_TABLE);
        try (PreparedStatement preparedStatement = connection.prepareStatement(insertSQL)) {
            preparedStatement.setString(1, filePath);
            preparedStatement.setBoolean(2, isShortcut);
            preparedStatement.execute();
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Failed to remove favourite or shortcut", e);
        }
    }

    public void removeTagFromFile(String filePath, int tagID){
        String insertSQL = "DELETE FROM %s WHERE FilePath = ? AND TagID = ?;".formatted(SQLiteManage.TAG_TABLE);
        try (PreparedStatement preparedStatement = connection.prepareStatement(insertSQL)) {
            preparedStatement.setString(1, filePath);
            preparedStatement.setInt(2, tagID);
            preparedStatement.execute();
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Failed to remove tag from file", e);
        }
    }

    public void deleteTag(String tagName, int tagId){
        String insertSQL = "DELETE FROM %s WHERE TagName = ?;".formatted(SQLiteManage.TAG_INFO_TABLE);
        try (PreparedStatement preparedStatement = connection.prepareStatement(insertSQL)) {
            preparedStatement.setString(1, tagName);
            preparedStatement.execute();
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Failed to delete tag information", e);
        }
        String insertSQL_2 = "DELETE FROM %s WHERE TagID = ?;".formatted(SQLiteManage.TAG_TABLE);
        try (PreparedStatement preparedStatement = connection.prepareStatement(insertSQL_2)) {
            preparedStatement.setInt(1, tagId);
            preparedStatement.execute();
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Failed to delete file-tag associations", e);
        }
    }
    public boolean checkTableExist(String name) {
        String checkSQL = "SELECT * FROM sqlite_master WHERE type='table' AND name=?;";
        try (PreparedStatement preparedStatement = connection.prepareStatement(checkSQL)) {
            preparedStatement.setString(1, name);
            ResultSet rs = preparedStatement.executeQuery();
            return rs.next();
        } catch (SQLException e) {
            LOGGER.log(Level.WARNING, "Failed to check whether table exists", e);
        }
        return false;
    }

    public ResultSet getTableContent(String table){
        String sql = "SELECT * FROM %s".formatted(table);

        try {
            Statement stmt = connection.createStatement();
            ResultSet rs = stmt.executeQuery(sql);
            return rs;
        }catch (Exception e){
            LOGGER.log(Level.WARNING, "Failed to retrieve table content", e);
        }
        return null;
    }

    @Override
    public void close() {
        closeConnection();
    }

    public void closeConnection() {
        try {
            if (connection != null) {
                connection.close();
            }
        } catch (SQLException e) {
            LOGGER.log(Level.WARNING, "Failed to close database connection", e);
        }
    }
}