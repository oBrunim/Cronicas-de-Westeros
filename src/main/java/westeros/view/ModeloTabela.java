package westeros.view;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import javax.swing.table.AbstractTableModel;

/*
Modelo de tabela genérico: cada coluna é descrita por um título, um tipo e uma função
que extrai o valor do registro. Um único modelo atende as três listagens do sistema.
*/
public class ModeloTabela<T> extends AbstractTableModel {

    private static final long serialVersionUID = 1L;

    private record Coluna<X>(String titulo, Class<?> tipo, int largura, boolean fixa, Function<X, Object> extrator) {
    }

    private final List<Coluna<T>> colunas = new ArrayList<>();
    private List<T> itens = new ArrayList<>();

    /*
    Coluna flexível. A largura preferida funciona como peso: colunas com valores maiores
    recebem mais espaço quando a tabela é redimensionada.
    */
    public ModeloTabela<T> coluna(String titulo, Class<?> tipo, int larguraPreferida, Function<T, Object> extrator) {
        return adicionar(new Coluna<>(titulo, tipo, larguraPreferida, false, extrator));
    }

    /* Coluna de largura fixa para identificadores e contadores. */
    public ModeloTabela<T> colunaFixa(String titulo, Class<?> tipo, int largura, Function<T, Object> extrator) {
        return adicionar(new Coluna<>(titulo, tipo, largura, true, extrator));
    }

    private ModeloTabela<T> adicionar(Coluna<T> coluna) {
        colunas.add(coluna);
        fireTableStructureChanged();
        return this;
    }

    public void definir(List<T> novosItens) {
        itens = new ArrayList<>(novosItens);
        fireTableDataChanged();
    }

    public T itemEm(int linha) {
        return itens.get(linha);
    }

    public int indiceDe(T item) {
        return itens.indexOf(item);
    }

    int larguraDaColuna(int coluna) {
        return colunas.get(coluna).largura();
    }

    boolean colunaEhFixa(int coluna) {
        return colunas.get(coluna).fixa();
    }

    @Override
    public int getRowCount() {
        return itens.size();
    }

    @Override
    public int getColumnCount() {
        return colunas.size();
    }

    @Override
    public String getColumnName(int coluna) {
        return colunas.get(coluna).titulo();
    }

    @Override
    public Class<?> getColumnClass(int coluna) {
        return colunas.get(coluna).tipo();
    }

    @Override
    public Object getValueAt(int linha, int coluna) {
        return colunas.get(coluna).extrator().apply(itens.get(linha));
    }
}
