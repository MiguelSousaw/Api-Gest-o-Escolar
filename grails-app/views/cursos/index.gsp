<!DOCTYPE html>
<html>
<head>
    <meta name="layout" content="main"/>
    <title>Lista de Cursos</title>
    <script src="https://code.jquery.com/jquery-3.6.0.min.js"></script>
     <style>
        .links {
            margin-top: 20px;
            padding: 10px;
        }
        .links-item {
            margin-right: 15px;
            background-color: #0099ffff;
            padding: 5px;
            border-radius: 3px;
            color: white;
            font-weight: bold;
            text-decoration: none;
        }
        h1{
            margin-left: 20px;
        }

        .filtro{
            display: flex;
            align-items: center;
            margin: 20px 10px;
            gap: 20px;
            justify-content: center;
        }
    </style>
</head>
<body>

<h1>Cursos</h1>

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
            <th>Nome</th>
            <th>Descrição</th>
            <th>Carga Horária</th>
            <th>Matriculas</th>
            <th>Ações</th>
        </tr>
    </thead>
    <tbody id="cursos-list"></tbody>
</table>
<div class="links">
    <g:link controller="cursos" action="criar" class="links-item">Criar Novo Curso</g:link>
    <g:link controller="aluno" action="index" class="links-item">Listar Alunos</g:link>
    <g:link controller="matricula" action="index" class="links-item">Listar Matrículas</g:link>
</div>


<script>
     function atualizarTabela(cursos) {
        $("#cursos-list").empty(); // Limpa a tabela

        cursos.filter(c => c != null).forEach(c => {

            let matriculas = (c.matriculas && c.matriculas.length)
                ? c.matriculas.map(m => m.id).join(", ")
                : '';

            let row = "<tr>" +
                "<td>" + (c.id || '') + "</td>" +
                "<td>" + (c.titulo || '') + "</td>" +
                "<td>" + (c.descricao || '') + "</td>" +
                "<td>" + (c.cargaHoraria || '') + "</td>" +
                "<td>" + matriculas + "</td>" +
                "<td>" +
                "<a href='/cursos/mostrar/" + c.id + "'>Ver</a> | " +
                "<a href='/cursos/atualizar/" + c.id + "?form=true'>Editar</a> | " +
                "<form action='/cursos/deletar/" + c.id + "' method='post' style='display:inline'>" +
                    "<input type='hidden' name='_method' value='DELETE'/>" +
                    "<input type='submit' value='Deletar' onclick='return confirm(\"Tem certeza que deseja deletar este curso?\")'/>" +
                "</form>" +
                "</td>" +
                "</tr>";

            $("#cursos-list").append(row);
        });
    }

    // Lista completa ao abrir a página
    $.getJSON("/cursos/listar", function(data) {
        atualizarTabela(data);
    });

    // Pesquisa dinâmica
    $("#btnPesquisar").click(function() {
        let termo = $("#pesquisa").val().trim();
        if (termo === "") {
            $.getJSON("/cursos/listar", function(data) {
                atualizarTabela(data);
            });
            return;
        }

        $.getJSON("/cursos/pesquisar", { termo: termo }, function(data) {
            atualizarTabela(data);
        });
    });

    // Limpar filtro e mostrar todos
    $("#btnLimpar").click(function() {
        $("#pesquisa").val("");
        $.getJSON("/cursos/listar", function(data) {
            atualizarTabela(data);
        });
    });
</script>

</body>
</html>
