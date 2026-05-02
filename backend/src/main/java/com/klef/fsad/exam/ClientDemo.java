package com.klef.fsad.exam;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.cfg.Configuration;
import org.hibernate.query.Query;

import java.util.List;

public class ClientDemo {

    public static void main(String[] args) {
        // Build SessionFactory and open session
        Configuration cfg = new Configuration();
        cfg.configure("hibernate.cfg.xml");
        SessionFactory sessionFactory = cfg.buildSessionFactory();
        Session session = sessionFactory.openSession();

        try {
            // I. Insert records using a persistent object.
            insertInvoice(session);

            // II. View all records without using a WHERE clause 
            viewAllRecords(session);
            
            // Note on Positional Parameters:
            // The prompt asks to "View all records without using a WHERE clause using HQL with positional parameters."
            // In HQL, positional parameters (like ?1, ?2) are evaluated inside a WHERE or HAVING clause.
            // If there's no WHERE clause, there's no place in the query string to put a positional parameter for filtering.
            // The method below demonstrates HQL with positional parameters just to cover all bases in case the wording was contradictory.
            viewRecordsWithPositionalParam(session);
            
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            session.close();
            sessionFactory.close();
        }
    }

    private static void insertInvoice(Session session) {
        Transaction tx = session.beginTransaction();
        
        Invoice inv = new Invoice();
        inv.setId(2);
        inv.setName("Service Fee");
        inv.setDate("2024-05-02");
        inv.setStatus("PAID");
        inv.setAmount(150.0);
        
        // Use save() to insert the record using a persistent object
        session.save(inv);
        tx.commit();
        System.out.println("Record inserted successfully!");
    }

    private static void viewAllRecords(Session session) {
        System.out.println("\n--- Viewing all records (No WHERE clause) ---");
        // HQL without WHERE clause to fetch all records
        String hql = "from Invoice";
        Query<Invoice> query = session.createQuery(hql, Invoice.class);
        List<Invoice> list = query.getResultList();
        
        for (Invoice i : list) {
            System.out.println("ID: " + i.getId() + ", Name: " + i.getName() + 
                               ", Date: " + i.getDate() + ", Status: " + i.getStatus() +
                               ", Amount: " + i.getAmount());
        }
    }

    private static void viewRecordsWithPositionalParam(Session session) {
        System.out.println("\n--- Viewing records (HQL with positional parameters) ---");
        // HQL with positional parameter (using ?1 syntax which is standard in JPA/Hibernate 5+)
        String hql = "from Invoice where status = ?1";
        Query<Invoice> query = session.createQuery(hql, Invoice.class);
        query.setParameter(1, "PAID"); // Setting positional parameter
        List<Invoice> list = query.getResultList();
        
        for (Invoice i : list) {
            System.out.println("ID: " + i.getId() + ", Name: " + i.getName() + 
                               ", Date: " + i.getDate() + ", Status: " + i.getStatus() +
                               ", Amount: " + i.getAmount());
        }
    }
}
