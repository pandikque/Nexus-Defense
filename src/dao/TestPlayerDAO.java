package dao;

import java.sql.SQLException;
import model.Player;

public class TestPlayerDAO {

    public static void main(String[] args) {

        PlayerDAO playerDAO = new PlayerDAO();

        try {

            // Menambahkan pemain
            Player player = playerDAO.addPlayer("PlayerTest");

            if (player != null) {
                System.out.println("Pemain berhasil ditambahkan!");
                System.out.println("ID: " + player.getPlayerId());
                System.out.println("Username: " + player.getUsername());
                System.out.println("Credits: " + player.getCredits());
            }

            // Mengambil pemain berdasarkan username
            Player foundPlayer =
                    playerDAO.getPlayerByUsername("PlayerTest");

            if (foundPlayer != null) {
                System.out.println("\nPemain ditemukan!");
                System.out.println("Username: " + foundPlayer.getUsername());
            }

        } catch (SQLException e) {
            System.out.println("Terjadi kesalahan database!");
            e.printStackTrace();
        }
    }
}