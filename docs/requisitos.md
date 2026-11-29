# Crônicas de Westeros

**Documento de Requisitos, versão 1.0**

## 1. Identificação

- **Nome:** Crônicas de Westeros
- **Tipo:** aplicação desktop de gerenciamento
- **Linguagem:** Java
- **IDE:** Apache NetBeans
- **Interface gráfica:** Java Swing
- **Paradigma:** Programação Orientada a Objetos
- **Armazenamento:** coleções em memória (`ArrayList`)
- **Universo:** A Song of Ice and Fire
- **Período:** reinado de Robert Baratheon, pouco antes dos acontecimentos de A Game of Thrones

## 2. Descrição

Aplicação destinada ao gerenciamento administrativo das casas nobres de Westeros, permitindo cadastrar, consultar, alterar e excluir informações sobre casas, personagens e unidades militares.

## 3. Objetivo

Desenvolver uma aplicação funcional em Java que demonstre a aplicação dos conceitos de Programação Orientada a Objetos, incluindo encapsulamento, herança, polimorfismo, classes abstratas, interfaces e coleções.

## 4. Requisitos funcionais

| Código | Descrição |
|--------|-----------|
| RF01 | Cadastrar casas nobres. |
| RF02 | Consultar casas cadastradas. |
| RF03 | Editar casas. |
| RF04 | Excluir casas. |
| RF05 | Cadastrar personagens. |
| RF06 | Consultar personagens. |
| RF07 | Editar personagens. |
| RF08 | Excluir personagens. |
| RF09 | Associar personagens às casas. |
| RF10 | Cadastrar unidades militares. |
| RF11 | Consultar unidades militares. |
| RF12 | Editar unidades militares. |
| RF13 | Excluir unidades militares. |
| RF14 | Associar unidades militares às casas. |
| RF15 | Calcular o total de soldados por casa. |
| RF16 | Exibir indicadores gerais. |
| RF17 | Pesquisar casas e personagens por nome. |

## 5. Requisitos não funcionais

| Código | Descrição |
|--------|-----------|
| RNF01 | Desenvolver em Java. |
| RNF02 | Utilizar Java Swing. |
| RNF03 | Aplicar os princípios de POO. |
| RNF04 | Utilizar encapsulamento. |
| RNF05 | Armazenar dados em coleções na memória. |
| RNF06 | Apresentar mensagens de confirmação e erro. |
| RNF07 | Tratar exceções. |
| RNF08 | Manter interface organizada e consistente. |
| RNF09 | Organizar o código em pacotes e classes. |

## 6. Regras de negócio

| Código | Descrição |
|--------|-----------|
| RN01 | Cada casa deverá possuir nome único. |
| RN02 | Cada personagem deverá possuir identificação única. |
| RN03 | Personagens poderão ser associados a casas. |
| RN04 | Casas poderão possuir vários personagens. |
| RN05 | Casas poderão possuir várias unidades militares. |
| RN06 | Toda unidade militar deverá pertencer a uma casa cadastrada. |
| RN07 | A quantidade de soldados deverá ser maior que zero. |
| RN08 | O efetivo total será calculado pela soma das unidades militares. |
| RN09 | Casas com registros associados não poderão ser excluídas. |
| RN10 | Campos obrigatórios não poderão permanecer vazios. |

## 7. Módulos

1. Gerenciamento de Casas Nobres.
2. Gerenciamento de Personagens.
3. Gerenciamento de Exércitos.
4. Painel Geral de Westeros.

## 8. Limites

Não fazem parte da primeira versão: banco de dados, login, simulação de batalhas, inteligência artificial, alianças políticas, sucessões dinásticas e persistência em arquivos.

## 9. Dados

Serão utilizados personagens e casas oficiais do universo ASOIAF. Valores administrativos não estabelecidos no cânone, como estimativas de efetivo militar, poderão ser utilizados como dados fictícios de demonstração.

## 10. Entrega

O projeto completo deverá ser disponibilizado no GitHub, acompanhado de `README.md` com descrição, funcionalidades e instruções de execução.
