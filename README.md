# SEAA-app — Sistema de Acompanhamento de Alunos 🏫

O **SEAA-app** é uma aplicação Full-Stack desenvolvida para facilitar o monitoramento pedagógico e o acompanhamento de alunos que apresentam dificuldades de aprendizagem. O sistema permite o cadastro de estudantes com foto, o registro detalhado de relatos pedagógicos e a geração de relatórios personalizados em PDF com um layout lúdico e acolhedor.

---

## 🚀 Funcionalidades

* **Cadastro de Alunos:** Registro de nome, turma, relato pedagógico e upload de foto.
* **Gestão de Relatos:** Opção para editar, complementar ou atualizar o conteúdo dos relatos diretamente pela interface.
* **Filtro por Turma:** Listagem dinâmica dos estudantes baseada na turma selecionada.
* **Relatórios em PDF:** Geração de relatórios de acompanhamento com design lúdico personalizado em segundo plano, utilizando a biblioteca OpenPDF.
* **Banco de Dados Embarcado:** Uso do H2 Database para armazenamento rápido e sem necessidade de configurações complexas de servidores externos.

---

## 🛠️ Tecnologias Utilizadas

### **Back-End**
* **Java 17**
* **Spring Boot 3.x**
    * Spring Data JPA (Persistência de dados)
    * Spring Web (Construção da API REST)
* **OpenPDF** (Geração e estilização de documentos PDF)
* **H2 Database** (Banco de dados em memória/arquivo)

### **Front-End**
* **HTML5 & CSS3** (Interface responsiva com estilo baseado em cards)
* **JavaScript (Vanilla ES6)** (Consumo da API via Fetch, manipulação dinâmica do DOM e lógica de edição em tempo real)

---

## 📁 Estrutura do Projeto

```text
├── src/
│   ├── main/
│   │   ├── java/com/acompanhamento/dificuldades_de_aprendizagem/
│   │   │   ├── controller/      # Rotas da API (Alunos, Turmas, PDF)
│   │   │   ├── model/           # Entidade Aluno
│   │   │   └── repository/      # Comunicação com o Banco de Dados
│   │   └── resources/
│   │       ├── static/          # Front-end (HTML, CSS, JS e Imagens)
│   │       └── application.properties # Configurações do Spring e H2
└── pom.xml                      # Dependências do Maven

⚙️ Como Executar o Projeto Localmente
Pré-requisitos
Java JDK 17 ou superior instalado.

Maven instalado (ou utilize o wrapper ./mvnw incluso).

Passo a Passo
Clone o repositório:

Bash
git clone [https://github.com/eneiaragao/dificuldades-de-aprendizagem.git](https://github.com/eneiaragao/dificuldades-de-aprendizagem.git)
Acesse a pasta do projeto:

Bash
cd dificuldades-de-aprendizagem
Compile e limpe o projeto (essencial para carregar os recursos estáticos como a imagem de fundo do PDF):

Bash
./mvnw clean package
Execute a aplicação:

Bash
./mvnw spring-boot:run
Acesse no seu navegador:

Plaintext
http://localhost:8082
📄 Licença
Este projeto foi desenvolvido para fins educacionais e de apoio pedagógico. Sinta-se livre para utilizar, modificar e distribuir.


---

### ⬆️ Como enviar o Markdown para o GitHub?

Depois de criar e salvar o arquivo `README.md` no seu VS Code, abra o terminal e rode estes comandos para subir a atualização:

```bash
git add README.md
git commit -m "Doc: Adicionando documentação do projeto no README"
git push origin main