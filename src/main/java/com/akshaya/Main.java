package com.akshaya;

import com.akshaya.CommandProcessing.CommandProcessor;

import java.util.Scanner;

public class Main {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        CommandProcessor processor = new CommandProcessor();
        while (true) {
            System.out.print("MYDB>> ");
            String input = scanner.nextLine().trim();
            if (input.equalsIgnoreCase("exit")) {
                System.out.println("Exiting MYDB...");
                break;
            }
            processor.execute(input);
        }
        scanner.close();
    }
}