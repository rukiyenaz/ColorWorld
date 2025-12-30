package colorgame; // Paket adın neyse onu yaz

import java.sql.*;

public class DataBaseManager {

    private static final String DB_URL = "jdbc:sqlite:oyun_verileri.db";

    public DataBaseManager() {
        createTable();
    }

    private Connection connect() {
        Connection conn = null;
        try {
            conn = DriverManager.getConnection(DB_URL);
        } catch (SQLException e) {
            System.out.println("Connection Error: " + e.getMessage());
        }
        return conn;
    }

    private void createTable() {
        String sql = "CREATE TABLE IF NOT EXISTS oyun_skorlari ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT,"
                + "oyun_adi TEXT NOT NULL,"      
                + "oyuncu_adi TEXT,"          
                + "level INTEGER,"          
                + "skor INTEGER,"          
                + "sure INTEGER,"            
                + "tarih TEXT DEFAULT CURRENT_TIMESTAMP"
                + ");";

        try (Connection conn = connect();
             Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
        } catch (SQLException e) {
            System.out.println("Create table error: " + e.getMessage());
        }
    }

    public void saveData(String gameName, String userName, int level, int score, int time) {
        String sql = "INSERT INTO oyun_skorlari(oyun_adi, oyuncu_adi, level, skor, sure) VALUES(?,?,?,?,?)";

        try (Connection conn = connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, gameName);
            pstmt.setString(2, userName);
            pstmt.setInt(3, level);
            pstmt.setInt(4, score);
            pstmt.setInt(5, time);
            
            pstmt.executeUpdate();
            System.out.println(gameName + " save data!");
            
        } catch (SQLException e) {
            System.out.println("Save data error: " + e.getMessage());
        }
    }
    
    public void showData() {
        String sql = "SELECT * FROM oyun_skorlari";

        try (Connection conn = connect();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            System.out.println("--- DATABASE ---");
            System.out.println("ID | GAME | USER | LEVEL | SCORE | TIME");
            
            while (rs.next()) {
                System.out.println(
                    rs.getInt("id") + " | " +
                    rs.getString("oyun_adi") + " | " +
                    rs.getString("oyuncu_adi") + " | " +
                    rs.getInt("level") + " | " +
                    rs.getInt("skor") + " | " +
                    rs.getInt("sure")
                );
            }
            System.out.println("----------------------------");

        } catch (SQLException e) {
            System.out.println("Okuma hatası: " + e.getMessage());
        }
    }
    
   
    public int getBestScore(String gameName, String userName) {
        int bestScore = 0;
        String sql = "SELECT MAX(skor) FROM oyun_skorlari WHERE oyun_adi = ? AND oyuncu_adi = ?";

        try (Connection conn = connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, gameName);
            pstmt.setString(2, userName);
            
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                bestScore = rs.getInt(1);
            }
        } catch (SQLException e) {
            System.out.println("Read score error: " + e.getMessage());
        }
        return bestScore;
    }
    
    public int getBestTime(String gameName, String userName) {
        int bestTime = 0;
        String sql = "SELECT MIN(sure) FROM oyun_skorlari WHERE oyun_adi = ? AND oyuncu_adi = ? AND sure > 0";

        try (Connection conn = connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, gameName);
            pstmt.setString(2, userName);
            
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                bestTime = rs.getInt(1); 
            }
        } catch (SQLException e) {
            System.out.println("Time is not found!: " + e.getMessage());
        }
        return bestTime;
    }

}