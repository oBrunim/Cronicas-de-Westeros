package westeros.view;

import java.util.List;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JTextField;
import westeros.model.Casa;
import westeros.model.Funcao;
import westeros.model.Personagem;
import westeros.service.PersonagemService;

/* Formulário de cadastro e edição de personagens, com associação opcional a uma casa. */
public final class PersonagemFormulario extends FormularioPanel {

    private static final long serialVersionUID = 1L;

    private final PersonagemService servico;
    private final Personagem personagemEditado;
    private final JTextField campoNome = Tema.campoTexto(24);
    private final JTextField campoTitulo = Tema.campoTexto(24);
    private final ComboTema<Funcao> campoFuncao = new ComboTema<>(Funcao.values());
    private final ComboTema<Casa> campoCasa = new ComboTema<>();
    private Personagem personagemSalvo;

    /*
    @param personagemEditado personagem a editar, ou {@code null} para cadastrar um novo
    @param casas casas disponíveis para associação
    @param casaInicial casa pré-selecionada em um novo cadastro (pode ser {@code null})
    */
    public PersonagemFormulario(PersonagemService servico, Personagem personagemEditado, List<Casa> casas,
            Casa casaInicial) {
        super(personagemEditado == null ? "Novo personagem" : "Editar personagem",
                "A casa é opcional: personagens podem ficar sem casa cadastrada.");
        this.servico = servico;
        this.personagemEditado = personagemEditado;

        DefaultComboBoxModel<Casa> modeloCasas = new DefaultComboBoxModel<>();
        modeloCasas.addElement(null);
        for (Casa casa : casas) {
            modeloCasas.addElement(casa);
        }
        campoCasa.setModel(modeloCasas);
        campoCasa.setRenderer(new RenderizadorLista("Sem casa"));
        campoFuncao.setSelectedItem(Funcao.MEMBRO);

        if (personagemEditado != null) {
            adicionarInformacao("Identificação", "#" + personagemEditado.getId());
        }
        adicionarCampo("Nome", campoNome, true);
        adicionarCampo("Título", campoTitulo, false);
        adicionarCampo("Função", campoFuncao, true);
        adicionarCampo("Casa", campoCasa, false);

        if (personagemEditado != null) {
            campoNome.setText(personagemEditado.getNome());
            campoTitulo.setText(personagemEditado.getTitulo());
            campoFuncao.setSelectedItem(personagemEditado.getFuncao());
            campoCasa.setSelectedItem(personagemEditado.getCasa());
        } else if (casaInicial != null) {
            campoCasa.setSelectedItem(casaInicial);
        }
    }

    @Override
    protected String salvar() {
        Funcao funcao = (Funcao) campoFuncao.getSelectedItem();
        Casa casa = (Casa) campoCasa.getSelectedItem();
        if (personagemEditado == null) {
            personagemSalvo = servico.cadastrar(campoNome.getText(), campoTitulo.getText(), funcao, casa);
            return personagemSalvo.getNome() + " foi cadastrado com sucesso (identificação #"
                    + personagemSalvo.getId() + ").";
        }
        servico.atualizar(personagemEditado, campoNome.getText(), campoTitulo.getText(), funcao, casa);
        personagemSalvo = personagemEditado;
        return personagemSalvo.getNome() + " foi atualizado com sucesso.";
    }

    public Personagem getPersonagemSalvo() {
        return personagemSalvo;
    }
}
