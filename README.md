# Sistema para Gerenciamento de Consultório
## Como Compilar e Executar

### Pré-requisitos
- **Java Development Kit (JDK) 21** ou superior
- **Apache Maven** *(necessário apenas para execução via terminal; IDEs já trazem suporte embutido)*
- **SQLite** instalado (opcional)

> Caso deseje, não é necessário instalar o SQLite separadamente — o driver `sqlite-jdbc` já está configurado no `pom.xml` e cria/inicializa o banco automaticamente.

---

### Via IDE (VS Code, IntelliJ IDEA ou Eclipse)

1. Abra a pasta raiz do projeto — a que contém o arquivo `pom.xml` — na sua IDE.
   - *No **VS Code**, utilize a extensão **Extension Pack for Java**.*
   - *No **Eclipse**, use **File → Import → Maven → Existing Maven Projects**.*
2. Aguarde a IDE carregar o `pom.xml` e baixar automaticamente a dependência do SQLite.
3. Navegue até `src/main/java/br/edu/consultorio/Main.java`.
4. Execute o método `main` (botão **Run**).

> **Observação:** execute sempre a partir da pasta raiz do projeto para que o programa localize corretamente o banco de dados `consultorio.db`.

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
