package escolaapp

class Matricula {

    Date dataMatricula
    BigDecimal valorPago

    Aluno aluno
    Cursos curso

    // Define belongsTo apenas para Aluno
    // Isso garante que, se um Aluno for deletado, suas matrículas também serão deletadas
    // Mas apagar uma matrícula não apaga aluno nem curso
    static belongsTo = [aluno: Aluno]

    static constraints = {
        dataMatricula nullable: false
        valorPago nullable: false, min: 0.0G
        aluno nullable: false
        curso nullable: false
    }

    static mapping = {
        version false
        // Evita duplicidade de ids para Hibernate
        id generator: 'identity'
    }
}
