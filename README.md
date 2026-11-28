## Como Compilar e Executar

### Pré-requisitos
- **Java Development Kit (JDK)** instalado e configurado no PATH
- **SQLite** instalado

### Via Terminal

Abra o terminal na pasta raiz do projeto (`Consultorio-main`) e execute:

1. **Compilar o código:**

```bash
javac -d out -sourcepath src/main/java src/main/java/br/edu/consultorio/Main.java
```

2. **Executar o `Main.java`:**

* **Windows (PowerShell ou CMD):**
```bash
java -cp "out;src/main/resources" br.edu.consultorio.Main
```

* **Linux / macOS:**
```bash
java -cp "out:src/main/resources" br.edu.consultorio.Main
```

### Via IDE (IntelliJ IDEA, Eclipse ou VS Code)

1. Abra a pasta raiz do projeto na sua IDE.
2. Navegue até `src/main/java/br/edu/consultorio/Main.java`.
3. Execute o método `main` (botão **Run**).

> **Observação:** execute sempre a partir da pasta raiz do projeto para que o programa localize corretamente o banco de dados `consultorio.db`.
