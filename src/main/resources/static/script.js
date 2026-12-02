// Lista inicial de transações para testes.

// Controla qual transação está sendo editada.

let idEmEdicao = null;

// Lista de transações recebidas da API REST.

let transacoes = [];

// Formata valores no padrão monetário brasileiro.

function formatarMoeda(valor) {

    return valor.toLocaleString("pt-BR", {
        style: "currency",
        currency: "BRL"
    });

}

// Calcula receitas, despesas e saldo.

function atualizarIndicadores() {

    let receitas = 0;
    let despesas = 0;

    transacoes.forEach(transacao => {

        if (transacao.tipo === "Receita") {

            receitas += transacao.valor;

        } else if (transacao.tipo === "Despesa") {

            despesas += transacao.valor;

        }

    });

    let saldo = receitas - despesas;

    document.getElementById("receitas").textContent =
        formatarMoeda(receitas);

    document.getElementById("despesas").textContent =
        formatarMoeda(despesas);

    document.getElementById("saldo").textContent =
        formatarMoeda(saldo);

    atualizarGraficos(receitas, despesas);

}

// Preenche dinamicamente a tabela de transações.

function atualizarTabela() {

    const tabela = document.getElementById(
        "lista-transacoes"
    );

    // Limpa os registros anteriores.
    tabela.innerHTML = "";

// Identifica o filtro selecionado.
const filtro = document.getElementById("filtro-tipo").value;

// Captura o texto pesquisado.
const pesquisa = document.getElementById("pesquisa-transacao")
    .value.toLowerCase().trim();

        // Filtra as transações.
        const transacoesFiltradas = transacoes.filter(transacao => {

            const correspondeTipo =
                filtro === "Todos" || transacao.tipo === filtro;

            const correspondePesquisa =
                transacao.descricao.toLowerCase().includes(pesquisa);

            return correspondeTipo && correspondePesquisa;

        });

        // Verifica se existem resultados.

        if (transacoesFiltradas.length === 0) {

            tabela.innerHTML = `
                <tr>
                    <td colspan="5" class="sem-resultados">
                        Nenhuma transação encontrada.
                    </td>
                </tr>
            `;

            return;
        }

        // Percorre as transações filtradas.
        transacoesFiltradas.forEach(transacao => {

        // Cria uma nova linha.
        const linha = document.createElement("tr");

        // Cria as células da tabela.
        linha.insertCell().textContent = transacao.id;

        linha.insertCell().textContent =
            transacao.descricao;

        linha.insertCell().textContent =
            transacao.tipo;

        const celulaValor = linha.insertCell();

        celulaValor.textContent =
            formatarMoeda(transacao.valor);

        // Define a cor conforme o tipo.
        if (transacao.tipo === "Receita") {

            celulaValor.classList.add("valor-receita");

        } else {

            celulaValor.classList.add("valor-despesa");

        }

                    // Cria a célula de ações.
            const celulaAcoes = linha.insertCell();

            // Botão de edição.
            const botaoEditar = document.createElement("button");

            botaoEditar.textContent = "Editar";
            botaoEditar.classList.add("btn-editar");

            botaoEditar.addEventListener("click", () => {

                editarTransacao(transacao.id);

            });

            // Botão de exclusão.
            const botaoExcluir = document.createElement("button");

            botaoExcluir.textContent = "Excluir";
            botaoExcluir.classList.add("btn-excluir");

            botaoExcluir.addEventListener("click", () => {

                excluirTransacao(transacao.id);

            });

            // Adiciona os botões à célula.
            celulaAcoes.appendChild(botaoEditar);
            celulaAcoes.appendChild(botaoExcluir);

        // Adiciona a linha à tabela.
        tabela.appendChild(linha);

    });

}

// Elementos do formulário.

const formulario = document.getElementById(
    "form-transacao"
);

const botaoNovaTransacao = document.getElementById(
    "nova-transacao"
);

const botaoCancelar = document.getElementById(
    "cancelar"
);

// Abre o formulário.

botaoNovaTransacao.addEventListener("click", () => {

    idEmEdicao = null;

    formulario.reset();

    formulario.hidden = false;

    document.getElementById("descricao").focus();

});

// Fecha o formulário.

botaoCancelar.addEventListener("click", () => {

    idEmEdicao = null;

    formulario.reset();

    formulario.hidden = true;

});

// Cadastra uma nova transação.

formulario.addEventListener("submit", async evento => {

    // Impede o recarregamento da página.
    evento.preventDefault();

    const descricao = document.getElementById(
        "descricao"
    ).value.trim();

    const tipo = document.getElementById(
        "tipo"
    ).value;

    const valor = Number(
        document.getElementById("valor").value
    );

    // Validação dos dados.
    if (descricao === "" ||
        !Number.isFinite(valor) ||
        valor <= 0) {

        alert("Preencha os dados corretamente.");

        return;

    }

    // Gera um novo identificador.
   if (idEmEdicao !== null) {

    try {

        const resposta = await fetch(
            `/api/transacoes/${idEmEdicao}`,
            {
                method: "PUT",

                headers: {
                    "Content-Type": "application/json"
                },

                body: JSON.stringify({
                    descricao: descricao,
                    tipo: tipo,
                    valor: valor
                })
            }
        );

        if (!resposta.ok) {
            throw new Error("Falha ao atualizar transação.");
        }

        await carregarTransacoes();

    } catch (erro) {

        console.error(erro);
        alert("Não foi possível atualizar a transação.");
        return;

    }

} else {

    try {

        // Envia a nova transação para a API REST.
        const resposta = await fetch("/api/transacoes", {
            method: "POST",

            headers: {
                "Content-Type": "application/json"
            },

            body: JSON.stringify({
                descricao: descricao,
                tipo: tipo,
                valor: valor
            })
        });

        // Verifica se o cadastro foi realizado.
        if (!resposta.ok) {
            throw new Error("Falha ao cadastrar transação.");
        }

        // Consulta novamente os dados do SQLite.
        await carregarTransacoes();

    } catch (erro) {

        console.error(erro);
        alert("Não foi possível cadastrar a transação.");
        return;

    }

}

idEmEdicao = null;

    // Atualiza a interface.
    atualizarIndicadores();
    atualizarTabela();

    // Limpa e fecha o formulário.
    formulario.reset();
    formulario.hidden = true;

});

// Exclui uma transação pelo ID.

async function excluirTransacao(id) {

    const confirmar = confirm(
        "Deseja realmente excluir esta transação?"
    );

    if (!confirmar) {
        return;
    }

    try {

        // Envia a solicitação de exclusão ao servidor.
        const resposta = await fetch(
            `/api/transacoes/${id}`,
            {
                method: "DELETE"
            }
        );

        // Verifica o resultado da operação.
        if (!resposta.ok) {
            throw new Error("Falha ao excluir transação.");
        }

        // Atualiza os dados do dashboard.
        await carregarTransacoes();

    } catch (erro) {

        console.error(erro);
        alert("Não foi possível excluir a transação.");

    }

}

// Carrega os dados da transação no formulário.

function editarTransacao(id) {

    const transacao = transacoes.find(
        t => t.id === id
    );

    if (!transacao) {
        return;
    }

    idEmEdicao = id;

    document.getElementById("descricao").value =
        transacao.descricao;

    document.getElementById("tipo").value =
        transacao.tipo;

    document.getElementById("valor").value =
        transacao.valor;

    formulario.hidden = false;

    document.getElementById("descricao").focus();

}

// Gráfico de barras.

const graficoBarras = new Chart(
    document.getElementById("graficoBarras"),
    {
        type: "bar",

        data: {
            labels: ["Receitas", "Despesas"],

            datasets: [{
                label: "Valor em R$",

                data: [5000, 1850],

                backgroundColor: [
                    "#16a34a",
                    "#dc2626"
                ],

                borderRadius: 6
            }]
        },

        options: {
            responsive: true,

            plugins: {
                legend: {
                    display: false
                }
            },

            scales: {
                y: {
                    beginAtZero: true
                }
            }
        }
    }
);

// Plugin para exibir o percentual central.

const percentualCentral = {

    id: "percentualCentral",

    afterDraw(chart) {

        const { ctx } = chart;

        const dados = chart.data.datasets[0].data;

        const total = dados[0] + dados[1];

        const percentual = total > 0
            ? (dados[0] / total) * 100
            : 0;

        const centro = chart.getDatasetMeta(0).data[0];

        ctx.save();

        ctx.font = "bold 26px Arial";
        ctx.fillStyle = "#334155";
        ctx.textAlign = "center";
        ctx.textBaseline = "middle";

        ctx.fillText(
            percentual.toFixed(1) + "%",
            centro.x,
            centro.y
        );

        ctx.restore();

    }

};

// Gráfico de rosca.

const graficoRosca = new Chart(
    document.getElementById("graficoRosca"),
    {
        type: "doughnut",

        plugins: [percentualCentral],

        data: {
            labels: ["Receitas", "Despesas"],

            datasets: [{
                data: [5000, 1850],

                backgroundColor: [
                    "#16a34a",
                    "#dc2626"
                ],

                borderWidth: 2
            }]
        },

        options: {
            responsive: true,

            cutout: "65%",

            plugins: {
                legend: {
                    position: "bottom"
                }
            }
        }
    }
);

// Atualiza os dados dos gráficos financeiros.

function atualizarGraficos(receitas, despesas) {

    // Atualiza o gráfico de barras.
    graficoBarras.data.datasets[0].data = [
        receitas,
        despesas
    ];

    graficoBarras.update();

    // Atualiza o gráfico de rosca.
    graficoRosca.data.datasets[0].data = [
        receitas,
        despesas
    ];

    graficoRosca.update();

}

// Evento de alteração do filtro.

const filtroTipo = document.getElementById("filtro-tipo");

filtroTipo.addEventListener("change", () => {

    atualizarTabela();

});

// Evento de pesquisa por descrição.

const campoPesquisa = document.getElementById(
    "pesquisa-transacao"
);

campoPesquisa.addEventListener("input", () => {

    atualizarTabela();

});

// Consulta as transações na API REST.

async function carregarTransacoes() {

    try {

        const resposta = await fetch("/api/transacoes");

        if (!resposta.ok) {
            throw new Error("Erro ao consultar a API.");
        }

        const dados = await resposta.json();

        // Substitui os dados fictícios pelos dados do SQLite.
        transacoes = dados;

        // Atualiza o dashboard.
        atualizarIndicadores();
        atualizarTabela();

    } catch (erro) {

        console.error("Erro ao carregar transações:", erro);

    }

}

// Inicialização do dashboard.

atualizarIndicadores();
atualizarTabela();
carregarTransacoes();