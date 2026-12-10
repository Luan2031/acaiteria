package com.acai.loja.itempedido.service;

import com.acai.loja.adicional.model.AdicionalModel;
import com.acai.loja.adicional.repository.AdicionalRepository;
import com.acai.loja.base.model.BaseModel;
import com.acai.loja.base.repository.BaseRepository;
import com.acai.loja.exception.BusinessException;
import com.acai.loja.exception.ResourceNotFoundException;
import com.acai.loja.itempedido.dto.ItemPedidoRequestDTO;
import com.acai.loja.itempedido.dto.ItemPedidoResponseDTO;
import com.acai.loja.itempedido.model.ItemPedidoModel;
import com.acai.loja.itempedido.repository.ItemPedidoRepository;
import com.acai.loja.itempedidoadicional.model.ItemPedidoAdicionalId;
import com.acai.loja.itempedidoadicional.model.ItemPedidoAdicionalModel;
import com.acai.loja.pedido.model.PedidoModel;
import com.acai.loja.pedido.repository.PedidoRepository;
import com.acai.loja.tamanho.model.TamanhoModel;
import com.acai.loja.tamanho.repository.TamanhoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Transactional
public class ItemPedidoService {

    private final ItemPedidoRepository itemPedidoRepository;
    private final PedidoRepository pedidoRepository;
    private final BaseRepository baseRepository;
    private final TamanhoRepository tamanhoRepository;
    private final AdicionalRepository adicionalRepository;

    // ---------------------------------------------------------------- conversão

    public ItemPedidoResponseDTO converterParaDTO(ItemPedidoModel item) {

        BigDecimal valorTotal = item.getValorUnitario()
                .multiply(BigDecimal.valueOf(item.getQuantidade()));

        List<String> nomesAdicionais = item.getAdicionais().stream()
                .map(a -> a.getAdicional().getNome())
                .sorted()
                .toList();

        return new ItemPedidoResponseDTO(
                item.getIdItem(),
                item.getPedido().getIdPedido(),
                item.getBase().getNome(),
                item.getTamanho().getNome(),
                item.getQuantidade(),
                item.getValorBase(),
                item.getValorTamanho(),
                item.getValorUnitario(),
                valorTotal,
                nomesAdicionais
        );
    }

    // ------------------------------------------------------------------ consultas

    @Transactional(readOnly = true)
    public List<ItemPedidoResponseDTO> listar(Integer idPedido) {

        List<ItemPedidoModel> itens = (idPedido == null)
                ? itemPedidoRepository.findAll()
                : itemPedidoRepository.findByPedidoIdPedido(idPedido);

        return itens.stream().map(this::converterParaDTO).toList();
    }

    @Transactional(readOnly = true)
    public ItemPedidoResponseDTO buscarPorId(Integer id) {
        return converterParaDTO(buscarItem(id));
    }

    // ------------------------------------------------------------------- escrita

    public ItemPedidoResponseDTO criar(ItemPedidoRequestDTO dto) {

        if (dto.idPedido() == null) {
            throw new BusinessException("O pedido é obrigatório");
        }
        if (dto.idBase() == null) {
            throw new BusinessException("A base é obrigatória");
        }
        if (dto.idTamanho() == null) {
            throw new BusinessException("O tamanho é obrigatório");
        }

        PedidoModel pedido = buscarPedidoAberto(dto.idPedido());
        BaseModel base = buscarBaseAtiva(dto.idBase());
        TamanhoModel tamanho = buscarTamanhoAtivo(dto.idTamanho());

        ItemPedidoModel item = new ItemPedidoModel();
        item.setPedido(pedido);
        item.setBase(base);
        item.setTamanho(tamanho);
        item.setQuantidade(dto.quantidade() != null ? dto.quantidade() : 1);
        item.setValorBase(base.getValorBase());
        item.setValorTamanho(tamanho.getPreco());
        item.setValorUnitario(base.getValorBase().add(tamanho.getPreco()));

        // salva antes para obter o id_item usado na chave composta dos adicionais
        item = itemPedidoRepository.save(item);

        if (dto.idsAdicionais() != null) {
            for (Integer idAdicional : new LinkedHashSet<>(dto.idsAdicionais())) {
                adicionarAdicional(item, buscarAdicionalAtivo(idAdicional));
            }
        }

        recalcularValorUnitario(item);
        recalcularTotalDoPedido(pedido);

        return converterParaDTO(item);
    }

    public ItemPedidoResponseDTO atualizar(Integer id, ItemPedidoRequestDTO dto) {

        ItemPedidoModel item = buscarItem(id);
        PedidoModel pedido = item.getPedido();

        exigirPedidoAberto(pedido);

        if (dto.idBase() != null
                && !dto.idBase().equals(item.getBase().getIdBase())) {
            BaseModel base = buscarBaseAtiva(dto.idBase());
            item.setBase(base);
            item.setValorBase(base.getValorBase());
        }

        if (dto.idTamanho() != null
                && !dto.idTamanho().equals(item.getTamanho().getIdTamanho())) {
            TamanhoModel tamanho = buscarTamanhoAtivo(dto.idTamanho());
            item.setTamanho(tamanho);
            item.setValorTamanho(tamanho.getPreco());
        }

        if (dto.quantidade() != null) {
            item.setQuantidade(dto.quantidade());
        }

        if (dto.idsAdicionais() != null) {
            Set<Integer> desejados = new LinkedHashSet<>(dto.idsAdicionais());

            // remove os que saíram
            item.getAdicionais().removeIf(
                    a -> !desejados.contains(a.getId().getIdAdicional()));

            // adiciona os novos (os que já existem mantêm o preço original)
            Set<Integer> existentes = new LinkedHashSet<>();
            item.getAdicionais().forEach(a -> existentes.add(a.getId().getIdAdicional()));

            for (Integer idAdicional : desejados) {
                if (!existentes.contains(idAdicional)) {
                    adicionarAdicional(item, buscarAdicionalAtivo(idAdicional));
                }
            }
        }

        recalcularValorUnitario(item);
        recalcularTotalDoPedido(pedido);

        return converterParaDTO(item);
    }

    public void deletar(Integer id) {

        ItemPedidoModel item = buscarItem(id);
        PedidoModel pedido = item.getPedido();

        exigirPedidoAberto(pedido);

        pedido.getItens().remove(item);
        itemPedidoRepository.delete(item);

        recalcularTotalDoPedido(pedido);
    }

    // ------------------------------------------------------------------- precificação

    /** valor unitário = valor da base + preço do tamanho + soma dos adicionais */
    private void recalcularValorUnitario(ItemPedidoModel item) {

        BigDecimal adicionais = item.getAdicionais().stream()
                .map(ItemPedidoAdicionalModel::getPrecoAdicional)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        item.setValorUnitario(
                item.getValorBase().add(item.getValorTamanho()).add(adicionais));
    }

    /** total do pedido = soma de (valor unitário x quantidade) de todos os itens */
    private void recalcularTotalDoPedido(PedidoModel pedido) {

        // a consulta força o flush das alterações pendentes antes de somar
        BigDecimal total = itemPedidoRepository.findByPedidoIdPedido(pedido.getIdPedido())
                .stream()
                .map(i -> i.getValorUnitario().multiply(BigDecimal.valueOf(i.getQuantidade())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        pedido.setValorTotal(total);
    }

    private void adicionarAdicional(ItemPedidoModel item, AdicionalModel adicional) {

        ItemPedidoAdicionalModel ligacao = new ItemPedidoAdicionalModel();
        ligacao.setId(new ItemPedidoAdicionalId(item.getIdItem(), adicional.getIdAdicional()));
        ligacao.setItemPedido(item);
        ligacao.setAdicional(adicional);
        ligacao.setPrecoAdicional(adicional.getPreco());

        item.getAdicionais().add(ligacao);
    }

    // ------------------------------------------------------------------- buscas/validações

    private ItemPedidoModel buscarItem(Integer id) {
        return itemPedidoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Item não encontrado"));
    }

    private PedidoModel buscarPedidoAberto(Integer idPedido) {
        PedidoModel pedido = pedidoRepository.findById(idPedido)
                .orElseThrow(() -> new ResourceNotFoundException("Pedido não encontrado"));
        exigirPedidoAberto(pedido);
        return pedido;
    }

    private void exigirPedidoAberto(PedidoModel pedido) {
        if (pedido.getStatus() != PedidoModel.StatusPedido.aberto) {
            throw new BusinessException(
                    "O pedido não está aberto e não pode ser alterado", HttpStatus.CONFLICT);
        }
    }

    private BaseModel buscarBaseAtiva(Integer id) {
        BaseModel base = baseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Base não encontrada"));
        if (!Boolean.TRUE.equals(base.getAtivo())) {
            throw new BusinessException("A base '" + base.getNome() + "' está inativa");
        }
        return base;
    }

    private TamanhoModel buscarTamanhoAtivo(Integer id) {
        TamanhoModel tamanho = tamanhoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Tamanho não encontrado"));
        if (!Boolean.TRUE.equals(tamanho.getAtivo())) {
            throw new BusinessException("O tamanho '" + tamanho.getNome() + "' está inativo");
        }
        return tamanho;
    }

    private AdicionalModel buscarAdicionalAtivo(Integer id) {
        AdicionalModel adicional = adicionalRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Adicional " + id + " não encontrado"));
        if (!Boolean.TRUE.equals(adicional.getAtivo())) {
            throw new BusinessException("O adicional '" + adicional.getNome() + "' está inativo");
        }
        return adicional;
    }
}
