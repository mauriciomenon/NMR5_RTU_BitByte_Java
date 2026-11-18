package operacoes;

/**
 * Digital point conversion of the SDRM Section 21 (IEC-870-5 unbalanced), same rule, messages and vectors as the
 * other NMR5 apps (reference: Web logic.js). The internal names stay from the first version: "PTNO" is the IEC
 * address (screen and database: BITBYT) and "BitByte" is the Network Manager point (screen and database: PNTNO).
 */
public class Calculos {

    private static final int INVALID_RESULT = -1;
    private static final int IDENTITY_END = 2047;

    // {first IEC address, last IEC address, first NM point}
    private static final int[][] ONE_BIT_BLOCKS = {{10000, 11023, 0}, {15000, 16023, 2048}};
    // SDRM 21.4 b/c: 4WAY and LACH, without and with time; 8 points used in every group of 16 NM points.
    private static final int[][] TWO_BIT_BLOCKS = {
        {20000, 20255, 4096}, {25000, 25255, 4608}, {33000, 33255, 5120}, {36000, 36255, 5632}};
    private static final int TWO_BIT_NM_SPAN = 512;

    private static final int PSEUDO_RANGE_START = 7000;
    private static final int PSEUDO_RANGE_END = 8192;

    /** Title and text of the converter message, shown as "title: text"; an empty text means no message. */
    public record Message(String title, String text) {
    }

    public static final Message INVALID = new Message("Erro", "Entrada invalida ou fora das faixas do SDRM.");
    static final Message ANALOG = new Message("Resultado", "Faixa 0-2047: mesmo numero (analogico, SOANLG).");
    static final Message TWO_WAY = new Message("Resultado", "Bloco 2WAY sem timestamp (Secao 21). Se for analogico (SOANLG): BITBYT = PNTNO.");
    static final Message PSEUDO = new Message("Aviso",
        "Faixa de pseudo ponto: BITBYT 0 nas UTRs padrao. SEMD1, SEMD3 e SEMD4 tem pontos reais aqui.");
    static final Message PLAIN = new Message("Resultado", "");

    /** PTNO (IEC address) -> BitByte (NM point); -1 when the input is not a valid address. */
    public static int calcula_1(String t1) {
        int x = parseInput(t1);
        if (x < 0) {
            return INVALID_RESULT;
        }
        if (x <= IDENTITY_END) {
            return x;
        }
        for (int[] block : ONE_BIT_BLOCKS) {
            if (x >= block[0] && x <= block[1]) {
                return (x - block[0]) * 2 + block[2];
            }
        }
        for (int[] block : TWO_BIT_BLOCKS) {
            if (x >= block[0] && x <= block[1]) {
                int d = x - block[0];
                return (d / 8) * 16 + d % 8 + block[2];
            }
        }
        return INVALID_RESULT;
    }

    /** BitByte (NM point) -> PTNO (IEC address); -1 when the point has no address; 0 in the pseudo range. */
    public static int calcula_2(String t2) {
        int n = parseInput(t2);
        if (n < 0) {
            return INVALID_RESULT;
        }
        for (int[] block : ONE_BIT_BLOCKS) {
            if (n >= block[2] && n <= block[2] + 2047) {
                return n % 2 != 0 ? INVALID_RESULT : block[0] + (n - block[2]) / 2;
            }
        }
        for (int[] block : TWO_BIT_BLOCKS) {
            if (n >= block[2] && n < block[2] + TWO_BIT_NM_SPAN) {
                int d = n - block[2];
                return d % 16 > 7 ? INVALID_RESULT : block[0] + (d / 16) * 8 + d % 16;
            }
        }
        return n >= PSEUDO_RANGE_START && n <= PSEUDO_RANGE_END ? 0 : INVALID_RESULT;
    }

    /** Message of calcula_1 (BITBYT -> PNTNO) for the same input. */
    public static Message message1(String t1) {
        if (calcula_1(t1) < 0) {
            return INVALID;
        }
        return parseInput(t1) <= IDENTITY_END ? ANALOG : PLAIN;
    }

    /** Message of calcula_2 (PNTNO -> BITBYT) for the same input. */
    public static Message message2(String t2) {
        if (calcula_2(t2) < 0) {
            return INVALID;
        }
        int n = parseInput(t2);
        if (n <= IDENTITY_END) {
            return TWO_WAY;
        }
        return n >= PSEUDO_RANGE_START ? PSEUDO : PLAIN;
    }

    public static int calcula_raw(String tvmin) {
        return parseInput(tvmin);
    }

    private static int parseInput(String value) {
        Integer parsed = NumberInput.parseInteger(value);
        return parsed == null ? INVALID_RESULT : parsed;
    }
}
