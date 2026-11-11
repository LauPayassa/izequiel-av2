import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Deque;

/**
 * Algoritmos de substituição de páginas: FIFO, LRU, Relógio (Clock) e Ótimo.
 * Cada método recebe a cadeia de referências e o número de quadros (frames)
 * e devolve um Resultado com as faltas de página e o estado dos quadros a cada passo.
 */
public class Algoritmos {

    public static final String[] NOMES = {"FIFO", "LRU", "Relógio", "Ótimo"};
    private static final int VAZIO = -1;

    /** Resultado de uma simulação. */
    public static class Resultado {
        public final String nome;
        public final int[] refs;
        public final boolean[] falta;   // falta[i] = true se a referência i gerou falta de página
        public final int[][] quadros;   // quadros[i] = estado dos quadros após a referência i (-1 = vazio)
        public final int faltas;

        Resultado(String nome, int[] refs, boolean[] falta, int[][] quadros) {
            this.nome = nome;
            this.refs = refs;
            this.falta = falta;
            this.quadros = quadros;
            int total = 0;
            for (boolean f : falta) if (f) total++;
            this.faltas = total;
        }
    }

    /** Executa o algoritmo de índice 0..3 (ordem de NOMES). */
    public static Resultado simular(int metodo, int[] refs, int n) {
        switch (metodo) {
            case 0: return fifo(refs, n);
            case 1: return lru(refs, n);
            case 2: return relogio(refs, n);
            case 3: return otimo(refs, n);
            default: throw new IllegalArgumentException("Método inválido: " + metodo);
        }
    }

    /** FIFO: sai a página que está há mais tempo na memória. */
    public static Resultado fifo(int[] refs, int n) {
        int[] q = quadrosVazios(n);
        Deque<Integer> fila = new ArrayDeque<>();   // ordem de chegada das páginas
        boolean[] falta = new boolean[refs.length];
        int[][] hist = new int[refs.length][];

        for (int t = 0; t < refs.length; t++) {
            int p = refs[t];
            if (indiceDe(q, p) < 0) {
                falta[t] = true;
                int livre = indiceDe(q, VAZIO);
                if (livre >= 0) {
                    q[livre] = p;
                } else {
                    int vitima = fila.poll();           // início da fila = mais antiga
                    q[indiceDe(q, vitima)] = p;
                }
                fila.add(p);
            }
            hist[t] = q.clone();
        }
        return new Resultado("FIFO", refs, falta, hist);
    }

    /** LRU: sai a página usada há mais tempo (menor instante do último uso). */
    public static Resultado lru(int[] refs, int n) {
        int[] q = quadrosVazios(n);
        int[] ultimoUso = new int[n];
        boolean[] falta = new boolean[refs.length];
        int[][] hist = new int[refs.length][];

        for (int t = 0; t < refs.length; t++) {
            int p = refs[t];
            int i = indiceDe(q, p);
            if (i >= 0) {
                ultimoUso[i] = t;                       // acerto: atualiza o instante de uso
            } else {
                falta[t] = true;
                int v = indiceDe(q, VAZIO);
                if (v < 0) {
                    v = 0;
                    for (int k = 1; k < n; k++) if (ultimoUso[k] < ultimoUso[v]) v = k;
                }
                q[v] = p;
                ultimoUso[v] = t;
            }
            hist[t] = q.clone();
        }
        return new Resultado("LRU", refs, falta, hist);
    }

    /** Relógio (segunda chance): lista circular com bit de referência e ponteiro. */
    public static Resultado relogio(int[] refs, int n) {
        int[] q = quadrosVazios(n);
        boolean[] bitR = new boolean[n];
        int ponteiro = 0;
        boolean[] falta = new boolean[refs.length];
        int[][] hist = new int[refs.length][];

        for (int t = 0; t < refs.length; t++) {
            int p = refs[t];
            int i = indiceDe(q, p);
            if (i >= 0) {
                bitR[i] = true;                         // acerto: liga o bit de referência
            } else {
                falta[t] = true;
                // R = 1 -> zera o bit e dá "segunda chance" (avança); R = 0 ou vazio -> substitui
                while (q[ponteiro] != VAZIO && bitR[ponteiro]) {
                    bitR[ponteiro] = false;
                    ponteiro = (ponteiro + 1) % n;
                }
                q[ponteiro] = p;
                bitR[ponteiro] = true;
                ponteiro = (ponteiro + 1) % n;
            }
            hist[t] = q.clone();
        }
        return new Resultado("Relógio", refs, falta, hist);
    }

    /** Ótimo: sai a página que vai demorar mais para ser usada de novo (olha o futuro). */
    public static Resultado otimo(int[] refs, int n) {
        int[] q = quadrosVazios(n);
        boolean[] falta = new boolean[refs.length];
        int[][] hist = new int[refs.length][];

        for (int t = 0; t < refs.length; t++) {
            int p = refs[t];
            if (indiceDe(q, p) < 0) {
                falta[t] = true;
                int v = indiceDe(q, VAZIO);
                if (v < 0) {
                    int maisLonge = -1;
                    for (int k = 0; k < n; k++) {
                        int proximoUso = refs.length;   // nunca mais usada
                        for (int j = t + 1; j < refs.length; j++) {
                            if (refs[j] == q[k]) { proximoUso = j; break; }
                        }
                        if (proximoUso > maisLonge) { maisLonge = proximoUso; v = k; }
                    }
                }
                q[v] = p;
            }
            hist[t] = q.clone();
        }
        return new Resultado("Ótimo", refs, falta, hist);
    }

    // ---------- utilitários ----------

    private static int[] quadrosVazios(int n) {
        int[] q = new int[n];
        Arrays.fill(q, VAZIO);
        return q;
    }

    private static int indiceDe(int[] q, int valor) {
        for (int i = 0; i < q.length; i++) if (q[i] == valor) return i;
        return -1;
    }

    /** Converte "7 0 1 2, 0 3" em {7,0,1,2,0,3}. Aceita espaços, vírgulas e ponto e vírgula. */
    public static int[] lerSequencia(String texto) {
        if (texto == null || texto.trim().isEmpty())
            throw new IllegalArgumentException("Digite a cadeia de páginas (números inteiros).");
        String[] partes = texto.trim().split("[,;\\s]+");
        int[] refs = new int[partes.length];
        for (int i = 0; i < partes.length; i++) {
            try {
                refs[i] = Integer.parseInt(partes[i]);
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("\"" + partes[i] + "\" não é um número inteiro.");
            }
            if (refs[i] < 0)
                throw new IllegalArgumentException("Use apenas números inteiros maiores ou iguais a 0.");
        }
        return refs;
    }
}
