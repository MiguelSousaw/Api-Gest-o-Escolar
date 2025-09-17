package escolaapp
import grails.converters.JSON

class CursosController { 
    static responseFormats = ['json']
    static allowedMethods = [
        listar: "GET",
        mostrar: "GET",
        atualizar: ["GET","PUT"],
        salvar: ["GET", "POST"],
        deletar: "DELETE"
    ]

    def pesquisar() {
        String termo = params.termo?.trim()
        if(!termo) {
            render Cursos.list() as JSON
            return
        }

        def cursos = Cursos.createCriteria().list {
            or {
                ilike("titulo", "%${termo}%")
                ilike("descricao", "%${termo}%")
                // Para datas, tentamos interpretar o termo como Date
                try{
                    def id = termo.toLong()
                    like("id", id)
                    matriculas {
                        like("id", id)
                    }
                    like("cargaHoraria", "%${termo}%")
                } catch(Exception e) {
                    // ignora se não for número
                }

            }
        }

        render cursos as JSON
    }

    def index() {
        render(view: "/cursos/index")
    }

    def listar(){
        try {
        def cursos = Cursos.findAll()
        render cursos as JSON
    } catch (Exception e) {
        println "Erro listar cursos: ${e.message}"
        e.printStackTrace()
        render(status: 500, text: "Erro ao listar cursos")
    }
    }

    def mostrar(Long id){
        def curso = Cursos.get(id)
        if(curso){
            render (view: "mostrar", model: [curso: curso])
        } else {
            render status: 404
        }
    }

    def atualizar(Long id){
        def curso = Cursos.get(id)
        if (!curso) {
            render status: 404, text: "Curso não encontrado"
            return
        }

        if (request.method == 'GET') {
            // Abrir formulário de edição
            render(view: "edit", model: [cursoInstance: curso])
            return
        }

        // PUT → atualizar dados
        curso.properties = request.JSON ?: params
        if (curso.save(flush: true)) {
            flash.message = "Curso atualizado com sucesso!"
            redirect(view: "index")
        } else {
            flash.message = "Erro ao atualizar curso!"
            render(view: "edit", model: [cursoInstance: curso])
        }
    }
    
    def salvar(){
         def curso = new Cursos(request.JSON ?: params)

        if (curso.save(flush: true)) {
            if (request.format == 'json') {
                render curso as JSON
            } else {
                flash.message = "Curso criado com sucesso!"
                redirect(view: "index")
            }
        } else {
            if (request.format == 'json') {
                render status: 400
            } else {
                flash.message = "Erro ao criar curso!"
                render(view: "create", model: [cursoInstance: curso])
            }
        }
    }

    def criar(){
        render (view: "create", model: [cursoInstance: new Cursos()])
    }

    def deletar(Long id){
        def curso = Cursos.get(id)
        if (curso){
            curso.delete(flush: true)
            render status: 204
        } else {
            render (status: 404, text: "Curso não encontrado")
        }
    }
}
