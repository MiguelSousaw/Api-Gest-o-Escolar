package escolaapp
import grails.converters.JSON
//import grails.rest.RestfulController
//O codigo converters.JSON tem a função de converter objetos em JSON e vice-versa

class AlunoController {
    static responseFormats = ['json'] /*Definir um responseFormats define que todo arquivo de resposta vai ser um json ou xml*/
    static allowedMethods = [
        listar: "GET", //Permite o método GET para a ação listar
        mostrar: "GET", //Permite o método GET para a ação mostrar
        atualizar: ["GET", "PUT"], //Permite o método PUT para a ação atualizar e GET, pois o usuário será lançado para uma página de edição com o formulário
        salvar: ["GET", "POST"], //permite o método POST para a ação salvar e o método GET seguindo o mesmo raciocínio de atualizar
        deletar: "DELETE" //permite o método DELETE para a ação deletar
    ]

    
    def pesquisar() {
        String termo = params.termo?.trim()
        if(!termo) {
            render Aluno.list() as JSON
            return
        }

        def alunos = Aluno.createCriteria().list {
            or {
                ilike("nome", "%${termo}%")
                ilike("email", "%${termo}%")
                

                // Para datas, tentamos interpretar o termo como Date
                try {
                    def data = Date.parse("yyyy-MM-dd", termo)
                    like("dataNascimento", data)
                } catch(Exception e) {
                    // ignora se não for data
                }

                try{
                    def id = termo.toLong()
                    like("id", id)
                    matriculas {
                        like("id", id)
                    }
                } catch(Exception e) {
                    // ignora se não for número
                }

            }
        } 

        render alunos as JSON
    }


    /*Métodos para listar tanto alunos de forma especifica através do id tanto quanto de forma geral*/
    def index() {
        render(view: "/aluno/index") //Renderiza a view index.gsp localizada na pasta aluno dentro de views
    }

    def listar(){
        def alunos = Aluno.findAll()
        render alunos as JSON // Converte a lista de alunos para JSON
    }

    def mostrar(Long id) {
    def aluno = Aluno.get(id)
    if (!aluno) {
        render status: 404, text: "Aluno não encontrado"
        return
    }

    // Se o request for JSON ou se a URL informar ?format=json, retorna JSON
    if (request.format == 'json' || params.format == 'json') {
        render aluno as JSON
        return
    }

    // Caso contrário, renderiza a view GSP
    render(view: "mostrar", model: [alunoInstance: aluno])
}

   def atualizar(Long id) {
    def aluno = Aluno.get(id)
    if (!aluno) {
        render status: 404, text: "Aluno não encontrado"
        return
    }

    if (request.method == 'GET') {
        render(view: "edit", model: [alunoInstance: aluno])
        return
    }

    // Parse da data manualmente
    def json = request.JSON ?: params
    aluno.nome = json.nome
    aluno.email = json.email
    try {
        aluno.dataNascimento = Date.parse("yyyy-MM-dd", json.dataNascimento.toString())
    } catch(Exception e) {
        render status: 400, text: "Data inválida"
        return
    }

    if (aluno.save(flush: true)) {
        render aluno as JSON
    } else {
        render status: 400, text: "Erro ao atualizar aluno"
    }
}



    def salvar() {
        def json = request.JSON ?: params

        // Tenta converter dataNascimento de string para Date
        if (json.dataNascimento) {
            try {
                json.dataNascimento = Date.parse("yyyy-MM-dd", json.dataNascimento)
            } catch(Exception e) {
                println "Erro ao parsear dataNascimento: ${json.dataNascimento}"
                render status: 400, text: [erro: "Data inválida"] as JSON
                return
            }
        }

        def aluno = new Aluno(json)

        if (!aluno.save(flush: true)) {
            println "ERROS AO SALVAR ALUNO:"
            aluno.errors.allErrors.each { erro ->
                println "Campo: ${erro.field}, Código: ${erro.code}, Mensagem: ${erro.defaultMessage}"
            }

            if (request.format == 'json') {
                render status: 400, text: aluno.errors as JSON
            } else {
                flash.message = "Erro ao criar aluno!"
                render(view: "create", model: [alunoInstance: aluno])
            }
            return
        }

        if (request.format == 'json') {
            render aluno as JSON
        } else {
            flash.message = "Aluno criado com sucesso!"
            redirect(view: "index")
        }
    }



    def criar(){
        render(view: "create", model: [alunoInstance: new Aluno()])
    }


    def deletar(Long id){
        def aluno = Aluno.get(id)
        if (aluno){
            aluno.delete(flush: true)
            render status: 204
        } else {
            render status: 404, text: "Aluno não encontrado"
        }
    }
}

