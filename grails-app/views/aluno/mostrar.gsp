<!DOCTYPE html>
<html>
<head>
    <meta name="layout" content="main"/>
    <title>Detalhes do Aluno</title>
    <script src="https://code.jquery.com/jquery-3.6.0.min.js"></script>
    <style>
        table { border-collapse: collapse; }
        td, th { border: 1px solid #ccc; padding: 5px 10px; }
    </style>
</head>
<body>

<h1>Detalhes do Aluno</h1>

<div id="aluno-detalhes">
    <p><strong>Nome:</strong> <span id="nome">Carregando...</span></p>
    <p><strong>Email:</strong> <span id="email">Carregando...</span></p>
    <p><strong>Data Nascimento:</strong> <span id="dataNascimento">Carregando...</span></p>
</div>

<g:link action="atualizar" id="${params.id}">Editar</g:link> |
<g:link action="index">Voltar</g:link>

<script>
$(document).ready(function() {
    const alunoId = "${params.id}";

    // Função para formatar datas de forma segura (JS puro)
    function formatData(data) {
        if (!data) return 'Não informado';
        // Substitui espaço por T para ISO
        const d = new Date(data.replace(' ', 'T'));
        if (isNaN(d.getTime())) return 'Data inválida';

        // CONCATENAÇÃO INVÉS DE TEMPLATE LITERAL
        var dia = ("0" + d.getDate()).slice(-2);
        var mes = ("0" + (d.getMonth() + 1)).slice(-2);
        var ano = d.getFullYear();
        return dia + "/" + mes + "/" + ano;
    }

    // Requisição JSON
    $.getJSON('/aluno/mostrar/' + alunoId + '?format=json')
        .done(function(aluno) {
            if (aluno) {
                $('#nome').text(aluno.nome || 'Não informado');
                $('#email').text(aluno.email || 'Não informado');
                $('#dataNascimento').text(formatData(aluno.dataNascimento));
            } else {
                $('#aluno-detalhes').html('<p>Aluno não encontrado.</p>');
            }
        })
        .fail(function() {
            $('#aluno-detalhes').html('<p>Erro ao carregar os dados do aluno.</p>');
        });
});
</script>

</body>
</html>
