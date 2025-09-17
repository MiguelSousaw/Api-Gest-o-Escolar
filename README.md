# 🎓 API de Gestão Escolar

Esta é a **API RESTful** para o Sistema de Gestão Escolar, desenvolvida em **Grails**.  
Ela fornece os endpoints para gerenciar **Alunos**, **Cursos** e **Matrículas**, integrando-se ao front-end em React.

---

## 🚀 Tecnologias
- [Grails](https://grails.org/) (Groovy on JVM)
- GORM para persistência
- MySQL (ajuste conforme seu banco)
- Gradle para build e dependências

---

## 📂 Estrutura Principal
grails-app/
├─ controllers/ # Controladores REST (ex.: CursoController, AlunoController)
├─ domain/ # Domínios com relacionamentos (hasMany, belongsTo)
├─ conf/ # Configurações (application.yml, DataSource.groovy)
src/ # Código auxiliar e testes
build.gradle # Configurações do Gradle


---

## 📖 Funcionalidades
- CRUD de **Cursos**, **Alunos** e **Matrículas**.  
- Relacionamentos:
  - `Curso hasMany Matriculas`
  - `Aluno hasMany Matriculas`
  - `Matricula belongsTo Curso e Aluno`.  
- Retorno em formato **JSON** para consumo pelo front-end.  
- Tratamento básico de erros e validações com Grails Constraints.  

---

## 🔗 Endpoints Principais
| Método | Endpoint         | Descrição                   |
|--------|-----------------|----------------------------|
| GET    | `/cursos`        | Lista todos os cursos      |
| POST   | `/cursos`        | Cria um novo curso         |
| PUT    | `/cursos/:id`    | Atualiza um curso          |
| DELETE | `/cursos/:id`    | Remove um curso            |
| GET    | `/alunos`        | Lista todos os alunos      |
| POST   | `/alunos`        | Cria um novo aluno         |
| PUT    | `/alunos/:id`    | Atualiza um aluno          |
| DELETE | `/alunos/:id`    | Remove um aluno            |
| POST   | `/matriculas`    | Cria uma matrícula         |
| GET    | `/matriculas`    | Lista todas as matrículas  |

---

## ⚙️ Requisitos
- **Java** 11 ou superior  
- **Grails** 5.x  
- **MySQL** em execução  
- Gradle (embutido no Grails)

---

## ▶️ Como Rodar o Projeto
1. **Clone o repositório**  
   ```bash
   git clone https://github.com/MiguelSousaw/Api-Gest-o-Escolar.git
   cd Api-Gest-o-Escolar
- Configure o banco
- Abra grails-app/conf/application.yml e ajuste as credenciais do MySQL (usuário, senha, URL).
- Inicie a aplicação [grails run-app]
Acesse a API
Endereço padrão: http://localhost:8080
