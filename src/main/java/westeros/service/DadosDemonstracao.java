package westeros.service;

import westeros.model.Casa;
import westeros.model.CorHeraldica;
import westeros.model.Funcao;
import westeros.model.TipoUnidade;

/*
Dados iniciais de demonstração. Casas e personagens do universo de As Crônicas
de Gelo e Fogo, no reinado de Robert Baratheon, pouco antes de A Game of Thrones.
*/
final class DadosDemonstracao {

    private DadosDemonstracao() {
    }

    static void carregar(CasaService casas, PersonagemService personagens, UnidadeMilitarService unidades) {

        // ---------- Casas ----------
        Casa stark = casas.cadastrar("Stark", "O Inverno Está Chegando",
                "Lobo-gigante cinzento sobre campo branco", "Winterfell", "Norte", CorHeraldica.PRATA);
        Casa lannister = casas.cadastrar("Lannister", "Ouçam-me Rugir!",
                "Leão dourado sobre campo carmesim", "Rochedo Casterly", "Terras Ocidentais", CorHeraldica.CARMESIM);
        Casa baratheon = casas.cadastrar("Baratheon", "Nossa é a Fúria",
                "Cervo coroado negro sobre campo dourado", "Ponta Tempestade", "Terras da Tempestade",
                CorHeraldica.OURO);
        Casa targaryen = casas.cadastrar("Targaryen", "Fogo e Sangue",
                "Dragão vermelho de três cabeças sobre campo negro", "Pedra do Dragão", "Terras da Coroa",
                CorHeraldica.VERMELHO);
        Casa tully = casas.cadastrar("Tully", "Família, Dever, Honra",
                "Truta de prata saltando sobre ondas azuis e vermelhas", "Correrrio", "Terras Fluviais",
                CorHeraldica.AZUL);
        Casa arryn = casas.cadastrar("Arryn", "Tão Alto Quanto a Honra",
                "Falcão e lua crescente brancos sobre campo azul-celeste", "Ninho da Águia", "Vale",
                CorHeraldica.AZULCLARO);
        Casa greyjoy = casas.cadastrar("Greyjoy", "Nós Não Semeamos",
                "Kraken dourado sobre campo negro", "Pyke", "Ilhas de Ferro", CorHeraldica.NEGRO);
        Casa tyrell = casas.cadastrar("Tyrell", "Crescendo Fortes",
                "Rosa dourada sobre campo verde", "Jardim de Cima", "Campina", CorHeraldica.VERDE);
        Casa martell = casas.cadastrar("Martell", "Insubmissos, Inflexíveis, Inquebráveis",
                "Sol vermelho trespassado por lança dourada sobre campo laranja", "Lançassolar", "Dorne",
                CorHeraldica.LARANJA);
        Casa frey = casas.cadastrar("Frey", "Permanecemos Unidos",
                "Duas torres azuis ligadas por uma ponte sobre campo cinza", "As Gêmeas", "Terras Fluviais",
                CorHeraldica.PRATA);
        Casa bolton = casas.cadastrar("Bolton", "Nossas Lâminas São Afiadas",
                "Homem esfolado rosado sobre campo vermelho", "Forte do Pavor", "Norte", CorHeraldica.ROSA);
        Casa mormont = casas.cadastrar("Mormont", "Aqui Resistimos",
                "Urso negro sobre campo verde", "Ilha dos Ursos", "Norte", CorHeraldica.VERDE);

        // ---------- Personagens ----------
        personagens.cadastrar("Eddard Stark", "Lorde de Winterfell", Funcao.SENHOR, stark);
        personagens.cadastrar("Catelyn Stark", "Lady de Winterfell", Funcao.SENHORA, stark);
        personagens.cadastrar("Robb Stark", "Herdeiro de Winterfell", Funcao.HERDEIRO, stark);
        personagens.cadastrar("Sansa Stark", "Filha de Eddard Stark", Funcao.MEMBRO, stark);
        personagens.cadastrar("Arya Stark", "Filha de Eddard Stark", Funcao.MEMBRO, stark);
        personagens.cadastrar("Bran Stark", "Filho de Eddard Stark", Funcao.MEMBRO, stark);
        personagens.cadastrar("Rickon Stark", "Filho caçula de Eddard Stark", Funcao.MEMBRO, stark);
        personagens.cadastrar("Jon Snow", "Bastardo de Eddard Stark", Funcao.BASTARDO, stark);
        personagens.cadastrar("Benjen Stark", "Primeiro Patrulheiro", Funcao.PATRULHEIRO, stark);
        personagens.cadastrar("Luwin", "Meistre de Winterfell", Funcao.MEISTRE, stark);

        personagens.cadastrar("Tywin Lannister", "Lorde de Rochedo Casterly", Funcao.SENHOR, lannister);
        personagens.cadastrar("Cersei Lannister", "Rainha dos Sete Reinos", Funcao.REALEZA, lannister);
        personagens.cadastrar("Jaime Lannister", "Cavaleiro da Guarda Real", Funcao.CAVALEIRO, lannister);
        personagens.cadastrar("Tyrion Lannister", "Filho de Tywin Lannister", Funcao.MEMBRO, lannister);

        personagens.cadastrar("Robert Baratheon", "Rei dos Sete Reinos", Funcao.REALEZA, baratheon);
        personagens.cadastrar("Stannis Baratheon", "Lorde de Pedra do Dragão e Mestre dos Navios",
                Funcao.CONSELHEIRO, baratheon);
        personagens.cadastrar("Renly Baratheon", "Lorde de Ponta Tempestade e Mestre das Leis",
                Funcao.CONSELHEIRO, baratheon);
        personagens.cadastrar("Joffrey Baratheon", "Príncipe herdeiro", Funcao.HERDEIRO, baratheon);
        personagens.cadastrar("Myrcella Baratheon", "Princesa", Funcao.REALEZA, baratheon);
        personagens.cadastrar("Tommen Baratheon", "Príncipe", Funcao.REALEZA, baratheon);

        personagens.cadastrar("Viserys Targaryen", "Pretendente ao Trono de Ferro, exilado em Pentos",
                Funcao.REALEZA, targaryen);
        personagens.cadastrar("Daenerys Targaryen", "Princesa exilada em Pentos", Funcao.REALEZA, targaryen);

        personagens.cadastrar("Hoster Tully", "Lorde de Correrrio", Funcao.SENHOR, tully);
        personagens.cadastrar("Edmure Tully", "Herdeiro de Correrrio", Funcao.HERDEIRO, tully);
        personagens.cadastrar("Brynden Tully", "Cavaleiro, tio de Catelyn Stark", Funcao.CAVALEIRO, tully);

        personagens.cadastrar("Lysa Arryn", "Lady do Ninho da Águia", Funcao.SENHORA, arryn);
        personagens.cadastrar("Robin Arryn", "Lorde do Ninho da Águia", Funcao.SENHOR, arryn);

        personagens.cadastrar("Balon Greyjoy", "Lorde de Pyke", Funcao.SENHOR, greyjoy);
        personagens.cadastrar("Theon Greyjoy", "Herdeiro de Pyke, pupilo em Winterfell", Funcao.HERDEIRO, greyjoy);
        personagens.cadastrar("Asha Greyjoy", "Filha de Balon Greyjoy", Funcao.MEMBRO, greyjoy);

        personagens.cadastrar("Mace Tyrell", "Lorde de Jardim de Cima", Funcao.SENHOR, tyrell);
        personagens.cadastrar("Loras Tyrell", "Cavaleiro das Flores", Funcao.CAVALEIRO, tyrell);
        personagens.cadastrar("Margaery Tyrell", "Filha de Mace Tyrell", Funcao.MEMBRO, tyrell);

        personagens.cadastrar("Doran Martell", "Príncipe de Dorne", Funcao.SENHOR, martell);
        personagens.cadastrar("Oberyn Martell", "A Víbora Vermelha de Dorne", Funcao.MEMBRO, martell);

        personagens.cadastrar("Walder Frey", "Lorde da Travessia", Funcao.SENHOR, frey);
        personagens.cadastrar("Roose Bolton", "Lorde do Forte do Pavor", Funcao.SENHOR, bolton);

        personagens.cadastrar("Jeor Mormont", "Lorde Comandante da Patrulha da Noite", Funcao.PATRULHEIRO, mormont);
        personagens.cadastrar("Jorah Mormont", "Cavaleiro exilado", Funcao.CAVALEIRO, mormont);

        // Sem casa cadastrada 
        personagens.cadastrar("Varys", "Mestre dos Sussurros", Funcao.CONSELHEIRO, null);
        personagens.cadastrar("Petyr Baelish", "Mestre da Moeda", Funcao.CONSELHEIRO, null);
        personagens.cadastrar("Pycelle", "Grande Meistre", Funcao.MEISTRE, null);
        personagens.cadastrar("Barristan Selmy", "Lorde Comandante da Guarda Real", Funcao.CAVALEIRO, null);

        // ---------- Unidades militares (efetivos fictícios) ----------
        unidades.cadastrar(TipoUnidade.INFANTARIA, "Lanceiros de Winterfell", 6000, stark);
        unidades.cadastrar(TipoUnidade.CAVALARIA, "Cavaleiros do Norte", 1500, stark);
        unidades.cadastrar(TipoUnidade.ARQUEIROS, "Arqueiros de Winterfell", 2000, stark);

        unidades.cadastrar(TipoUnidade.INFANTARIA, "Lanceiros de Rochedo Casterly", 12000, lannister);
        unidades.cadastrar(TipoUnidade.CAVALARIA, "Cavaleiros das Terras Ocidentais", 4000, lannister);
        unidades.cadastrar(TipoUnidade.ARQUEIROS, "Arqueiros de Lannisport", 3500, lannister);
        unidades.cadastrar(TipoUnidade.MARINHA, "Frota de Lannisport", 800, lannister);

        unidades.cadastrar(TipoUnidade.INFANTARIA, "Patrulha da Cidade (Mantos Dourados)", 2000, baratheon);
        unidades.cadastrar(TipoUnidade.CAVALARIA, "Cavaleiros da Tempestade", 3500, baratheon);
        unidades.cadastrar(TipoUnidade.MARINHA, "Frota Real", 4000, baratheon);

        unidades.cadastrar(TipoUnidade.INFANTARIA, "Lanceiros do Tridente", 4500, tully);
        unidades.cadastrar(TipoUnidade.ARQUEIROS, "Arqueiros de Correrrio", 1200, tully);

        unidades.cadastrar(TipoUnidade.CAVALARIA, "Cavaleiros do Vale", 3000, arryn);
        unidades.cadastrar(TipoUnidade.INFANTARIA, "Guarda do Ninho da Águia", 4000, arryn);

        unidades.cadastrar(TipoUnidade.MARINHA, "Frota de Ferro", 5000, greyjoy);
        unidades.cadastrar(TipoUnidade.INFANTARIA, "Saqueadores de Pyke", 3000, greyjoy);

        unidades.cadastrar(TipoUnidade.INFANTARIA, "Lanceiros de Jardim de Cima", 20000, tyrell);
        unidades.cadastrar(TipoUnidade.CAVALARIA, "Cavaleiros da Campina", 8000, tyrell);
        unidades.cadastrar(TipoUnidade.ARQUEIROS, "Arqueiros da Campina", 6000, tyrell);
        unidades.cadastrar(TipoUnidade.MARINHA, "Frota de Jardim de Cima", 2500, tyrell);

        unidades.cadastrar(TipoUnidade.INFANTARIA, "Lanceiros de Dorne", 7000, martell);
        unidades.cadastrar(TipoUnidade.CAVALARIA, "Cavalaria das Areias", 2500, martell);

        unidades.cadastrar(TipoUnidade.INFANTARIA, "Lanceiros das Gêmeas", 3000, frey);
        unidades.cadastrar(TipoUnidade.ARQUEIROS, "Arqueiros da Travessia", 1000, frey);

        unidades.cadastrar(TipoUnidade.INFANTARIA, "Homens do Forte do Pavor", 5000, bolton);
        unidades.cadastrar(TipoUnidade.INFANTARIA, "Guerreiros da Ilha dos Ursos", 600, mormont);
        // A Casa Targaryen, no exílio, fica sem unidade.
    }
}
