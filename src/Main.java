import cli.CLIRouter;
import java.util.Scanner;

public class Main {
  public static void main(String[] args) {
    printBanner();

    CLIRouter router = new CLIRouter();
    Scanner scanner = new Scanner(System.in);

    System.out.println("  Type 'help' to see all commands. Type 'exit' to quit.\n");

    while (true) {
      System.out.print("devsync> ");

      if (!scanner.hasNextLine()) break;

      String input = scanner.nextLine();
      boolean shouldContinue = router.process(input);

      if (!shouldContinue) break;
    }

    scanner.close();
  }

  private static void printBanner() {
    System.out.println();
    System.out.println("  ╔════════════════════════════════════════════════════════════════════╗");
    System.out.println("  ║                                                                    ║");
    System.out.println("  ║  ██████╗ ███████╗██╗   ██╗███████╗██╗   ██╗███╗  ██╗  ██████╗    ║");
    System.out.println("  ║  ██╔══██╗██╔════╝██║   ██║██╔════╝╚██╗ ██╔╝████╗ ██║ ██╔════╝    ║");
    System.out.println("  ║  ██║  ██║█████╗  ██║   ██║███████╗ ╚████╔╝ ██╔██╗██║ ██║         ║");
    System.out.println("  ║  ██║  ██║██╔══╝  ╚██╗ ██╔╝╚════██║  ╚██╔╝  ██║╚████║ ██║         ║");
    System.out.println("  ║  ██████╔╝███████╗ ╚████╔╝ ███████║   ██║   ██║ ╚███║ ╚██████╗    ║");
    System.out.println("  ║  ╚═════╝ ╚══════╝  ╚═══╝  ╚══════╝   ╚═╝   ╚═╝  ╚══╝  ╚═════╝    ║");
    System.out.println("  ║                                                                   ║");
    System.out.println("  ║           The Proof-of-Work Developer Network                    ║");
    System.out.println("  ║                                                                   ║");
    System.out.println("  ║     15 Data Structures  |  Graph Network  |  CLI Engine          ║");
    System.out.println("  ╚═══════════════════════════════════════════════════════════════════╝");
    System.out.println();
  }
}
