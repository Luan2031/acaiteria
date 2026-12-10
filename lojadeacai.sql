create database acaiteria;

use acaiteria;

create table base (
    id_base int auto_increment primary key,
    nome varchar(50) not null unique,
    valor_base decimal(10,2) not null default 0.00,
    ativo boolean not null default true,
    constraint chk_base_valor check (valor_base >= 0)
);

create table tamanho (
    id_tamanho int auto_increment primary key,
    nome varchar(50) not null unique,
    volume_ml int not null,
    preco decimal(10,2) not null,
    ativo boolean not null default true,
    constraint chk_tamanho_volume check (volume_ml > 0),
    constraint chk_tamanho_preco check (preco >= 0)
);

create table adicional (
    id_adicional int auto_increment primary key,
    nome varchar(100) not null unique,
    preco decimal(10,2) not null,
    ativo boolean not null default true,
    constraint chk_adicional_preco check (preco >= 0)
);

create table pedido (
    id_pedido int auto_increment primary key,
    data_pedido datetime not null default current_timestamp,
    valor_total decimal(10,2) not null default 0.00,
    status enum('aberto', 'pago', 'cancelado') not null default 'aberto',
    constraint chk_pedido_valor check (valor_total >= 0),
    index idx_pedido_data (data_pedido),
    index idx_pedido_status (status)
);

create table item_pedido (
    id_item int auto_increment primary key,
    id_pedido int not null,
    id_base int not null,
    id_tamanho int not null,
    quantidade int not null default 1,
    valor_base decimal(10,2) not null,
    valor_tamanho decimal(10,2) not null,
    valor_unitario decimal(10,2) not null,
    constraint fk_item_pedido foreign key (id_pedido) references pedido(id_pedido) on delete restrict on update cascade,
    constraint fk_item_base foreign key (id_base) references base(id_base) on delete restrict on update cascade,
    constraint fk_item_tamanho foreign key (id_tamanho) references tamanho(id_tamanho) on delete restrict on update cascade,
    constraint chk_item_quantidade check (quantidade > 0),
    constraint chk_item_valor_base check (valor_base >= 0),
    constraint chk_item_valor_tamanho check (valor_tamanho >= 0),
    constraint chk_item_valor_unitario check (valor_unitario >= 0),
    index idx_item_pedido (id_pedido),
    index idx_item_base (id_base),
    index idx_item_tamanho (id_tamanho)
);

create table item_pedido_adicional (
    id_item int not null,
    id_adicional int not null,
    preco_adicional decimal(10,2) not null,
    primary key (id_item, id_adicional),
    constraint fk_ipa_item foreign key (id_item) references item_pedido(id_item) on delete cascade on update cascade,
    constraint fk_ipa_adicional foreign key (id_adicional) references adicional(id_adicional) on delete restrict on update cascade,
    constraint chk_preco_adicional check (preco_adicional >= 0),
    index idx_ipa_adicional (id_adicional)
);

create table pagamento (
    id_pagamento int auto_increment primary key,
    id_pedido int not null unique,
    forma_pagamento enum('dinheiro', 'pix', 'cartao') not null,
    valor_pago decimal(10,2) not null,
    data_pagamento datetime not null default current_timestamp,
    constraint fk_pagamento_pedido foreign key (id_pedido) references pedido(id_pedido) on delete restrict on update cascade,
    constraint chk_pagamento_valor check (valor_pago > 0),
    index idx_pagamento_data (data_pagamento)
);

insert into base (nome, valor_base) values
('açaí', 5.00),
('cupuaçu', 4.50)
on duplicate key update valor_base = values(valor_base);

insert into tamanho (nome, volume_ml, preco) values
('300ml', 300, 8.00),
('500ml', 500, 12.00),
('700ml', 700, 16.00),
('1000ml', 1000, 22.00)
on duplicate key update volume_ml = values(volume_ml), preco = values(preco);

insert into adicional (nome, preco) values
('morango', 2.00), ('banana', 1.50), ('uva', 2.00), ('kiwi', 2.50),
('manga', 1.50), ('abacaxi', 1.50), ('calda de chocolate', 1.50),
('calda de morango', 1.50), ('calda de caramelo', 1.50), ('chocolate branco', 2.00),
('mel', 2.00), ('granola', 2.00), ('leite em pó', 2.00), ('leite condensado', 2.00),
('paçoca', 2.00), ('ovomaltine', 2.50), ('oreo triturado', 2.50),
('amendoim triturado', 1.50), ('confete', 2.00), ('coco ralado', 1.50)
on duplicate key update preco = values(preco);

select * from base;
select * from tamanho;
select * from adicional;

select date(p.data_pagamento) as data,
       count(distinct p.id_pedido) as quantidade_pedidos,
       sum(p.valor_pago) as faturamento_total
from pagamento p
inner join pedido pe on pe.id_pedido = p.id_pedido
where pe.status = 'pago'
group by date(p.data_pagamento)
order by data desc;

select count(distinct p.id_pedido) as quantidade_pedidos,
       coalesce(sum(p.valor_pago), 0) as faturamento_total
from pagamento p
inner join pedido pe on pe.id_pedido = p.id_pedido
where pe.status = 'pago'
  and p.data_pagamento >= '2026-12-01 00:00:00'
  and p.data_pagamento <  '2026-12-08 00:00:00';
