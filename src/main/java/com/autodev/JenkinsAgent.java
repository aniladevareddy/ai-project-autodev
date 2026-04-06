package com.autodev.agent;

import com.autodev.claude.ClaudeClient;
import com.autodev.logs.FakeLogGenerator;
import com.autodev.model.BuildResult;

import java.util.Scanner;

public class JenkinsAgent {

    private final ClaudeClient claude = new ClaudeClient();
    private final FakeLogGenerator logGen = new FakeLogGenerator();
    private final Scanner scanner = new Scanner(System.in);

    public void run() {
        System.out.println("\nPick a scenario:");
        System.out.println("  1) Compilation failure");
        System.out.println("  2) Test failure");
        System.out.println("  3) Out of memory");
        System.out.print("\nChoice: ");

        int choice = Integer.parseInt(scanner.nextLine().trim());

        BuildResult build = switch (choice) {
            case 1 -> logGen.compilationFailure();
            case 2 -> logGen.testFailure();
            case 3 -> logGen.oomFailure();
            default -> throw new IllegalArgumentException("Invalid choice");
        };

        System.out.println("\n── Injected Log ──────────────────────────");
        System.out.println(build.log());
        System.out.println("──────────────────────────────────────────");
        System.out.println("Sending to Claude...\n");

        // First call to Claude
        String analysis = claude.analyzeBuild(build);
        System.out.println("── Claude says ───────────────────────────");
        System.out.println(analysis);
        System.out.println("──────────────────────────────────────────");

        // Follow-up loop
        System.out.println("\nAsk a follow-up question (or type 'exit'):");
        while (true) {
            System.out.print("\nYou: ");
            String input = scanner.nextLine().trim();
            if (input.equalsIgnoreCase("exit")) break;
            System.out.println("\nClaude: " + claude.followUp(build, input));
        }
    }
}