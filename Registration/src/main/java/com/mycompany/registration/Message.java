/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.registration;
import java.util.Random;
import java.util.Scanner;
import java.util.ArrayList;

/**
 *
 * @author Student
 */


public class Message {

  
    private final Random random = new Random();
    private int    messageID;
    private int    numMessage = 0;
    private String recipient;
    private String message;

    // Part 3 arrays — populated dynamically during the session
    private final ArrayList<String> sentMessages        = new ArrayList<>();
    private final ArrayList<String> disregardedMessages = new ArrayList<>();
    private final ArrayList<String> storedMessages      = new ArrayList<>();
    private final ArrayList<String> messageHashes       = new ArrayList<>();
    private final ArrayList<String> messageIDs          = new ArrayList<>();

    // Recipient parallel arrays (index mirrors sentMessages / storedMessages)
    private final ArrayList<String> sentRecipients   = new ArrayList<>();
    private final ArrayList<String> storedRecipients = new ArrayList<>();

    
    public boolean checkMessageID() {
        String n = Integer.toString(messageID);
        return n.length() <= 10;
    }

    
    public boolean messageRequirements(String msg) {
        return msg.length() <= 250;
    }

    
    public String checkRecipientCell(String number) {
        if (number.length() == 12 && number.startsWith("+27")) {
            return "Cell phone number successfully captured.";
        }
        return "Cell phone number is incorrectly formatted or does not contain "
             + "an international code. Please correct the number and try again.";
    }

    
    public String createMessageHash(String messageText, int id) {
        String[] words    = messageText.trim().split("\\s+");
        String firstWord  = words.length > 0 ? words[0]                  : "";
        String lastWord   = words.length > 1 ? words[words.length - 1]   : firstWord;

        // Strip non-alphanumeric characters for a clean hash
        firstWord = firstWord.replaceAll("[^a-zA-Z0-9]", "");
        lastWord  = lastWord.replaceAll("[^a-zA-Z0-9]",  "");

        String idStr    = Integer.toString(id);
        String twoDigits = idStr.length() >= 2 ? idStr.substring(0, 2) : idStr;

        return (twoDigits + ":" + numMessage + ":" + firstWord + lastWord).toUpperCase();
    }

    public void loadStoredMessagesFromJSON() {
        System.out.println("(In-memory mode: no file to load. "
                + "Stored messages are kept in memory for this session.)");
    }

    
    public void sentMessage(Scanner sc) {
        System.out.println("'999' to Quit");
        System.out.print("How many messages would you like to send? ");
        int msgAmount = sc.nextInt();
        sc.nextLine();

        if (msgAmount == 999) {
            return;
        }

        numMessage = msgAmount;

        for (int i = 0; i < msgAmount; i++) {
            messageID = random.nextInt(1_000_000_000, 2_000_000_000);

            if (!checkMessageID()) {
                System.out.println("Generated message ID is invalid — skipping.");
                continue;
            }

            System.out.println("\nMessage " + (i + 1) + " of " + msgAmount);
            System.out.println("Messages left: " + (msgAmount - i));
            System.out.println("Message ID: " + messageID + "\n");

            // --- Recipient ---
            System.out.print("Enter recipient number (+27...): ");
            recipient = sc.nextLine();
            System.out.println(checkRecipientCell(recipient));

            // --- Message body ---
            System.out.print("Type your message (max 250 chars): ");
            message = sc.nextLine();

            while (!messageRequirements(message)) {
                int excess = message.length() - 250;
                System.out.println("Message exceeds 250 characters by " + excess
                        + "; please reduce the size.");
                System.out.print("Type: ");
                message = sc.nextLine();
            }

            String hash = createMessageHash(message, messageID);

            // --- Send/Disregard/Store menu ---
            System.out.println("\n1. Send Message");
            System.out.println("2. Disregard Message");
            System.out.println("3. Store Message");
            System.out.print("\nChoice: ");
            int choice = sc.nextInt();
            sc.nextLine();

            switch (choice) {
                case 1 -> {
                    sentMessages.add(message);
                    sentRecipients.add(recipient);
                    messageHashes.add(hash);
                    messageIDs.add(Integer.toString(messageID));
                    System.out.println("Message successfully sent.");
                    System.out.println("Message Hash: " + hash);
                }
                case 2 -> {
                    System.out.println("Press 0 to delete the message.");
                    int del = sc.nextInt();
                    sc.nextLine();
                    if (del == 0) {
                        disregardedMessages.add(message);
                        System.out.println("Message disregarded.");
                    }
                }
                case 3 -> {
                    storedMessages.add(message);
                    storedRecipients.add(recipient);
                    messageHashes.add(hash);
                    messageIDs.add(Integer.toString(messageID));
                    System.out.println("Message successfully stored.");
                }
                default -> System.out.println("Invalid input.");
            }

            System.out.println();
        }

        System.out.println("All " + msgAmount + " messages processed. "
                + "Total messages sent: " + sentMessages.size());
    }

   
    public void storedMessagesMenu(Scanner sc) {
        int choice;

        do {
            System.out.print("""

                    === STORED MESSAGES MENU ===
                    1. Display sender and recipient of all stored messages
                    2. Display the longest stored message
                    3. Search by Message ID
                    4. Search messages by recipient
                    5. Delete a message using its hash
                    6. Display full message report
                    7. Back to main menu

                    Choice:\s""");

            choice = sc.nextInt();
            sc.nextLine();

            switch (choice) {
                case 1 -> displaySenderRecipient();
                case 2 -> displayLongestMessage();
                case 3 -> {
                    System.out.print("Enter Message ID to search: ");
                    String id = sc.nextLine();
                    System.out.println(searchByMessageID(id));
                }
                case 4 -> {
                    System.out.print("Enter recipient number to search: ");
                    String rec = sc.nextLine();
                    searchByRecipient(rec);
                }
                case 5 -> {
                    System.out.print("Enter Message Hash to delete: ");
                    String hash = sc.nextLine();
                    System.out.println(deleteMessageByHash(hash));
                }
                case 6 -> displayReport();
                case 7 -> System.out.println("Returning to main menu...");
                default -> System.out.println("Invalid input.");
            }

        } while (choice != 7);
    }

   
    public void displaySenderRecipient() {
        if (storedMessages.isEmpty()) {
            System.out.println("No stored messages.");
            return;
        }
        System.out.println("\n=== SENDER & RECIPIENT OF STORED MESSAGES ===");
        for (int i = 0; i < storedMessages.size(); i++) {
            String rec = i < storedRecipients.size() ? storedRecipients.get(i) : "Unknown";
            System.out.println((i + 1) + ". From: You  →  To: " + rec);
        }
    }

    
    public String getLongestMessage() {
        ArrayList<String> all = new ArrayList<>();
        all.addAll(sentMessages);
        all.addAll(storedMessages);

        if (all.isEmpty()) {
            return "No messages available.";
        }

        String longest = all.get(0);
        for (String m : all) {
            if (m.length() > longest.length()) {
                longest = m;
            }
        }
        return longest;
    }

   
    public void displayLongestMessage() {
        System.out.println("\nLongest message:\n" + getLongestMessage());
    }

   
    public String searchByMessageID(String id) {
        for (int i = 0; i < messageIDs.size(); i++) {
            if (messageIDs.get(i).equals(id)) {
               
                if (i < sentMessages.size()) {
                    return sentMessages.get(i);
                }
                int storedIdx = i - sentMessages.size();
                if (storedIdx < storedMessages.size()) {
                    return storedMessages.get(storedIdx);
                }
            }
        }
        return "Message ID not found.";
    }

    
    public void searchByRecipient(String recipientNumber) {
        boolean found = false;
        System.out.println("\nMessages for recipient: " + recipientNumber);

        for (int i = 0; i < sentMessages.size(); i++) {
            if (i < sentRecipients.size()
                    && sentRecipients.get(i).equals(recipientNumber)) {
                System.out.println(" [Sent]   " + sentMessages.get(i));
                found = true;
            }
        }
        for (int i = 0; i < storedMessages.size(); i++) {
            if (i < storedRecipients.size()
                    && storedRecipients.get(i).equals(recipientNumber)) {
                System.out.println(" [Stored] " + storedMessages.get(i));
                found = true;
            }
        }

        if (!found) {
            System.out.println("No messages found for this recipient.");
        }
    }

    /**
     * Returns all messages (sent + stored) for a given recipient as a list.
     * Used by unit tests to assert specific values.
     *
     * @param recipientNumber the number to search for
     * @return list of matching message bodies
     */
    public ArrayList<String> getMessagesByRecipient(String recipientNumber) {
        ArrayList<String> results = new ArrayList<>();
        for (int i = 0; i < sentMessages.size(); i++) {
            if (i < sentRecipients.size()
                    && sentRecipients.get(i).equals(recipientNumber)) {
                results.add(sentMessages.get(i));
            }
        }
        for (int i = 0; i < storedMessages.size(); i++) {
            if (i < storedRecipients.size()
                    && storedRecipients.get(i).equals(recipientNumber)) {
                results.add(storedMessages.get(i));
            }
        }
        return results;
    }

   
    public String deleteMessageByHash(String hash) {
        for (int i = 0; i < messageHashes.size(); i++) {
            if (messageHashes.get(i).equalsIgnoreCase(hash)) {
                String body;

               
                if (i < sentMessages.size()) {
                    body = sentMessages.remove(i);
                    if (i < sentRecipients.size()) {
                        sentRecipients.remove(i);
                    }
                } else {
                    int si = i - sentMessages.size();
                    body = storedMessages.remove(si);
                    if (si < storedRecipients.size()) {
                        storedRecipients.remove(si);
                    }
                }

                messageHashes.remove(i);
                messageIDs.remove(i);
                return "Message: \"" + body + "\" successfully deleted.";
            }
        }
        return "Message hash not found.";
    }

   
    public void displayReport() {
        System.out.println("\n========== MESSAGE REPORT ==========");

        System.out.println("\n--- SENT MESSAGES ---");
        if (sentMessages.isEmpty()) {
            System.out.println("None.");
        } else {
            for (int i = 0; i < sentMessages.size(); i++) {
                String h   = i < messageHashes.size()   ? messageHashes.get(i)   : "N/A";
                String rec = i < sentRecipients.size()  ? sentRecipients.get(i)  : "N/A";
                System.out.printf("  %d. Hash: %-25s | To: %-15s | Message: %s%n",
                        i + 1, h, rec, sentMessages.get(i));
            }
        }

        System.out.println("\n--- STORED MESSAGES ---");
        if (storedMessages.isEmpty()) {
            System.out.println("None.");
        } else {
            int offset = sentMessages.size(); // hashes for stored start after sent hashes
            for (int i = 0; i < storedMessages.size(); i++) {
                int hi     = offset + i;
                String h   = hi < messageHashes.size()    ? messageHashes.get(hi)    : "N/A";
                String rec = i  < storedRecipients.size() ? storedRecipients.get(i)  : "N/A";
                System.out.printf("  %d. Hash: %-25s | To: %-15s | Message: %s%n",
                        i + 1, h, rec, storedMessages.get(i));
            }
        }

        System.out.println("\n--- DISREGARDED MESSAGES ---");
        if (disregardedMessages.isEmpty()) {
            System.out.println("None.");
        } else {
            for (int i = 0; i < disregardedMessages.size(); i++) {
                System.out.println("  " + (i + 1) + ". " + disregardedMessages.get(i));
            }
        }

        System.out.println("\n====================================");
    }

   
    public void printMessages() {
        ArrayList<String> all = new ArrayList<>();
        all.addAll(sentMessages);
        all.addAll(storedMessages);

        if (all.isEmpty()) {
            System.out.println("No messages available.");
        } else {
            System.out.println("\n=== ALL MESSAGES ===");
            for (int i = 0; i < all.size(); i++) {
                System.out.println((i + 1) + ". " + all.get(i));
            }
        }
    }

   
    public int returnTotalMessages() {
        return sentMessages.size();
    }

      ArrayList<String> getSentMessages() {
        return new ArrayList<>(sentMessages);
    }

    
    ArrayList<String> getStoredMessages() {
        return new ArrayList<>(storedMessages);
    }

   
    ArrayList<String> getDisregardedMessages() {
        return new ArrayList<>(disregardedMessages);
    }

    
    ArrayList<String> getMessageHashes() {
        return new ArrayList<>(messageHashes);
    }

   
    ArrayList<String> getMessageIDs() {
        return new ArrayList<>(messageIDs);
    }

    
    public void addSentMessageForTest(String msg, String recipient,
                                      String hash, String id) {
        sentMessages.add(msg);
        sentRecipients.add(recipient);
        messageHashes.add(hash);
        messageIDs.add(id);
    }

    public void addStoredMessageForTest(String msg, String recipient,
                                        String hash, String id) {
        storedMessages.add(msg);
        storedRecipients.add(recipient);
        messageHashes.add(hash);
        messageIDs.add(id);
    }
}
