import java.util.Scanner;
import javax.swing.SwingUtilities;

/**
 * Sem argumentos: abre a interface gráfica (Swing).
 * Com "--cli": roda no console. Opcionalmente: --cli "7 0 1 2 0 3" 3
 */
public class Main {

    public static void main(String[] args) {
        if (args.length > 0 && args[0].equals("--cli")) {
            modoConsole(args);
        } else {
            SwingUtilities.invokeLater(() -> new SimuladorGUI().setVisible(true));
        }
    }

    private static void modoConsole(String[] args) {
        try {
            String texto;
            int quadros;
            if (args.length >= 3) {
                texto = args[1];
                quadros = Integer.parseInt(args[2].trim());
            } else {
                Scanner sc = new Scanner(System.in);
                System.out.print("Cadeia de páginas (ex.: 7 0 1 2 0 3 0 4): ");
                texto = sc.nextLine();
                System.out.print("Número de quadros: ");
                quadros = Integer.parseInt(sc.nextLine().trim());
            }
            if (quadros < 1) throw new IllegalArgumentException("O número de quadros deve ser pelo menos 1.");

            int[] refs = Algoritmos.lerSequencia(texto);
            System.out.println();
            for (int m = 0; m < Algoritmos.NOMES.length; m++) {
                Algoritmos.Resultado r = Algoritmos.simular(m, refs, quadros);
                System.out.println("Método " + (m + 1) + " - " + r.nome + " - " + r.faltas + " faltas de página");
            }
        } catch (NumberFormatException e) {
            System.out.println("Número de quadros inválido.");
        } catch (IllegalArgumentException e) {
            System.out.println("Entrada inválida: " + e.getMessage());
        }
    }
}
