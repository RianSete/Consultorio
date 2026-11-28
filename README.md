## Como Compilar e Executar

### Pré-requisitos
- **Java Development Kit (JDK) 21** ou superior
- **Apache Maven** *(necessário apenas para execução via terminal; IDEs já trazem suporte embutido)*
- **SQLite** instalado (opcional)

> Caso deseje, não é necessário instalar o SQLite separadamente — o driver `sqlite-jdbc` já está configurado no `pom.xml` e cria/inicializa o banco automaticamente.

---

### Opção 1: Via IDE (IntelliJ IDEA, Eclipse ou VS Code)

1. Abra a pasta raiz do projeto (`Consultorio-main`) como um **Projeto Maven** (usando o arquivo `pom.xml`).
2. Aguarde a IDE baixar a dependência do SQLite automaticamente.
3. Abra o arquivo `src/main/java/br/edu/consultorio/Main.java`.
4. Execute o método `main` (botão **Run**).

---

### Opção 2: Via Terminal (Maven)

Abra o terminal na pasta raiz do projeto (onde está o `pom.xml`) e execute:

1. **Compilar o projeto e baixar as dependências:**
```bash
mvn clean compile
```

2. **Executar o `Main.java`:**
```bash
mvn -q exec:java "-Dexec.mainClass=br.edu.consultorio.Main"
```

---

### Banco de Dados

Ao executar a aplicação a partir da pasta raiz do projeto, o arquivo `consultorio.db` é aberto (ou criado automaticamente) usando a estrutura definida em `src/main/resources/schema.sql`.
