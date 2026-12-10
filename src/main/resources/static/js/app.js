/*UTILITÁRIOS E CONFIGURAÇÕES*/

const $ = s => document.querySelector(s);

const brl = v => Number(v || 0).toLocaleString('pt-BR', {
    style: 'currency',
    currency: 'BRL'
});

const esc = s => String(s ?? '').replace(/[&<>"']/g, c => ({
    '&': '&amp;',
    '<': '&lt;',
    '>': '&gt;',
    '"': '&quot;',
    "'": '&#39;'
}[c]));

const hoje = () => new Date().toLocaleDateString('sv');

const FORMAS = {
    dinheiro: 'Dinheiro',
    pix: 'Pix',
    cartao: 'Cartão'
};

const API = 'http://localhost:8080';


/*ESTADO DA APLICAÇÃO*/

const S = {
    view: 'balcao',

    base: [],
    tam: [],
    add: [],

    sel: {
        b: null,
        t: null,
        a: new Set(),
        q: 1
    },

    ped: null,
    tab: 'base',
    filtro: '',

    pedidos: [],
    pags: [],

    rel: null,
    dia: [],

    ini: hoje(),
    fim: hoje()
};


/*NOTIFICAÇÕES*/

function toast(m, err) {
    const d = document.createElement('div');

    d.textContent = m;

    if (err) {
        d.className = 'err';
    }

    $('#toast').append(d);

    setTimeout(() => d.remove(), 4500);
}


/*COMUNICAÇÃO COM A API*/

async function api(path, method = 'GET', body) {
    let r;

    try {
        r = await fetch(API + path, {
            method,
            headers: body ? {
                'Content-Type': 'application/json'
            } : {},
            body: body ? JSON.stringify(body) : undefined
        });

    } catch {
        throw new Error(
            'Não consegui falar com a API em ' +
            (API || location.origin) +
            '. Confira se o backend está rodando.'
        );
    }

    const t = await r.text();

    let j = null;

    try {
        j = t ? JSON.parse(t) : null;
    } catch {}

    if (!r.ok) {
        const e = j?.erros
            ? Object.values(j.erros).join('. ')
            : j?.mensagem;

        throw new Error(e || 'Erro ' + r.status);
    }

    return j;
}

const run = async (fn, ok) => {
    try {
        await fn();

        if (ok) {
            toast(ok);
        }

    } catch (e) {
        toast(e.message, 1);
    }
};


/*CARREGAMENTO INICIAL*/

async function load() {
    await run(async () => {
        [S.base, S.tam, S.add] = await Promise.all([
            api('/base'),
            api('/tamanho'),
            api('/adicional')
        ]);
    });

    if (S.ped) {
        await run(async () => {
            S.ped = await api('/pedido/' + S.ped.idPedido);

            if (S.ped.status !== 'aberto') {
                S.ped = null;
            }
        });
    }
}


/*BALCÃO*/

const ativos = l => l.filter(x => x.ativo);


/* ---------- Cálculo do pedido ---------- */

function preview() {
    const { b, t, a, q } = S.sel;

    const B = S.base.find(x => x.idBase == b);
    const T = S.tam.find(x => x.idTamanho == t);

    if (!B || !T) {
        return 0;
    }

    return (
        +B.valorBase +
        +T.preco +
        [...a].reduce((s, id) => {
            return s + +(S.add.find(
                x => x.idAdicional == id
            )?.preco || 0);
        }, 0)
    ) * q;
}


/* ---------- Interface do balcão ---------- */

function vBalcao() {
    const chip = (on, act, id, nome, pr) => `
        <button
            class="chip"
            aria-pressed="${on}"
            data-act="${act}"
            data-id="${id}"
        >
            ${esc(nome)}
            <small>${pr}</small>
        </button>
    `;

    const p = S.ped;

    return `
        <h2>Balcão</h2>

        <div class="grid">

            <div>
                <div class="card">

                    <h3>Base</h3>

                    <div class="chips">
                        ${
        ativos(S.base).map(x =>
            chip(
                S.sel.b == x.idBase,
                'b',
                x.idBase,
                x.nome,
                brl(x.valorBase)
            )
        ).join('') ||
        '<span class="empty">Nenhuma base ativa. Cadastre em Cardápio.</span>'
    }
                    </div>

                    <h3>Tamanho</h3>

                    <div class="chips">
                        ${
        ativos(S.tam).map(x =>
            chip(
                S.sel.t == x.idTamanho,
                't',
                x.idTamanho,
                x.nome,
                brl(x.preco)
            )
        ).join('') ||
        '<span class="empty">Nenhum tamanho ativo.</span>'
    }
                    </div>

                    <h3>Adicionais</h3>

                    <div class="chips">
                        ${
        ativos(S.add).map(x =>
            chip(
                S.sel.a.has(x.idAdicional),
                'a',
                x.idAdicional,
                x.nome,
                '+' + brl(x.preco)
            )
        ).join('')
    }
                    </div>

                    <div class="row">

                        <div class="qty">
                            <button data-act="qm" aria-label="Menos">−</button>

                            <span>${S.sel.q}</span>

                            <button data-act="qp" aria-label="Mais">+</button>
                        </div>

                        <span class="sp"></span>

                        <b style="font-size:20px">
                            ${brl(preview())}
                        </b>

                        <button
                            class="btn"
                            data-act="addItem"
                            ${S.sel.b && S.sel.t ? '' : 'disabled'}
                        >
                            Adicionar ao pedido
                        </button>

                    </div>
                </div>
            </div>

            <aside class="card">

                <div class="row">

                    <h3 style="margin:0">
                        ${p ? 'Pedido #' + p.idPedido : 'Nenhum pedido aberto'}
                    </h3>

                    <span class="sp"></span>

                    ${
        p
            ? '<button class="btn bad sm" data-act="cancelPed">Cancelar</button>'
            : ''
    }

                </div>

                ${
        p && p.itens.length
            ? p.itens.map(i => `
                            <div class="item">

                                <div class="row">

                                    <b>
                                        ${esc(i.nomeBase)}
                                        ${esc(i.nomeTamanho)}
                                    </b>

                                    <span class="sp"></span>

                                    ${brl(i.valorTotal)}

                                </div>

                                ${
                i.adicionais?.length
                    ? `<small>${i.adicionais.map(esc).join(', ')}</small>`
                    : ''
            }

                                <div class="row" style="margin-top:6px">

                                    <div class="qty">

                                        <button
                                            data-act="iq"
                                            data-id="${i.idItem}"
                                            data-q="${i.quantidade - 1}"
                                            aria-label="Menos"
                                        >
                                            −
                                        </button>

                                        <span>${i.quantidade}</span>

                                        <button
                                            data-act="iq"
                                            data-id="${i.idItem}"
                                            data-q="${i.quantidade + 1}"
                                            aria-label="Mais"
                                        >
                                            +
                                        </button>

                                    </div>

                                    <span class="sp"></span>

                                    <button
                                        class="btn alt sm"
                                        data-act="iDel"
                                        data-id="${i.idItem}"
                                    >
                                        Remover
                                    </button>

                                </div>

                            </div>
                        `).join('')

            : '<p class="empty">Monte o açaí ao lado e adicione. O pedido é criado no primeiro item.</p>'
    }

                ${
        p
            ? `
                            <div
                                class="row"
                                style="border-top:1.5px solid var(--ink);padding-top:12px;margin-top:6px"
                            >
                                <span>Total</span>

                                <span class="sp"></span>

                                <span class="total">
                                    ${brl(p.valorTotal)}
                                </span>
                            </div>

                            <div class="pay">

                                ${
                Object.entries(FORMAS).map(([k, v]) => `
                                        <button
                                            class="btn"
                                            data-act="pagar"
                                            data-f="${k}"
                                            ${p.itens.length ? '' : 'disabled'}
                                        >
                                            ${v}
                                        </button>
                                    `).join('')
            }

                            </div>
                        `
            : ''
    }

            </aside>

        </div>
    `;
}


/* ---------- Gerenciamento do pedido atual ---------- */

async function garantePedido() {
    if (!S.ped) {
        S.ped = await api('/pedido/criar', 'POST');
    }
}

async function refPed() {
    S.ped = await api('/pedido/' + S.ped.idPedido);
}

/*PEDIDOS*/

/* ---------- Carregamento ---------- */

async function loadPedidos() {
    await run(async () => {
        [S.pedidos, S.pags] = await Promise.all([
            api('/pedido' + (S.filtro ? '?status=' + S.filtro : '')),
            api('/pagamento')
        ]);
    });
}


/* ---------- Interface de pedidos ---------- */

function vPedidos() {
    return `
        <h2>Pedidos</h2>

        <div class="tabs">

            ${
        ['', 'aberto', 'pago', 'cancelado'].map(s => `
                    <button
                        class="chip"
                        aria-pressed="${S.filtro === s}"
                        data-act="filtro"
                        data-s="${s}"
                    >
                        ${s ? s[0].toUpperCase() + s.slice(1) : 'Todos'}
                    </button>
                `).join('')
    }

        </div>

        ${
        S.pedidos.map(p => `
                <details class="card">

                    <summary>

                        <b>#${p.idPedido}</b>

                        <span class="tag ${p.status}">
                            ${p.status}
                        </span>

                        <span>
                            ${
            new Date(p.dataPedido).toLocaleString(
                'pt-BR',
                {
                    dateStyle: 'short',
                    timeStyle: 'short'
                }
            )
        }
                        </span>

                        <span class="sp"></span>

                        ${
            p.formaPagamento
                ? `<span>${FORMAS[p.formaPagamento]}</span>`
                : ''
        }

                        <b>${brl(p.valorTotal)}</b>

                    </summary>

                    <div class="det">

                        ${
            p.itens.map(i => `
                                <div class="item">

                                    <div class="row">

                                        <span>
                                            ${i.quantidade}×
                                            ${esc(i.nomeBase)}
                                            ${esc(i.nomeTamanho)}
                                        </span>

                                        <span class="sp"></span>

                                        ${brl(i.valorTotal)}

                                    </div>

                                    ${
                i.adicionais?.length
                    ? `<small>${i.adicionais.map(esc).join(', ')}</small>`
                    : ''
            }

                                </div>
                            `).join('') ||
            '<p class="empty">Sem itens.</p>'
        }

                        <div class="row" style="margin-top:10px">

                            ${
            p.status === 'aberto'
                ? `
                                        <button
                                            class="btn sm"
                                            data-act="abrir"
                                            data-id="${p.idPedido}"
                                        >
                                            Continuar no balcão
                                        </button>

                                        <button
                                            class="btn bad sm"
                                            data-act="status"
                                            data-id="${p.idPedido}"
                                            data-s="cancelado"
                                        >
                                            Cancelar
                                        </button>
                                    `
                : ''
        }

                            ${
            p.status === 'cancelado'
                ? `
                                        <button
                                            class="btn alt sm"
                                            data-act="status"
                                            data-id="${p.idPedido}"
                                            data-s="aberto"
                                        >
                                            Reabrir
                                        </button>

                                        <button
                                            class="btn bad sm"
                                            data-act="delPed"
                                            data-id="${p.idPedido}"
                                        >
                                            Excluir
                                        </button>
                                    `
                : ''
        }

                            ${
            p.status === 'pago'
                ? `
                                        <button
                                            class="btn bad sm"
                                            data-act="estorno"
                                            data-id="${p.idPedido}"
                                        >
                                            Estornar pagamento
                                        </button>
                                    `
                : ''
        }

                        </div>

                    </div>

                </details>
            `).join('') ||
        '<p class="empty">Nenhum pedido neste filtro.</p>'
    }
    `;
}


/*CARDÁPIO*/


/* ---------- Configurações das categorias ---------- */

const CFG = {
    base: {
        url: '/base',
        id: 'idBase',
        nome: 'Bases',
        preco: 'valorBase',
        campo: 'valorBase'
    },

    tam: {
        url: '/tamanho',
        id: 'idTamanho',
        nome: 'Tamanhos',
        preco: 'preco',
        campo: 'preco'
    },

    add: {
        url: '/adicional',
        id: 'idAdicional',
        nome: 'Adicionais',
        preco: 'preco',
        campo: 'preco'
    }
};


/* ---------- Interface do cardápio ---------- */

function vCardapio() {
    const c = CFG[S.tab];
    const l = S[S.tab];

    return `
        <h2>Cardápio</h2>

        <div class="tabs">

            ${
        Object.entries(CFG).map(([k, v]) => `
                    <button
                        class="chip"
                        aria-pressed="${S.tab === k}"
                        data-act="tab"
                        data-t="${k}"
                    >
                        ${v.nome}
                    </button>
                `).join('')
    }

        </div>

        <div class="card">

            <div
                class="row"
                id="novo"
                style="margin-bottom:14px"
            >

                <input
                    type="text"
                    name="nome"
                    placeholder="Nome"
                    aria-label="Nome"
                >

                ${
        S.tab === 'tam'
            ? `
                            <input
                                type="number"
                                name="vol"
                                placeholder="Volume (ml)"
                                aria-label="Volume em ml"
                                min="1"
                                style="width:130px"
                            >
              `
            : ''
    }

                <input
                    type="number"
                    name="preco"
                    placeholder="Preço"
                    aria-label="Preço"
                    min="0"
                    step="0.01"
                    style="width:110px"
                >

                <button class="btn" data-act="novo">
                    Cadastrar
                </button>

            </div>

            <table>

                <thead>
                    <tr>
                        <th>Nome</th>

                        ${
        S.tab === 'tam'
            ? '<th class="n">ml</th>'
            : ''
    }

                        <th class="n">Preço</th>
                        <th>Situação</th>
                        <th></th>
                    </tr>
                </thead>

                <tbody>

                    ${
        l.map(x => `
                            <tr class="${x.ativo ? '' : 'off'}">

                                <td>${esc(x.nome)}</td>

                                ${
            S.tab === 'tam'
                ? `<td class="n">${x.volumeMl}</td>`
                : ''
        }

                                <td class="n">

                                    <input
                                        type="number"
                                        min="0"
                                        step="0.01"
                                        value="${x[c.preco]}"
                                        data-act="preco"
                                        data-id="${x[c.id]}"
                                        aria-label="Preço de ${esc(x.nome)}"
                                    >

                                </td>

                                <td>

                                    <button
                                        class="btn alt sm"
                                        data-act="ativo"
                                        data-id="${x[c.id]}"
                                    >
                                        ${x.ativo ? 'Ativo' : 'Inativo'}
                                    </button>

                                </td>

                                <td>

                                    <button
                                        class="btn bad sm"
                                        data-act="del"
                                        data-id="${x[c.id]}"
                                    >
                                        Excluir
                                    </button>

                                </td>

                            </tr>
                        `).join('')
    }

                </tbody>

            </table>

            ${
        l.length
            ? ''
            : '<p class="empty">Nada cadastrado ainda.</p>'
    }

            <p style="color:var(--mut);font-size:13px;margin:12px 0 0">
                Itens já usados em pedidos não podem ser excluídos;
                deixe-os inativos para sumirem do balcão.
            </p>

        </div>
    `;
}


/* ---------- Montagem dos dados ---------- */

function corpo(x, over) {
    const c = CFG[S.tab];

    const o = {
        nome: x.nome,
        ativo: x.ativo,
        [c.campo]: x[c.preco],
        ...over
    };

    if (S.tab === 'tam') {
        o.volumeMl = x.volumeMl;
    }

    return o;
}


/*CAIXA E RELATÓRIOS*/


/* ---------- Carregamento dos relatórios ---------- */

async function loadCaixa() {
    await run(async () => {
        const q = `inicio=${S.ini}&fim=${S.fim}`;

        [S.rel, S.dia] = await Promise.all([
            api('/relatorio/faturamento?' + q),
            api('/relatorio/faturamento-diario?' + q)
        ]);
    });
}


/* ---------- Interface do caixa ---------- */

function vCaixa() {
    const r = S.rel;

    const max = Math.max(
        1,
        ...Object.values(r?.porFormaPagamento || {}).map(Number)
    );

    return `
        <h2>Caixa</h2>

        <div class="row">

            <label>
                De
                <input
                    type="date"
                    id="ini"
                    value="${S.ini}"
                >
            </label>

            <label>
                até
                <input
                    type="date"
                    id="fim"
                    value="${S.fim}"
                >
            </label>

            <button class="btn" data-act="rel">
                Ver faturamento
            </button>

        </div>

        ${
        r
            ? `
                    <div class="stats">

                        <div class="card stat">
                            <span>Pedidos pagos</span>
                            <b>${r.quantidadePedidos}</b>
                        </div>

                        <div class="card stat">
                            <span>Faturamento</span>
                            <b>${brl(r.faturamentoTotal)}</b>
                        </div>

                        <div class="card stat">
                            <span>Ticket médio</span>
                            <b>${brl(r.ticketMedio)}</b>
                        </div>

                    </div>

                    <div
                        class="grid"
                        style="grid-template-columns:1fr 1fr"
                    >

                        <div class="card">

                            <h3>Por forma de pagamento</h3>

                            ${
                Object.entries(r.porFormaPagamento || {})
                    .map(([k, v]) => `
                                        <div style="margin-bottom:12px">

                                            <div class="row">

                                                <span>
                                                    ${FORMAS[k] || esc(k)}
                                                </span>

                                                <span class="sp"></span>

                                                <b>${brl(v)}</b>

                                            </div>

                                            <div
                                                class="bar"
                                                style="width:${v / max * 100}%"
                                            ></div>

                                        </div>
                                    `).join('') ||
                '<p class="empty">Sem pagamentos no período.</p>'
            }

                        </div>

                        <div class="card">

                            <h3>Fechamento por dia</h3>

                            <table>

                                <thead>
                                    <tr>
                                        <th>Data</th>
                                        <th class="n">Pedidos</th>
                                        <th class="n">Total</th>
                                    </tr>
                                </thead>

                                <tbody>

                                    ${
                S.dia.map(d => `
                                            <tr>

                                                <td>
                                                    ${
                    new Date(d.data + 'T12:00')
                        .toLocaleDateString('pt-BR')
                }
                                                </td>

                                                <td class="n">
                                                    ${d.quantidadePedidos}
                                                </td>

                                                <td class="n">
                                                    ${brl(d.faturamentoTotal)}
                                                </td>

                                            </tr>
                                        `).join('')
            }

                                </tbody>

                            </table>

                            ${
                S.dia.length
                    ? ''
                    : '<p class="empty">Sem vendas no período.</p>'
            }

                        </div>

                    </div>
                `
            : ''
    }
    `;
}

/*NAVEGAÇÃO E RENDERIZAÇÃO*/

/* ---------- Renderização ---------- */

function render() {
    document.querySelectorAll('nav [data-v]').forEach(b => {
        b.toggleAttribute(
            'aria-current',
            b.dataset.v === S.view
        ) || b.removeAttribute('aria-current');
    });

    document.querySelectorAll('nav [data-v]').forEach(b => {
        if (b.dataset.v === S.view) {
            b.setAttribute('aria-current', 'page');
        }
    });

    const y = scrollY;

    $('#app').innerHTML = {
        balcao: vBalcao,
        pedidos: vPedidos,
        cardapio: vCardapio,
        caixa: vCaixa
    }[S.view]();

    scrollTo(0, y);
}


/* ---------- Troca de telas ---------- */

async function go(v) {
    S.view = v;

    if (v === 'pedidos') {
        await loadPedidos();
    }

    if (v === 'caixa') {
        await loadCaixa();
    }

    if (v === 'balcao' || v === 'cardapio') {
        await load();
    }

    render();
}


/* ---------- Evento do menu ---------- */

document.querySelector('nav').onclick = e => {
    const v = e.target.dataset.v;

    if (v) {
        go(v);
    }
};


/*EVENTO CHANGE*/

$('#app').addEventListener('change', e => {

    if (e.target.dataset.act === 'preco') {
        const c = CFG[S.tab];

        const x = S[S.tab].find(
            y => y[c.id] == e.target.dataset.id
        );

        run(async () => {
            await api(
                c.url + '/' + x[c.id],
                'PUT',
                corpo(x, {
                    [c.campo]: +e.target.value
                })
            );

            await load();

        }, 'Preço atualizado').then(render);
    }

});


/*EVENTO CLICK*/

$('#app').addEventListener('click', async e => {

    const el = e.target.closest('[data-act]');

    if (!el || el.tagName === 'INPUT') {
        return;
    }

    const a = el.dataset.act;
    const id = +el.dataset.id;
    const s = S.sel;


    /* ---------- Seleção de produtos ---------- */

    if (a === 'b') {
        s.b = s.b == id ? null : id;
    }

    else if (a === 't') {
        s.t = s.t == id ? null : id;
    }

    else if (a === 'a') {
        s.a.has(id)
            ? s.a.delete(id)
            : s.a.add(id);
    }


    /* ---------- Quantidade ---------- */

    else if (a === 'qm') {
        s.q = Math.max(1, s.q - 1);
    }

    else if (a === 'qp') {
        s.q++;
    }


    /* ---------- Adicionar item ---------- */

    else if (a === 'addItem') {
        await run(async () => {

            await garantePedido();

            await api('/item-pedido/criar', 'POST', {
                idPedido: S.ped.idPedido,
                idBase: s.b,
                idTamanho: s.t,
                quantidade: s.q,
                idsAdicionais: [...s.a]
            });

            await refPed();

            S.sel = {
                b: s.b,
                t: s.t,
                a: new Set(),
                q: 1
            };

        }, 'Item adicionado');
    }


    /* ---------- Alterar quantidade de item ---------- */

    else if (a === 'iq') {
        if (+el.dataset.q < 1) {
            return;
        }

        await run(async () => {
            await api(
                '/item-pedido/' + id,
                'PUT',
                {
                    quantidade: +el.dataset.q
                }
            );

            await refPed();
        });
    }


    /* ---------- Remover item ---------- */

    else if (a === 'iDel') {
        await run(async () => {
            await api('/item-pedido/' + id, 'DELETE');

            await refPed();

        }, 'Item removido');
    }


    /* ---------- Pagamento ---------- */

    else if (a === 'pagar') {
        await run(async () => {
            await api('/pagamento/criar', 'POST', {
                idPedido: S.ped.idPedido,
                formaPagamento: el.dataset.f
            });

            S.ped = null;

        }, 'Pagamento registrado');
    }


    /* ---------- Cancelar pedido atual ---------- */

    else if (a === 'cancelPed') {
        if (!confirm('Cancelar este pedido?')) {
            return;
        }

        await run(async () => {
            await api(
                '/pedido/' + S.ped.idPedido,
                'PUT',
                {
                    status: 'cancelado'
                }
            );

            S.ped = null;

        }, 'Pedido cancelado');
    }

        /*GERENCIAMENTO DE PEDIDOS*/

    /* ---------- Filtros ---------- */

    else if (a === 'filtro') {
        S.filtro = el.dataset.s;

        await loadPedidos();
    }


    /* ---------- Abrir pedido ---------- */

    else if (a === 'abrir') {
        await run(async () => {
            S.ped = await api('/pedido/' + id);

            S.view = 'balcao';

            await load();
        });
    }


    /* ---------- Alterar status ---------- */

    else if (a === 'status') {
        await run(async () => {
            await api(
                '/pedido/' + id,
                'PUT',
                {
                    status: el.dataset.s
                }
            );

            await loadPedidos();

        }, el.dataset.s === 'aberto'
            ? 'Pedido reaberto'
            : 'Pedido cancelado');
    }


    /* ---------- Excluir pedido ---------- */

    else if (a === 'delPed') {
        if (!confirm('Excluir o pedido definitivamente?')) {
            return;
        }

        await run(async () => {
            await api('/pedido/' + id, 'DELETE');

            await loadPedidos();

        }, 'Pedido excluído');
    }


    /* ---------- Estornar pagamento ---------- */

    else if (a === 'estorno') {
        if (!confirm('Estornar o pagamento e reabrir o pedido?')) {
            return;
        }

        await run(async () => {
            const pg = S.pags.find(p => p.idPedido === id);

            if (!pg) {
                throw new Error('Pagamento não encontrado');
            }

            await api(
                '/pagamento/' + pg.idPagamento,
                'DELETE'
            );

            await loadPedidos();

        }, 'Pagamento estornado');
    }

        /*GERENCIAMENTO DO CARDÁPIO*/

    /* ---------- Trocar categoria ---------- */

    else if (a === 'tab') {
        S.tab = el.dataset.t;
    }


    /* ---------- Cadastrar item ---------- */

    else if (a === 'novo') {
        const f = $('#novo');
        const c = CFG[S.tab];

        const v = n => f.querySelector(`[name=${n}]`)?.value;

        const o = {
            nome: v('nome'),
            [c.campo]: v('preco') === ''
                ? null
                : +v('preco'),
            ativo: true
        };

        if (S.tab === 'tam') {
            o.volumeMl = +v('vol') || null;
        }

        await run(async () => {
            await api(
                c.url + '/criar',
                'POST',
                o
            );

            await load();

        }, 'Cadastrado');
    }


    /* ---------- Ativar ou desativar ---------- */

    else if (a === 'ativo') {
        const c = CFG[S.tab];

        const x = S[S.tab].find(
            y => y[c.id] == id
        );

        await run(async () => {
            await api(
                c.url + '/' + id,
                'PUT',
                corpo(x, {
                    ativo: !x.ativo
                })
            );

            await load();
        });
    }


    /* ---------- Excluir item do cardápio ---------- */

    else if (a === 'del') {
        if (!confirm('Excluir este item do cardápio?')) {
            return;
        }

        const c = CFG[S.tab];

        await run(async () => {
            await api(
                c.url + '/' + id,
                'DELETE'
            );

            await load();

        }, 'Excluído');
    }

        /* RELATÓRIOS E CAIXA*/

    /* ---------- Consultar faturamento ---------- */

    else if (a === 'rel') {
        S.ini = $('#ini').value || hoje();

        S.fim = $('#fim').value || S.ini;

        await loadCaixa();
    }
    render();

});

load().then(render);