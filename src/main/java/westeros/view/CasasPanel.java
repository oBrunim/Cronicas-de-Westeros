package westeros.view;

import java.util.List;
import westeros.model.Casa;
import westeros.service.Servicos;

/* Gerenciamento de casas nobres. */
public final class CasasPanel extends PainelCrud<Casa> {

    private static final long serialVersionUID = 1L;

    private final transient Servicos servicos;
    private final DetalhesCasaPanel detalhes = new DetalhesCasaPanel();

    public CasasPanel(Servicos servicos, Runnable aoAlterar) {
        super("Casas nobres",
                "Selecione uma casa para ver seus personagens e exércitos. Clique duas vezes para editar.",
                "Nova casa", "Casa", true, aoAlterar);
        this.servicos = servicos;

        modelo.coluna("Casa", Casa.class, 150, casa -> casa)
                .coluna("Sede", String.class, 170, Casa::getSede)
                .coluna("Região", String.class, 170, Casa::getRegiao)
                .colunaFixa("Personagens", Integer.class, 112, casa -> casa.getMembros().size())
                .colunaFixa("Unidades", Integer.class, 92, casa -> casa.getUnidades().size())
                .colunaFixa("Soldados", Integer.class, 92, Casa::getTotalSoldados);

        definirLateral(detalhes, 330);
        tabela.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                detalhes.exibir(itemSelecionado());
            }
        });
        iniciar();
    }

    @Override
    protected List<Casa> listarItens(String termo) {
        return servicos.casas().pesquisarPorNome(termo);
    }

    @Override
    protected void aoNovo() {
        CasaFormulario formulario = new CasaFormulario(servicos.casas(), null);
        if (formulario.exibir(this, "Nova casa")) {
            notificarAlteracao();
            selecionar(formulario.getCasaSalva());
        }
    }

    @Override
    protected void aoEditar(Casa casa) {
        CasaFormulario formulario = new CasaFormulario(servicos.casas(), casa);
        if (formulario.exibir(this, "Editar casa")) {
            notificarAlteracao();
            selecionar(formulario.getCasaSalva());
        }
    }

    @Override
    protected void validarExclusao(Casa casa) {
        servicos.casas().validarExclusao(casa);
    }

    @Override
    protected void excluirItem(Casa casa) {
        servicos.casas().excluir(casa);
    }
}
