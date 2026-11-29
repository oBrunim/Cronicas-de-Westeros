# Crônicas de Westeros

Aplicação desktop em **Java 17 + Swing** para o gerenciamento administrativo das casas nobres de Westeros: casas, personagens e unidades militares, no reinado de Robert Baratheon, pouco antes de *A Game of Thrones*.

Projeto acadêmico de **Programação I**. Os dados ficam em coleções na memória (`ArrayList`), sem banco de dados e sem arquivos.

![Painel geral](docs/img/painel-geral.png)

## Funcionalidades

| Módulo | O que faz |
|--------|-----------|
| **Painel geral** | Totais de casas, personagens, unidades e soldados; efetivo militar por casa e por tipo de unidade; destaques (maior exército, casa com mais personagens, casas sem exército, personagens sem casa). |
| **Casas** | Cadastrar, consultar, editar e excluir casas. Busca por nome. Ficha lateral com sede, região, brasão, lema, efetivo total, personagens e unidades da casa selecionada. |
| **Personagens** | Cadastrar, consultar, editar e excluir personagens. Busca por nome e filtro por casa (inclusive "Sem casa"). Botão **Associar à casa**. |
| **Exércitos** | Cadastrar, consultar, editar e excluir unidades militares (infantaria, cavalaria, arqueiros e marinha). Filtro por casa, botão **Associar à casa** e tabela de **efetivo por casa**. |

Também há: confirmação antes de excluir, mensagens de sucesso e de erro, ordenação por coluna, atalhos (duplo clique ou `Enter` edita, `Delete` exclui, `Esc` limpa a busca) e o menu **Arquivo** para restaurar os dados de demonstração ou limpar tudo.

| Casas | Personagens |
|:-----:|:-----------:|
| ![Casas](docs/img/casas.png) | ![Personagens](docs/img/personagens.png) |
| **Exércitos** | **Formulário** |
| ![Exércitos](docs/img/exercitos.png) | ![Formulário de unidade](docs/img/formulario-unidade.png) |

## Como executar

**Requisito:** JDK 17 ou superior. O projeto foi compilado com nível de linguagem 17 e verificado em JDK 21. Não há dependências externas.

### Apache NetBeans (recomendado)

1. `File > Open Project` e escolha a pasta `cronicas-de-westeros` (o NetBeans reconhece o `pom.xml` como projeto Maven).
2. Clique em **Run Project** (`F6`). A classe principal é `westeros.Main`.

> Prefere um projeto "Java with Ant"? Crie um *Java Application* vazio e copie a pasta `src/main/java/westeros` para dentro da pasta `src` do novo projeto. Defina `westeros.Main` como classe principal.

### Maven, pela linha de comando

```bash
mvn compile exec:java            # executa direto
mvn package                      # gera target/cronicas-de-westeros-1.0.0.jar
java -jar target/cronicas-de-westeros-1.0.0.jar
```

### Sem Maven, só com o JDK

Linux e macOS:

```bash
mkdir -p out
javac -encoding UTF-8 -d out $(find src/main/java -name "*.java")
java -cp out westeros.Main
```

Windows (PowerShell):

```powershell
New-Item -ItemType Directory -Force out | Out-Null
javac -encoding UTF-8 -d out (Get-ChildItem -Recurse src\main\java -Filter *.java).FullName
java -cp out westeros.Main
```

### Começar sem dados

Por padrão o programa abre com dados de demonstração. Para abrir vazio, passe o argumento `--vazio`:

```bash
java -cp out westeros.Main --vazio
```

## Verificação das regras de negócio

`src/test/java/westeros/VerificacaoDeRegras.java` é um verificador sem frameworks e sem interface gráfica. Ele exercita cada regra (RN01 a RN10) e os requisitos de edição, pesquisa e indicadores, e termina com código 1 se algo falhar.

- **NetBeans:** botão direito no arquivo, **Run File** (`Shift+F6`).
- **Maven:** `mvn -q test-compile exec:java -Dexec.mainClass=westeros.VerificacaoDeRegras -Dexec.classpathScope=test`
- **Só JDK** (depois de compilar em `out`, como acima):

```bash
mkdir -p out-test
javac -encoding UTF-8 -cp out -d out-test src/test/java/westeros/VerificacaoDeRegras.java
java -cp out:out-test westeros.VerificacaoDeRegras      # no Windows, troque ":" por ";"
```

## Estrutura do projeto

```
cronicas-de-westeros/
├── pom.xml
├── README.md
├── docs/
│   ├── requisitos.md              documento de requisitos original
│   └── img/                       imagens deste README
└── src/
    ├── main/java/westeros/
    │   ├── Main.java              ponto de entrada
    │   ├── model/                 entidades e enums do domínio
    │   ├── repository/            interface Repositorio e implementação em memória
    │   ├── service/               regras de negócio, indicadores e dados de demonstração
    │   ├── exception/             exceções de domínio
    │   ├── util/                  validação e formatação de texto
    │   └── view/                  telas Swing, formulários e componentes do tema
    └── test/java/westeros/
        └── VerificacaoDeRegras.java
```

A interface (`view`) só conversa com os serviços (`service`). Os serviços aplicam as regras e usam os repositórios. O modelo não conhece Swing.

### Diagrama de classes (modelo)

```mermaid
classDiagram
    class Descritivel {
        <<interface>>
        +getDescricaoResumida() String
    }
    class Entidade {
        <<abstract>>
        -int id
        -String nome
    }
    class Casa {
        -String lema
        -String brasao
        -String sede
        -String regiao
        -CorHeraldica cor
        +getTotalSoldados() int
        +possuiRegistrosAssociados() boolean
    }
    class Personagem {
        -String titulo
        -Funcao funcao
    }
    class UnidadeMilitar {
        <<abstract>>
        -int quantidade
        +getTipo() TipoUnidade
        +getEquipamentoPadrao() String
    }
    class Infantaria
    class Cavalaria
    class Arqueiros
    class Marinha

    Descritivel <|.. Entidade
    Entidade <|-- Casa
    Entidade <|-- Personagem
    Entidade <|-- UnidadeMilitar
    UnidadeMilitar <|-- Infantaria
    UnidadeMilitar <|-- Cavalaria
    UnidadeMilitar <|-- Arqueiros
    UnidadeMilitar <|-- Marinha
    Casa "1" o-- "0..*" Personagem : membros
    Casa "1" o-- "0..*" UnidadeMilitar : unidades
```

## Dados de demonstração

12 casas (Stark, Lannister, Baratheon, Targaryen, Tully, Arryn, Greyjoy, Tyrell, Martell, Frey, Bolton e Mormont), 43 personagens e 26 unidades militares. Quatro personagens ficam sem casa (Varys, Petyr Baelish, Pycelle e Barristan Selmy) e a Casa Targaryen, no exílio, fica sem unidades.

Casas, personagens, sedes, lemas e brasões vêm do universo de As Crônicas de Gelo e Fogo. **Os efetivos militares são fictícios**, criados só para demonstrar o sistema.

## Decisões de projeto

- **Tipo de unidade editável.** Ao trocar o tipo de uma unidade, ela é recriada na subclasse correta mantendo ID, casa e efetivo.
- **Cor heráldica (extra).** Cada casa tem uma cor de brasão, usada nos escudos das tabelas e nas barras dos gráficos para identificar a casa de relance. Não está nos requisitos e é opcional (o padrão é prata).
- **Exceções não verificadas.** As exceções de domínio estendem `RuntimeException`; a interface é quem decide como mostrá-las.
- **Sem dependências.** O visual (botões, caixas de seleção, barras de rolagem e gráficos) é desenhado com Java 2D sobre o Swing padrão.

## Créditos

*As Crônicas de Gelo e Fogo* (*A Song of Ice and Fire*) pertencem a George R. R. Martin. Este é um projeto acadêmico, sem fins comerciais e sem vínculo oficial com o autor, a editora ou a HBO.
