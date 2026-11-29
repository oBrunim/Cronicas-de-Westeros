package westeros.view;

import javax.swing.BorderFactory;
import javax.swing.JTextField;
import javax.swing.text.JTextComponent;
import westeros.model.Casa;
import westeros.model.CorHeraldica;
import westeros.service.CasaService;

/* Formulário de cadastro e edição de casas. */
public final class CasaFormulario extends FormularioPanel {

    private static final long serialVersionUID = 1L;

    private static final String[] REGIOES = {"Norte", "Vale", "Ilhas de Ferro", "Terras Fluviais",
        "Terras Ocidentais", "Terras da Coroa", "Terras da Tempestade", "Campina", "Dorne", "Essos",
        "Além da Muralha"};

    private final CasaService servico;
    private final Casa casaEditada;
    private final JTextField campoNome = Tema.campoTexto(24);
    private final JTextField campoLema = Tema.campoTexto(24);
    private final JTextField campoBrasao = Tema.campoTexto(24);
    private final JTextField campoSede = Tema.campoTexto(24);
    private final ComboTema<String> campoRegiao = new ComboTema<>(REGIOES);
    private final ComboTema<CorHeraldica> campoCor = new ComboTema<>(CorHeraldica.values());
    private Casa casaSalva;

    /* @param casaEditada casa a editar, ou {@code null} para cadastrar uma nova */
    public CasaFormulario(CasaService servico, Casa casaEditada) {
        super(casaEditada == null ? "Nova casa" : "Editar casa " + casaEditada.getNome(),
                "O nome de cada casa é único. Lema e brasão são opcionais.");
        this.servico = servico;
        this.casaEditada = casaEditada;

        campoRegiao.setEditable(true);
        JTextComponent editorRegiao = (JTextComponent) campoRegiao.getEditor().getEditorComponent();
        editorRegiao.setFont(Tema.CORPO);
        editorRegiao.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 4));
        campoRegiao.setSelectedItem("");
        campoCor.setRenderer(new RenderizadorLista(""));
        campoCor.setSelectedItem(CorHeraldica.PRATA);

        adicionarCampo("Nome da casa", campoNome, true);
        adicionarCampo("Lema", campoLema, false);
        adicionarCampo("Brasão", campoBrasao, false);
        adicionarCampo("Sede", campoSede, true);
        adicionarCampo("Região", campoRegiao, true);
        adicionarCampo("Cor do brasão", campoCor, false);

        if (casaEditada != null) {
            campoNome.setText(casaEditada.getNome());
            campoLema.setText(casaEditada.getLema());
            campoBrasao.setText(casaEditada.getBrasao());
            campoSede.setText(casaEditada.getSede());
            campoRegiao.setSelectedItem(casaEditada.getRegiao());
            campoCor.setSelectedItem(casaEditada.getCor());
        }
    }

    @Override
    protected String salvar() {
        String regiao = String.valueOf(campoRegiao.getEditor().getItem());
        CorHeraldica cor = (CorHeraldica) campoCor.getSelectedItem();
        if (casaEditada == null) {
            casaSalva = servico.cadastrar(campoNome.getText(), campoLema.getText(), campoBrasao.getText(),
                    campoSede.getText(), regiao, cor);
            return "Casa " + casaSalva.getNome() + " cadastrada com sucesso.";
        }
        servico.atualizar(casaEditada, campoNome.getText(), campoLema.getText(), campoBrasao.getText(),
                campoSede.getText(), regiao, cor);
        casaSalva = casaEditada;
        return "Casa " + casaSalva.getNome() + " atualizada com sucesso.";
    }

    /* A casa gravada (nova ou editada), ou {@code null} se o formulário foi cancelado. */
    public Casa getCasaSalva() {
        return casaSalva;
    }
}
