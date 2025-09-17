<!DOCTYPE html>
<html>
<head>
    <meta name="layout" content="main"/>
    <title>Lista de Alunos</title>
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
            margin:20px 10px;
            display: flex;
            align-items: center;
            justify-content: center;
            gap: 20px;
        }
    </style>
</head>
<body>

<h1>Alunos</h1>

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
            <th>Email</th>
            <th>Matriculas</th>
            <th>Data Nascimento</th>
            <th>Ações</th>
        </tr>
    </thead>
    <tbody id="aluno-list"></tbody>
</table>

<div class="links">
    <g:link controller="aluno" action="criar" class="links-item">Criar Novo Aluno</g:link>
    <g:link controller="cursos" action="index" class="links-item">Listar Cursos</g:link>
    <g:link controller="matricula" action="index" class="links-item">Listar Matrículas</g:link>
</div>


<script>
    function atualizarTabela(alunos) {
        $("#aluno-list").empty(); // Limpa a tabela

        alunos.filter(a => a != null).forEach(a => {
            let dataFormatada = a.dataNascimento 
                ? new Date(a.dataNascimento).toISOString().split('T')[0] 
                : '';

            let matriculas = (a.matriculas && a.matriculas.length)
                ? a.matriculas.map(m => m.id).join(", ")
                : '';

            let row = "<tr>" +
                "<td>" + (a.id || '') + "</td>" +
                "<td>" + (a.nome || '') + "</td>" +
                "<td>" + (a.email || '') + "</td>" +
                "<td>" + matriculas + "</td>" +
                "<td>" + dataFormatada + "</td>" +
                "<td>" +
                "<a href='/aluno/mostrar/" + a.id + "'>Ver</a> | " +
                "<a href='/aluno/atualizar/" + a.id + "?form=true'>Editar</a> | " +
                "<form action='/aluno/deletar/" + a.id + "' method='post' style='display:inline'>" +
                    "<input type='hidden' name='_method' value='DELETE'/>" +
                    "<input type='submit' value='Deletar' onclick='return confirm(\"Tem certeza que deseja deletar este aluno?\")'/>" +
                "</form>" +
                "</td>" +
                "</tr>";

            $("#aluno-list").append(row);
        });
    }

    // Lista completa ao abrir a página
    $.getJSON("/aluno/listar", function(data) {
        atualizarTabela(data);
    });

    // Pesquisa dinâmica
    $("#btnPesquisar").click(function() {
        let termo = $("#pesquisa").val().trim();
        if (termo === "") {
            $.getJSON("/aluno/listar", function(data) {
                atualizarTabela(data);
            });
            return;
        }

        $.getJSON("/aluno/pesquisar", { termo: termo }, function(data) {
            atualizarTabela(data);
        });
    });

    // Limpar filtro e mostrar todos
    $("#btnLimpar").click(function() {
        $("#pesquisa").val("");
        $.getJSON("/aluno/listar", function(data) {
            atualizarTabela(data);
        });
    });
</script>

</body>
</html>
