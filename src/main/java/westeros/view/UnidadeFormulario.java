package westeros.view;

import java.util.List;
import javax.swing.JTextField;
import westeros.exception.ValidacaoException;
import westeros.model.Casa;
import westeros.model.TipoUnidade;
import westeros.model.UnidadeMilitar;
import westeros.service.UnidadeMilitarService;

/* Formulário de cadastro e edição de unidades militares. */
public final class UnidadeFormulario extends FormularioPanel {

    private static final long serialVersionUID = 1L;

    private final UnidadeMilitarService servico;
    private final UnidadeMilitar unidadeEditada;
    private final JTextField campoNome = Tema.campoTexto(24);
    private final ComboTema<TipoUnidade> campoTipo = new ComboTema<>(TipoUnidade.values());
    private final JTextField campoQuantidade = Tema.campoTexto(10);
    private final ComboTema<Casa> campoCasa = new ComboTema<>();
    private UnidadeMilitar unidadeSalva;

    /*
    @param unidadeEditada unidade a editar, ou {@code null} para cadastrar uma nova
    @param casas casas cadastradas
    @param casaInicial casa pré-selecionada em um novo cadastro (pode ser {@code null})
    */
    public UnidadeFormulario(UnidadeMilitarService servico, UnidadeMilitar unidadeEditada, List<Casa> casas,
            Casa casaInicial) {
        super(unidadeEditada == null ? "Nova unidade militar" : "Editar unidade militar",
                "Toda unidade pertence a uma casa e precisa ter ao menos 1 soldado.");
        this.servico = servico;
        this.unidadeEditada = unidadeEditada;

        for (Casa casa : casas) {
            campoCasa.addItem(casa);
        }
        campoCasa.setRenderer(new RenderizadorLista(""));

        if (unidadeEditada != null) {
            adicionarInformacao("Identificação", "#" + unidadeEditada.getId());
        }
        adicionarCampo("Nome da unidade", campoNome, true);
        adicionarCampo("Tipo", campoTipo, true);
        adicionarCampo("Soldados", campoQuantidade, true);
        adicionarCampo("Casa", campoCasa, true);

        if (unidadeEditada != null) {
            campoNome.setText(unidadeEditada.getNome());
            campoTipo.setSelectedItem(unidadeEditada.getTipo());
            campoQuantidade.setText(String.valueOf(unidadeEditada.getQuantidade()));
            campoCasa.setSelectedItem(unidadeEditada.getCasa());
        } else if (casaInicial != null) {
            campoCasa.setSelectedItem(casaInicial);
        }
    }

    @Override
    protected String salvar() {
        TipoUnidade tipo = (TipoUnidade) campoTipo.getSelectedItem();
        Casa casa = (Casa) campoCasa.getSelectedItem();
        int quantidade = lerQuantidade();
        if (unidadeEditada == null) {
            unidadeSalva = servico.cadastrar(tipo, campoNome.getText(), quantidade, casa);
            return "Unidade " + unidadeSalva.getNome() + " cadastrada com sucesso.";
        }
        unidadeSalva = servico.atualizar(unidadeEditada, tipo, campoNome.getText(), quantidade, casa);
        return "Unidade " + unidadeSalva.getNome() + " atualizada com sucesso.";
    }

    /* Aceita 1500 e 1.500. Texto que não seja número inteiro vira uma {@link ValidacaoException}. */
    private int lerQuantidade() {
        String texto = campoQuantidade.getText().strip().replace(".", "");
        try {
            return Integer.parseInt(texto);
        } catch (NumberFormatException erro) {
            throw new ValidacaoException("Informe a quantidade de soldados como um número inteiro, por exemplo 1500.");
        }
    }

    public UnidadeMilitar getUnidadeSalva() {
        return unidadeSalva;
    }
}
