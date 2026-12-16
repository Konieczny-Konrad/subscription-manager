package com.konrad;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class SubscriptionDAO {

    public void addSubscription(Subscription sub){
        String sql = "INSERT subscriptions (name, amount, currency, billing_cycle, next_payment_date, category, is_active)"+
                "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try(Connection conn = DataBaseConnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql)){

            stmt.setString(1, sub.getName());
            stmt.setBigDecimal(2, sub.getAmount());
            stmt.setString(3, sub.getCurrency());
            stmt.setString(4, sub.getBillingCycle());
            stmt.setDate(5, Date.valueOf(sub.getNextPaymentDate()));
            stmt.setString(6, sub.getCategory());
            stmt.setBoolean(7, sub.isIs_active());

            stmt.executeUpdate();
            System.out.println("Dodano subskrypcję: " + sub.getName());
        }catch (SQLException e){
            System.out.println("Błąd podczas dodania subskrypcji: ");
            e.printStackTrace();
        }
    }

    public List<Subscription> getAllSubscription(){
        List<Subscription> subscriptions = new ArrayList<>();
        String sql = "SELECT * FROM subscriptions ORDER BY next_payment_date ASC";

        try (Connection conn = DataBaseConnection.getConnection();
        PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()){

            while(rs.next()){
                Subscription sub = new Subscription(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getBigDecimal("amount"),
                        rs.getString("currency"),
                        rs.getString("billing_cycle"),
                        rs.getDate("next_payment_date").toLocalDate(),
                        rs.getString("category"),
                        rs.getBoolean("is_active")
                );
                subscriptions.add(sub);
            }
        }catch(SQLException e){
            System.out.println("Błąd podczas pobierania subskrypcji: ");
            e.printStackTrace();
        }
        return subscriptions;
    }

    public void updateSubscription(Subscription sub){
        String sql = "UPDATE subscriptions SET name = ?, amount = ?, currency = ?, " +
        "billing_cycle = ?, next_payment_date = ?, category = ?, is_active = ? " +
        "WHERE id = ?";

        try(Connection conn = DataBaseConnection.getConnection();
        PreparedStatement stmt = conn.prepareStatement(sql)){
            stmt.setString(1, sub.getName());
            stmt.setBigDecimal(2, sub.getAmount());
            stmt.setString(3, sub.getCurrency());
            stmt.setString(4, sub.getBillingCycle());
            stmt.setDate(5, Date.valueOf((sub.getNextPaymentDate())));
            stmt.setString(6, sub.getCategory());
            stmt.setBoolean(7, sub.isIs_active());
            stmt.setInt(8, sub.getId());

            int rowsAffected = stmt.executeUpdate();
            if(rowsAffected > 0){
                System.out.println("Zaktualizowano subskrypcję o ID: " + sub.getId());
            }else{
                System.out.println("Nie znaleziono subskrypcji o ID: " + sub.getId());
            }
        }catch(SQLException e){
            System.out.println("Błąd podczas aktualizacji subskrypcji: ");
            e.printStackTrace();
        }

    }

    public void deleteSubscription(int id){
        String sql = "DELETE FROM subscriptions WHERE id = ?";

        try(Connection conn = DataBaseConnection.getConnection();
        PreparedStatement stmt = conn.prepareStatement(sql)){
            stmt.setInt(1, id);

            int rowsAffected = stmt.executeUpdate();
            if(rowsAffected > 0){
                System.out.println("Usunięto subskrypcję o ID: " + id);
            }else{
                System.out.println("Nie znaleziono subskrypcji o ID: "+ id);
            }
        }catch(SQLException e){
            System.out.println("Błąd podczas usuwania subskrypcji: ");
            e.printStackTrace();
        }
    }

    public Subscription getSubscriptionById(int id) {
        String sql = "SELECT * FROM subscriptions WHERE id = ?";

        try (Connection conn = DataBaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return new Subscription(
                            rs.getInt("id"),
                            rs.getString("name"),
                            rs.getBigDecimal("amount"),
                            rs.getString("currency"),
                            rs.getString("billing_cycle"),
                            rs.getDate("next_payment_date").toLocalDate(),
                            rs.getString("category"),
                            rs.getBoolean("is_active")
                    );
                }
            }
        } catch (SQLException e) {
            System.out.println("Błąd podczas pobierania subskrypcji o ID: " + id);
            e.printStackTrace();
        }
        return null;
    }

    public void updateNextPaymentDate(int id, LocalDate date){
        String sql = "UPDATE subscriptions SET next_payment_date = ? WHERE id = ?";

        try(Connection conn = DataBaseConnection.getConnection();
        PreparedStatement stmt = conn.prepareStatement(sql)){
            stmt.setDate(1, Date.valueOf(date));
            stmt.setInt(2, id);

            int rowsAffected = stmt.executeUpdate();
            if(rowsAffected > 0){
                System.out.println("Zaktualizowano subskrypcję o ID: " + id);
            }else{
                System.out.println("Nie znaleziono subskrypcji o ID: " + id);
            }
        }catch(SQLException e){
            System.out.println("Nie udało się zaaktualizować subskrypcji o ID: "+ id);
        }
    }



}
