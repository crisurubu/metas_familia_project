-- ============================================================
-- V1: Estrutura inicial do sistema Metas Família
-- ============================================================

-- 1. Usuários (Domínio: identity)
CREATE TABLE usuarios (
                          id UUID PRIMARY KEY,
                          nome VARCHAR(120) NOT NULL,
                          username VARCHAR(60) NOT NULL UNIQUE,
                          email VARCHAR(160) NOT NULL UNIQUE,
                          telefone VARCHAR(20) NOT NULL UNIQUE,
                          senha_hash VARCHAR(255) NOT NULL,
                          status VARCHAR(20) NOT NULL DEFAULT 'ATIVO', -- 'ATIVO' ou 'INATIVO'
                          criado_em TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- 2. Metas (Domínio: goal)
CREATE TABLE metas (
                       id UUID PRIMARY KEY,
                       titulo VARCHAR(140) NOT NULL,
                       valor_alvo NUMERIC(12, 2) NOT NULL CHECK (valor_alvo > 0),
                       chave_pix VARCHAR(160) NOT NULL,
                       dono_id UUID NOT NULL REFERENCES usuarios(id),
                       status VARCHAR(20) NOT NULL DEFAULT 'ATIVA',
                       criado_em TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- 3. Participantes da Meta (compartilhamento casal/família)
CREATE TABLE participantes_meta (
                                    id UUID PRIMARY KEY,
                                    meta_id UUID NOT NULL REFERENCES metas(id) ON DELETE CASCADE,
                                    usuario_id UUID NOT NULL REFERENCES usuarios(id),
                                    papel VARCHAR(20) NOT NULL, -- 'DONO' ou 'PARCEIRO'
                                    adicionado_em TIMESTAMPTZ NOT NULL DEFAULT NOW(),
                                    UNIQUE (meta_id, usuario_id)
);

-- 4. Linhas da Tabela Progressiva (de R$ 1 até fechar o valor alvo)
CREATE TABLE linhas_meta (
                             id UUID PRIMARY KEY,
                             meta_id UUID NOT NULL REFERENCES metas(id) ON DELETE CASCADE,
                             numero INT NOT NULL,
                             valor_deposito NUMERIC(12, 2) NOT NULL CHECK (valor_deposito > 0),
                             valor_acumulado_teorico NUMERIC(12, 2) NOT NULL,
                             confirmada BOOLEAN NOT NULL DEFAULT FALSE,
                             confirmada_por UUID REFERENCES usuarios(id),
                             confirmada_em TIMESTAMPTZ,
                             UNIQUE (meta_id, numero)
);

-- 5. Auditoria Imutável (quem confirmou/desfez, qual linha, valor e quando)
CREATE TABLE registros_auditoria (
                                     id UUID PRIMARY KEY,
                                     meta_id UUID NOT NULL REFERENCES metas(id) ON DELETE CASCADE,
                                     linha_numero INT NOT NULL,
                                     valor NUMERIC(12, 2) NOT NULL,
                                     usuario_id UUID NOT NULL REFERENCES usuarios(id),
                                     acao VARCHAR(30) NOT NULL, -- 'DEPOSITO_CONFIRMADO' ou 'DEPOSITO_DESFEITO'
                                     ocorrido_em TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- Índices úteis para buscas rápidas
CREATE INDEX idx_participantes_usuario ON participantes_meta(usuario_id);
CREATE INDEX idx_linhas_meta ON linhas_meta(meta_id);
CREATE INDEX idx_auditoria_meta_data ON registros_auditoria(meta_id, ocorrido_em DESC);