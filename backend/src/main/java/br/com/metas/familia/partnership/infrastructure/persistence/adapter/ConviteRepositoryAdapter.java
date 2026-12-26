package br.com.metas.familia.partnership.infrastructure.persistence.adapter;

import br.com.metas.familia.partnership.domain.enums.StatusConvite;
import br.com.metas.familia.partnership.domain.model.Convite;
import br.com.metas.familia.partnership.domain.repository.ConviteRepository;
import br.com.metas.familia.partnership.infrastructure.persistence.entity.ConviteEntity;
import br.com.metas.familia.partnership.infrastructure.persistence.mapper.ConviteMapper;
import br.com.metas.familia.partnership.infrastructure.persistence.repository.ConviteJpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class ConviteRepositoryAdapter implements ConviteRepository {

    private final ConviteJpaRepository jpaRepository;
    private final ConviteMapper mapper;

    public ConviteRepositoryAdapter(ConviteJpaRepository jpaRepository, ConviteMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    @Override
    public Convite salvar(Convite convite) {
        ConviteEntity salvo = jpaRepository.save(mapper.toEntity(convite));
        return mapper.toDomain(salvo);
    }

    @Override
    public Optional<Convite> buscarPorToken(String token) {
        return jpaRepository.findByToken(token).map(mapper::toDomain);
    }

    @Override
    public List<Convite> listarPorRemetente(UUID remetenteId) {
        return jpaRepository.findByRemetenteIdOrderByCriadoEmDesc(remetenteId)
                .stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    public List<Convite> listarRecebidosPendentes(String email, String telefone) {
        return jpaRepository.findRecebidosPorStatus(StatusConvite.PENDENTE, email, telefone)
                .stream()
                .map(mapper::toDomain)
                .toList();
    }
}