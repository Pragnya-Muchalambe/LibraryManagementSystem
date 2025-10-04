package com.library;
import java.sql.*;
import java.util.Scanner;

class Book{
	int id;
	String author;
	String title;
	boolean isIssued;
	
	Book(int id, String title, String author, boolean isIssued){
		this.id = id;
		this.author = author;
		this.title = title;
		this.isIssued = isIssued;
	}
	public String toString() {
		return id + "." + title +" by "+ author + (isIssued? "[ Issued]" :"[ Avaliable]");
	}
}
public class LibrarySytem {
		static final String DB_URL = "jdbc:mysql://localhost:3306/library_db";
		static final String DB_username = "root";
		static final String DB_password = "Prag@2005";
		
		static Scanner sc = new Scanner(System.in);
		
		static Connection getConnection() throws SQLException{
			return DriverManager.getConnection(DB_URL, DB_username, DB_password);
		}
		public static void main(String[] args) {
			try {
			Connection conn = getConnection();
			System.out.println("Database connected successfully");
			conn.close();
			}
			catch(SQLException e) {
				System.out.println("Connection failed :"+e.getMessage());
			}
			
			while(true) {
				System.out.println("\n📚 Library Menu:");
	            System.out.println("1. Add Book");
	            System.out.println("2. View All Books");
	            System.out.println("3. Issue Book");
	            System.out.println("4. Return Book");
	            System.out.println("5. Exit");
	            System.out.print("Choose an option: ");
	            int choice = sc.nextInt();
	            sc.nextLine();
	            
	            switch (choice) {
	            case 1:
	                addBook();
	                break;
	            case 2:
	                viewBooks();
	                break;
	            case 3:
	                issueBook();
	                break;
	            case 4:
	                returnBook();
	                break;
	            case 5:
	                System.out.println("✅ Exiting...");
	                return;
	            default:
	                System.out.println("❌ Invalid choice.");
	                break;
	            }
			}
		}
		
		static void addBook() {
			 System.out.print("Enter book title: ");
		        String title = sc.nextLine();
		        System.out.print("Enter author name: ");
		        String author = sc.nextLine();
		        
		        String sql = "INSERT INTO books (title, author, is_issued) VALUES (?, ?, ?)";
		        
		        try (Connection conn = getConnection();
		             PreparedStatement pstmt = conn.prepareStatement(sql)) {
		            
		            pstmt.setString(1, title);
		            pstmt.setString(2, author);
		            pstmt.setBoolean(3, false);
		            
		            pstmt.executeUpdate();
		            System.out.println("Book added to database.");
		            
		        } catch (SQLException e) {
		            System.out.println("❌ Error adding book: " + e.getMessage());
		        }
		}
		static void viewBooks() {
	        String sql = "SELECT * FROM books";
	        
	        try (Connection conn = getConnection();
	             Statement stmt = conn.createStatement();
	             ResultSet rs = stmt.executeQuery(sql)) {
	            
	            if (!rs.isBeforeFirst()) {
	                System.out.println("No books in library.");
	                return;
	            }
	            
	            System.out.println("\n📖 Book List:");
	            while (rs.next()) {
	                int id = rs.getInt("id");
	                String title = rs.getString("title");
	                String author = rs.getString("author");
	                boolean isIssued = rs.getBoolean("is_issued");
	                
	                Book book = new Book(id, title, author, isIssued);
	                System.out.println(book);
	            }
	            
	        } catch (SQLException e) {
	            System.out.println("❌ Error viewing books: " + e.getMessage());
	        }
	    }
	    
	    static void issueBook() {
	        System.out.print("Enter book title to issue: ");
	        String title = sc.nextLine();
	        
	        String sql = "UPDATE books SET is_issued = TRUE WHERE LOWER(title) = LOWER(?) AND is_issued = FALSE";
	        
	        try (Connection conn = getConnection();
	             PreparedStatement pstmt = conn.prepareStatement(sql)) {
	            
	            pstmt.setString(1, title);
	            int rowsAffected = pstmt.executeUpdate();
	            
	            if (rowsAffected > 0) {
	                System.out.println("✅ Book issued.");
	            } else {
	                System.out.println("❌ Book not available or already issued.");
	            }
	            
	        } catch (SQLException e) {
	            System.out.println("❌ Error issuing book: " + e.getMessage());
	        }
	    }
	    
	    static void returnBook() {
	        System.out.print("Enter book title to return: ");
	        String title = sc.nextLine();
	        
	        String sql = "UPDATE books SET is_issued = FALSE WHERE LOWER(title) = LOWER(?) AND is_issued = TRUE";
	        
	        try (Connection conn = getConnection();
	             PreparedStatement pstmt = conn.prepareStatement(sql)) {
	            
	            pstmt.setString(1, title);
	            int rowsAffected = pstmt.executeUpdate();
	            
	            if (rowsAffected > 0) {
	                System.out.println("✅ Book returned.");
	            } else {
	                System.out.println("❌ Book not found or not issued.");
	            }
	            
	        } catch (SQLException e) {
	            System.out.println("❌ Error returning book: " + e.getMessage());
	        }
	    }
}
