package escolaapp
import grails.converters.JSON

class MatriculaController {
    static responseFormats = ['json']
    static allowedMethods = [
        listar: "GET",
        mostrar: "GET",
        atualizar: ["PUT","GET"],
        salvar: ["GET", "POST"], 
        deletar: "DELETE"
    ]

    def pesquisar(String termo) {
        // Pesquisa dinâmica em id, data e aluno
        def resultado = Matricula.createCriteria().list {
            or {
                if (termo.isLong()) {  // Se for número, compara ID
                    eq("id", termo.toLong())
                }
                try {
                    def data = Date.parse("yyyy-MM-dd", termo)
                    eq("dataMatricula", data)
                } catch(Exception e) {
                    // ignora se não for data
                }

                try{
                    def aluno = Aluno.get(termo.toLong())
                    eq("aluno", aluno)
                } catch(Exception e) {
                    // ignora se não for aluno
                }

                try{
                    def curso = Cursos.get(termo.toLong())
                    eq("curso", curso)
                } catch(Exception e) {
                    // ignora se não for curso
                }
            }
        }
        render resultado as JSON
    }

    def index() { 
        render(view: "/matricula/index")
    }

    def listar(){
        def matriculas = Matricula.findAll()
        render matriculas as JSON
    }

    def mostrar(Long id){
        def matricula = Matricula.get(id)
        if(matricula){
            render (view: "mostrar", model: [matricula: matricula])
        } else {
            render status: 404
        }
    }

    def atualizar(Long id) {
        def method = request.method?.toUpperCase()
        if (method == "GET") {
            def matricula = Matricula.get(id)
            if (!matricula) {
                flash.message = "Matrícula não encontrada"
                redirect(action: "index")
                return
            }
            def alunos = Aluno.list()
            def cursos = Cursos.list()
            render(view: "atualizar", model: [matricula: matricula, alunos: alunos, cursos: cursos])

        } else if (method == "PUT") {
            try {
                def requestData = request.JSON
                println "DEBUG - Request JSON (atualizar): ${requestData}"

                def matricula = Matricula.get(id)
                if (!matricula) {
                    render(status: 404, text: "Matrícula não encontrada")
                    return
                }

                if (!requestData.dataMatricula) {
                    render(status: 400, text: "Data de matrícula é obrigatória")
                    return
                }

                if (!requestData.valorPago?.toString()?.isNumber()) {
                    render(status: 400, text: "Valor pago inválido")
                    return
                }

                def aluno = Aluno.get(requestData.alunoId as Long)
                def curso = Cursos.get(requestData.cursoId as Long)
                if (!aluno || !curso) {
                    render(status: 400, text: "Aluno ou Curso inválido")
                    return
                }

                matricula.dataMatricula = Date.parse("yyyy-MM-dd", requestData.dataMatricula)
                matricula.valorPago = new BigDecimal(requestData.valorPago.toString())
                matricula.aluno = aluno
                matricula.curso = curso

                if (matricula.save(flush: true)) {
                    render(status: 200, text: "Matrícula atualizada com sucesso!")
                } else {
                    render(status: 400, text: "Erro ao atualizar matrícula: ${matricula.errors}")
                }

            } catch (Exception e) {
                println "DEBUG - Exception (atualizar): ${e.message}"
                render(status: 500, text: "Erro interno: ${e.message}")
            }
        }
    }


    def salvar() {
        try {
            // Parse do JSON do body da requisição
            def requestData = request.JSON
            println "DEBUG - Request JSON: ${requestData}"
            
            // Use requestData em vez de params
            if (!requestData.valorPago) {
                println "DEBUG - Erro: valorPago está faltando no JSON"
                render(status: 400, text: "Valor pago é obrigatório")
                return
            }
            
            if (!requestData.alunoId) {
                println "DEBUG - Erro: alunoId está faltando no JSON"
                render(status: 400, text: "Aluno é obrigatório")
                return
            }
            
            if (!requestData.cursoId) {
                println "DEBUG - Erro: cursoId está faltando no JSON"
                render(status: 400, text: "Curso é obrigatório")
                return
            }
            
            if (!requestData.dataMatricula) {
                println "DEBUG - Erro: dataMatricula está faltando no JSON"
                render(status: 400, text: "Data de matrícula é obrigatória")
                return
            }
            
            // Converta para BigDecimal com segurança
            BigDecimal valor = new BigDecimal(requestData.valorPago.toString())
            
            Matricula matricula = new Matricula()
            matricula.aluno = Aluno.get(requestData.alunoId as Long)
            matricula.curso = Cursos.get(requestData.cursoId as Long)
            matricula.dataMatricula = Date.parse("yyyy-MM-dd", requestData.dataMatricula)
            matricula.valorPago = valor
            
            if (matricula.save(flush: true)) {
                println "DEBUG - Matrícula salva com sucesso: ${matricula.id}"
                render(status: 201, text: "Matrícula criada com sucesso")
            } else {
                println "DEBUG - Erro ao salvar matrícula: ${matricula.errors}"
                render(status: 400, text: "Erro ao salvar matrícula: ${matricula.errors}")
            }
            
        } catch (Exception e) {
            println "DEBUG - Exception: ${e.message}"
            e.printStackTrace()
            render(status: 500, text: "Erro interno: ${e.message}")
        }
    }

    def criar(){
        def alunos = Aluno.list()
        def cursos = Cursos.list()
        render(view: "create", model: [alunos: alunos, cursos: cursos])
    }

    def deletar(Long id){
        def matricula = Matricula.get(id)
        if(matricula){
            matricula.delete(flush: true)
            render status: 204
        } else {
            render status: 404
        }
    }
}