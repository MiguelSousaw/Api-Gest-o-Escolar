<!DOCTYPE html>
<html>
<head>
    <meta name="layout" content="main"/>
    <title>Lista de Matrículas</title>
    <script src="https://code.jquery.com/jquery-3.6.0.min.js"></script>
    <style>
        .links { margin-top: 20px; padding: 10px; }
        .links-item { margin-right: 15px; background-color: #0099ffff; padding: 5px; border-radius: 3px; color: white; font-weight: bold; text-decoration: none; }
        h1 { margin-left: 20px; }
        .filtro { display: flex; align-items: center; margin: 20px 10px; gap: 20px; justify-content: center; }
    </style>
</head>
<body>

<h1>Matrículas</h1>

<g:if test="${flash.message}">
    <div class="alert">${flash.message}</div>
</g:if>

<div class="filtro">
    <label>Pesquisar:</label>
    <input type="text" id="pesquisa"/>
    <button id="btnPesquisar">Pesquisar</button>
    <button id="btnLimpar">Limpar</button>
</div>

<table border="1" cellspacing="0" cellpadding="5">
    <thead>
        <tr>
            <th>ID</th>
            <th>Aluno</th>
            <th>Curso</th>
            <th>Data Matrícula</th>
            <th>Ações</th>
        </tr>
    </thead>
    <tbody id="matricula-list"></tbody>
</table>

<div class="links">
    <g:link controller="matricula" action="criar" class="links-item">Criar Nova Matrícula</g:link>
    <g:link controller="aluno" action="index" class="links-item">Listar Alunos</g:link>
    <g:link controller="cursos" action="index" class="links-item">Listar Cursos</g:link>
</div>

<script>
function atualizarTabela(matriculas) {
    $("#matricula-list").empty();
    matriculas.filter(m => m != null).forEach(m => {
        let dataFormatada = m.dataMatricula ? new Date(m.dataMatricula).toISOString().split('T')[0] : '';
        let row = "<tr>" +
            "<td>" + (m.id || '') + "</td>" +
            "<td>" + (m.aluno?.id || '') + "</td>" +
            "<td>" + (m.curso?.id || '') + "</td>" +
            "<td>" + dataFormatada + "</td>" +
            "<td>" +
                "<a href='/matricula/mostrar/" + m.id + "'>Ver</a> | " +
                "<a href='/matricula/atualizar/" + m.id + "?form=true'>Editar</a> | " +
                "<form action='/matricula/deletar/" + m.id + "' method='post' style='display:inline'>" +
                    "<input type='hidden' name='_method' value='DELETE'/>" +
                    "<input type='submit' value='Deletar' onclick='return confirm(\"Tem certeza que deseja deletar esta matrícula?\")'/>" +
                "</form>" +
            "</td>" +
        "</tr>";
        $("#matricula-list").append(row);
    });
}

// Lista completa
$.getJSON("/matricula/listar", function(data) {
    atualizarTabela(data);
});

// Pesquisa dinâmica
$("#btnPesquisar").click(function() {
    let termo = $("#pesquisa").val().trim();
    if (termo === "") {
        $.getJSON("/matricula/listar", function(data) {
            atualizarTabela(data);
        });
        return;
    }
    $.getJSON("/matricula/pesquisar", { termo: termo }, function(data) {
        atualizarTabela(data);
    });
});

// Limpar filtro
$("#btnLimpar").click(function() {
    $("#pesquisa").val("");
    $.getJSON("/matricula/listar", function(data) {
        atualizarTabela(data);
    });
});
</script>

</body>
</html>
