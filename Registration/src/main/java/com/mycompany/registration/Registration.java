/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package com.mycompany.registration;

/**
 *
 * @author Student
 */

import java.util.Scanner;






public class Registration {
    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);
        Login user = new Login();
        Message msg = new Message();

        
        int choice;

        do {
            System.out.println("\n=== MENU ===");
            System.out.println("1. Register");
            System.out.println("2. Login");
            System.out.println("3. Exit");
            System.out.print("Choose option: ");

            choice = sc.nextInt();
            sc.nextLine(); // FIX for Scanner (important!)

            switch (choice) {
                case 1:
                    user.register(sc);
                    break;

                case 2:
                    user.login(sc);
                    break;

                case 3:
                    System.out.println("Goodbye!");
                    break;

                default:
                    System.out.println("Invalid choice.");
            }

        } while (choice != 3);
        
        

        sc.close();
        
        //if(user.login(sc)){}
    }
}