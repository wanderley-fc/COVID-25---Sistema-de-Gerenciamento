# 🩺 COVID-25 - Sistema de Gerenciamento

Sistema desktop Java (Javafx + SQLite) para gerenciamento de pacientes afetados pela Covid-25. Este sistema adota uma arquitetura limpa e compacta, com separação de responsabilidades em pacotes específicos para entidades, repositórios, serviços e interface gráfica.

## 📋 Requisitos

- **Java JDK 24**  
  [Download oficial - Adoptium](https://adoptium.net/en-GB/download/)  
  [Download direto (Windows)](https://github.com/adoptium/temurin24-binaries/releases/download/jdk-24.0.1%2B9/OpenJDK24U-jdk_x64_windows_hotspot_24.0.1_9.zip)

- **Apache Maven 3.9+**  
  [Download oficial](https://maven.apache.org/)  
  [Download direto (ZIP)](https://ftp.unicamp.br/pub/apache/maven/maven-3/3.9.9/binaries/apache-maven-3.9.9-bin.zip)


## ⚙️ Configuração

### Variáveis de ambiente (Windows)

```cmd
set JAVA_HOME=<caminho_para_o_jdk>
set PATH=%JAVA_HOME%\bin;%PATH%

set MAVEN_HOME=<caminho_para_o_maven>
set PATH=%MAVEN_HOME%\bin;%PATH%
```

### Variáveis de ambiente (Linux/macOS)

```bash
export JAVA_HOME=/caminho/para/o/jdk
export PATH=$JAVA_HOME/bin:$PATH

export MAVEN_HOME=/caminho/para/o/maven
export PATH=$MAVEN_HOME/bin:$PATH
```


## 🚀 Como executar o projeto

### Executar diretamente com Maven

```bash
mvn -s maven-settings.xml clean javafx:run
```

### 🚨 Atenção! Tenha certeza que o caminho para o projeto não contenha espaços!
```     
❌ C:\Users\Jou A Kim\Api do Jou\COVID-25\

✅ C:\Users\Jou\Api\COVID-25\
```


## 📌 Escopo do Projeto

Funcionalidades disponíveis no sistema:

### ✅ Cadastro de Pacientes

- Inserir, editar e remover pacientes
- Dados de registro: `nome`, `cpf`, `data de nascimento`, `cidade`, `estado`, `data de registro`


### ✅ Cadastro de testes e óbitos

- Inserir e remover testes e óbitos
- Dados do teste: `cpf`, `data de teste`, `resultado`
- Dados do teste: `cpf`, `data de óbito`


### ✅ Importação de pacientes de arquivos .txt

Formato reconhecido:
```
Rafael Augusto Nunes
963.852.741-66
25/12/1980
Recife/PE

Juliana Barbosa Martins
258.147.369-99
07/06/1993
Fortaleza/CE

Bruno César Tavares
741.963.852-33
03/04/1984
Manaus/AM

Aline Cristina Duarte
654.321.987-44
19/10/1989
Brasília/DF
```

### ✅ Importação de testes de arquivos .txt

Formato reconhecido:
```
963.852.741-66
03/11/2023
negativo

258.147.369-99
07/11/2024
positivo
```

### ✅ Importação de óbitos de arquivos .txt

Formato reconhecido:
```
741.963.852-33
03/11/2024
```

### ✅ Geração de relatórios com filtros e exportação em formato .txt 

- Filtros incluídos: `nome`, `cpf`, `idade mínima`, `idade máxima`, `ano`, `mês`, `status`
- Status: `não testado`, `testado negativo`, `testado positivo`, `óbito`
  
Exemplo de relatório (sem filtros):
```text
----- RELATÓRIO DE PACIENTES COVID-25 -----------------

Filtros aplicados:
Nome: 
CPF: 
Idade: 0 a 100+ anos
Status: Todos

----- RESULTADOS --------------------------------------

1. Rafael Augusto Nunes
   CPF: 963.852.741-66
   Nascimento: 25/12/1980 (44 anos)
   Localidade: Recife/PE
   Cadastrado em: 27/06/2025
   Status: Testado negativo em 03/11/2023

2. Juliana Barbosa Martins
   CPF: 258.147.369-99
   Nascimento: 07/06/1993 (32 anos)
   Localidade: Fortaleza/CE
   Cadastrado em: 27/06/2025
   Status: Testado positivo em 07/11/2024

3. Bruno César Tavares
   CPF: 741.963.852-33
   Nascimento: 03/04/1984 (41 anos)
   Localidade: Manaus/AM
   Cadastrado em: 27/06/2025
   Status: Óbito em 03/11/2024

4. Aline Cristina Duarte
   CPF: 654.321.987-44
   Nascimento: 19/10/1989 (35 anos)
   Localidade: Brasília/DF
   Cadastrado em: 27/06/2025
   Status: Não testado

--------------------------------------------------------------------------------
Total de pacientes: 4
(1 positivo, 1 negativo, 1 não testado, 1 óbito)
```


### ✅ Interface Gráfica (javafx)

- Tela principal com gráfico de setores para monitoramento de pacientes
- Botões: `(menu) iserir/editar`, `(menu) remover`, `(menu) importar`, `listar`, `resetar`, `sobre`
- Acesso às funcionalidades do programa através de Diálogos Modais

<img src="MainFrame.jpg" alt="Tela Principal" style="width:600px; height:auto;" />

Exemplo de cadástro de paciente:

<img src="CadastroPaciente.jpg" alt="Cadastro" style="width:600px; height:auto;" />

Exemplo de relatório (com filtros):

<img src="Listagem.jpg" alt="Listagem" width="480" />


## 📜 Regras de Negócio

### ✅ Validações 

O presente programa possui duas camadas de validação de dados com protocolos específicos por tipos de dados:

- CPF: é verificada apenas a formatação (ex: nnn.nnn.nnn-nn, n = número); a validade da sequência NÃO é verificada. O atual programa permite a inserção de CPFs com ou sem formatação.

- Nome: são verificados apenas os caracteres utilizados na composição do nome. Caracteres padrão de nomes são permitidos. NÃO é verificada a validade dos nomes das cidades cadastradas, mas é estabelecido um tamanho máximo de 40 caracteres (incluindo espaços) para nomes de cidades e um tamanho máximo de 80 caracteres para nomes pessoais. Estados são considerados válidos EXCLUSIVAMENTE em formato de sigla e só são permitidos estados brasileiros (ex: RJ).    

- Data: só são registradas as datas que seguem a formatação: dd/mm/aaaa (d = dia, m = mês, a = ano). Não são permitidas datas impossíveis (ex: 31/02/2002) e datas futuras não são aceitas. Datas de nascimento só são consideradas válidas se a idade calculada do paciente for menor ou igual a 120 anos. 


### 📝 Registros

O presente programa foi projetado para mostrar o panorama PRESENTE dos casos de Covid-25.
Nesse sentido, não estão incluídas funcionalidades para mostrar dados de crescimento ou decrescimento ao longo do tempo.

Protocolos de registro:
- Pacientes: se os dados do paciente forem validados pela primeira camada, estão o registro será realizado, desde que não haja outro paciente com o mesmo CPF já cadastrado no sistema.

- Testes: na arquitetura do presente programa, é permitido apenas um registro de teste por paciente. Se um paciente já possui um teste registrado, então esse teste será substituido ao ser registrado um novo teste para o mesmo CPF. Nessa substituição, não será levada em consideração a data dos testes. Não é permitido cadastrar testes para pacientes que possuem cadastro de óbito. Não é permitido registrar testes com data anterior à data de nascimento do paciente.

- Óbitos: na arquitetura do presente programa, ao cadastrar o óbito de um paciente, se esse paciente tinha um teste cadastrado, então esse teste será imediatamente apagado. Não é permitido cadastrar novos óbitos para pacientes que já possuem esse cadastro e não é permitido cadastrar óbitos com data anterior à data de nascimento registrada.   


### 🚚 Importações 

Qualquer importação passará por um processo de verificação antes de ser inserida no banco de dados do programa.
Nesse processo, serão realizadas as verificações de primeira e segunda camada. No caso de se tratar de uma importação de óbitos ou pacientes, será realizada uma terceira verificação. Além de comparar os CPFs do arquivo de texto com os CPFs registrados no banco (1ª e 2ª camada), os CPFs do arquivo de texto serão comparados entre si (3ª verificação). Caso haja duplicidade, a importação será abortada. Qualquer problema encontrado durante qualquer validação será informado para o usuário, especificando o erro e a linha na qual o mesmo foi localizado.  


## 🗂 Estrutura de Diretórios

```text
COVID-25/
├── src/
│   ├── Main.java
│   ├── Entities/
│   │   ├── FiltroEntity.java
│   │   ├── ObitoEntity.java
|   |   ├── PacienteEntity.java
│   │   └── TesteEntity.java
│   ├── Models/
│   │   ├── CpfLinhaModel.java
│   │   └── PieChartModel.java
│   ├── Repositories/
│   │   ├── SQLiteBaseRepository.java
│   │   ├── PacienteRepository.java
│   │   ├── ObitoRepository.java
│   │   └── TesteRepository.java
│   ├── resources/
│   │   └── images/
│   ├── Services/
│   │   └── GerenciadorService.java
│   ├── Uteis/
│   |   ├── CPFUtils.java
│   |   ├── DateUtils.java
│   │   └── NameUtils.java
│   └── Views/
|       ├── styles/
|       |   └──style.css
│       ├── DlgBuscar.fxml
│       ├── DlgBuscarController.java
│       ├── DlgFiltrar.fxml
│       ├── DlgFiltrarController.java
│       ├── DlgImport.fxml
│       ├── DlgImportController.java
│       ├── DlgListar.fxml
│       ├── DlgListarController.java
│       ├── DlgObito.fxml
│       ├── DlgObitoController.java
│       ├── DlgPaciente.fxml
│       ├── DlgPacienteController.java
│       ├── DlgSobre.fxml
│       ├── DlgSobreController.java
│       ├── FrmPrincipal.fxml
│       ├── FrmPrincipalController.java
│       └── SplashScreen.fxml
├── .m2_repo/
├── dist/
├── openjfx/
├── pom.xml
└── maven-settings.xml  
```

## 📦 Dependência JDBC do SQLite

- Driver usado: [`sqlite-jdbc`](https://github.com/xerial/sqlite-jdbc)
- Versão: `3.49.1.0`
- O Maven gerencia automaticamente essa dependência no `pom.xml`:

```xml
<dependency>
  <groupId>org.xerial</groupId>
  <artifactId>sqlite-jdbc</artifactId>
  <version>3.49.1.0</version>
</dependency>
```

## 📘 Licença

Este projeto é de uso **livre**, inclusive para fins comerciais ou acadêmicos, **desde que seja feita a devida atribuição aos autores**.

> Autores: **Fernanda Xabudé**, **Fernando Wanderley**    
> Referência: COVID-25 - Sistema de Gerenciamento
