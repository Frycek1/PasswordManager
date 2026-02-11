package com.github.frycek1;

import com.github.frycek1.crypto.Utils;
import com.github.frycek1.db.DatabaseManager;
import com.github.frycek1.db.SecretRepository;
import com.github.frycek1.model.Secret;

import java.util.Scanner;

public class Main {
    public static void main (String[]args){
        DatabaseManager dbManager = new DatabaseManager();
        SecretRepository repository = new SecretRepository(dbManager);
        Scanner scanner = new Scanner(System.in);

        System.out.println("=====================================");
        System.out.println("  \uD83D\uDD12 Password Manager");
        System.out.println("=====================================");

        while (true) {
            System.out.println("\nChoose your option:");
            System.out.println("1. Add new password");
            System.out.println("2. Get password");
            System.out.println("3. Exit");
            System.out.print("> ");

            String choice = scanner.nextLine();

            try {
                switch (choice) {
                    case "1" -> addSecret(scanner, repository);
                    case "2" -> getSecret(scanner, repository);
                    case "3" -> {
                        return;
                    }
                    default -> System.out.println("Wrong option");
                }
            } catch (Exception e) {
                System.err.println("Error: " + e.getMessage());
            }
        }
    }
    private static void addSecret (Scanner scanner, SecretRepository repo) throws Exception {
        System.out.print("Insert service name (eg. Facebook): ");
        String service = scanner.nextLine();

        System.out.print("Insert login/email: ");
        String username = scanner.nextLine();

        System.out.print("Insert password: ");
        String plainPassword = scanner.nextLine();

        System.out.print("Insert Master Password: ");
        String masterPassword = scanner.nextLine();

        Utils.EncryptedSecret encrypted = Utils.encrypt(plainPassword, masterPassword);

        Secret secret = new Secret(0, service, username, encrypted.cipherText(), encrypted.iv());
        repo.save(secret);
    }

    private static void getSecret (Scanner scanner, SecretRepository repo){
        System.out.print("Insert service name (eg. Facebook): ");
        String service = scanner.nextLine();

        Secret secret = repo.findByService(service);
        if (secret == null) {
            System.out.println("Service not found.");
            return;
        }

        System.out.print("Found service'" + secret.service() + "'. Insert master password: ");
        String masterPassword = scanner.nextLine();

        try {
            String decryptedPassword = Utils.decrypt(secret.encryptedPassword(), secret.iv(), masterPassword);
            System.out.println("Service: " + secret.service());
            System.out.println("Login:  " + secret.username());
            System.out.println("Password:  " + decryptedPassword);
            System.out.println("-------------------------");
        } catch (Exception e) {
            System.out.println("Wrong master password or error");
        }
    }
}
