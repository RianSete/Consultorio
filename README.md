## Como Compilar e Executar

### Pré-requisitos
- **Java Development Kit (JDK)** *(verifique a versão exata definida no `pom.xml`, ex.: JDK 17+)*
- **Apache Maven** (3.6 ou superior)
- **Git** (opcional, para clonar o repositório)

Confirme se as ferramentas estão disponíveis no terminal:

```bash
java -version
mvn -version
```

---

### 1. Obter o código-fonte

```bash
git clone [https://github.com/](https://github.com/)<seu-usuario>/<nome-do-repositorio>.git
cd <nome-do-repositorio>
```

*(Caso tenha baixado o `.zip`, extraia-o e navegue até a pasta raiz onde está o arquivo `pom.xml`.)*

---

### 2. Compilar o projeto

Na raiz do projeto, execute o comando abaixo para baixar as dependências declaradas no `pom.xml` e compilar o código:

```bash
mvn clean compile
```

Para gerar também o pacote `.jar` no diretório `target/`:

```bash
mvn clean package
```

---

### 3. Executar a aplicação

#### Via linha de comando (Maven)

```bash
mvn exec:java "-Dexec.mainClass=br.edu.consultorio.Main"
```

#### Via IDE (IntelliJ IDEA, Eclipse ou VS Code)
1. Importe o diretório como um **Projeto Maven** (a partir do arquivo `pom.xml`).
2. Aguarde o Maven resolver e baixar as dependências automaticamente.
3. Abra `src/main/java/br/edu/consultorio/Main.java` e execute o método `main`.

---

### Banco de Dados

O projeto utiliza **SQLite**, com o arquivo `consultorio.db` na raiz e o script de estrutura em `src/main/resources/schema.sql`. Execute sempre os comandos a partir da pasta raiz do projeto para que a aplicação localize o banco corretamente.
