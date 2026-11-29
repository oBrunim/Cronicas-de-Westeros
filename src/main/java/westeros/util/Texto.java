package westeros.util;

import java.text.Normalizer;
import java.text.NumberFormat;
import java.util.Locale;

/* Utilitários de manipulação e formatação de texto. */
public final class Texto {

    private static final Locale PT_BR = Locale.forLanguageTag("pt-BR");

    private Texto() {
    }

    public static boolean vazio(String texto) {
        return texto == null || texto.isBlank();
    }

    /* Remove espaços nas pontas e colapsa os repetidos. Nunca devolve {@code null}. */
    public static String aparar(String texto) {
        return texto == null ? "" : texto.strip().replaceAll("\\s+", " ");
    }

    /* Minúsculas e sem acentos: base das comparações de unicidade e das buscas. */
    public static String normalizar(String texto) {
        String semAcentos = Normalizer.normalize(aparar(texto), Normalizer.Form.NFD)
                .replaceAll("\\p{M}+", "");
        return semAcentos.toLowerCase(PT_BR);
    }

    /* Formata com separador de milhar brasileiro: 12000 vira "12.000". */
    public static String formatarNumero(long valor) {
        return NumberFormat.getIntegerInstance(PT_BR).format(valor);
    }

    public static String plural(long quantidade, String singular, String formaPlural) {
        return formatarNumero(quantidade) + " " + (quantidade == 1 ? singular : formaPlural);
    }

    /* Quebra o texto em linhas de até {@code largura} caracteres, sem partir palavras. */
    public static String quebrarLinhas(String texto, int largura) {
        StringBuilder resultado = new StringBuilder();
        for (String paragrafo : texto.split("\n", -1)) {
            int coluna = 0;
            for (String palavra : paragrafo.split(" ")) {
                if (coluna > 0 && coluna + 1 + palavra.length() > largura) {
                    resultado.append('\n');
                    coluna = 0;
                } else if (coluna > 0) {
                    resultado.append(' ');
                    coluna++;
                }
                resultado.append(palavra);
                coluna += palavra.length();
            }
            resultado.append('\n');
        }
        resultado.setLength(resultado.length() - 1);
        return resultado.toString();
    }
}
